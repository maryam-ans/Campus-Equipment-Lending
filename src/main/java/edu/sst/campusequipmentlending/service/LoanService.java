package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LoanRequestCreate;
import edu.sst.campusequipmentlending.dto.LoanResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LoanRequest;
import edu.sst.campusequipmentlending.entity.LoanStatus;
import edu.sst.campusequipmentlending.entity.Notification;
import edu.sst.campusequipmentlending.entity.NotificationType;
import edu.sst.campusequipmentlending.entity.User;
import edu.sst.campusequipmentlending.exception.BadRequestException;
import edu.sst.campusequipmentlending.exception.ConflictException;
import edu.sst.campusequipmentlending.exception.ForbiddenException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LoanRequestRepository;
import edu.sst.campusequipmentlending.repository.NotificationRepository;
import edu.sst.campusequipmentlending.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class LoanService {

    private final LoanRequestRepository loanRepository;
    private final EquipmentItemRepository itemRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public LoanService(
            LoanRequestRepository loanRepository,
            EquipmentItemRepository itemRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository) {
        this.loanRepository = loanRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    public LoanResponse create(LoanRequestCreate request) {
        User student = currentUser();
        if (request.startDate().isAfter(request.endDate())) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        EquipmentItem item = itemRepository.findById(request.equipmentItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipment item not found: " + request.equipmentItemId()));
        if (!item.isActive()) {
            throw new ConflictException("Retired equipment cannot receive new loan requests");
        }

        LoanRequest loan = new LoanRequest(
                student, item, request.startDate(), request.endDate());
        return toResponse(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findMyLoans() {
        User student = currentUser();
        return loanRepository.findByStudent_IdOrderByCreatedAtDesc(student.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse findById(Long id) {
        User currentUser = currentUser();
        LoanRequest loan = findLoan(id);
        requireVisible(currentUser, loan);
        return toResponse(loan);
    }

    public LoanResponse cancel(Long id) {
        User student = currentUser();
        LoanRequest loan = findLoan(id);
        if (!loan.getStudent().getId().equals(student.getId())) {
            throw new ForbiddenException("You can only cancel your own loan request");
        }
        if (loan.getStatus() != LoanStatus.PENDING
                && loan.getStatus() != LoanStatus.APPROVED) {
            throw new ConflictException("Only PENDING or APPROVED requests can be cancelled");
        }
        if (loan.getPickupTimestamp() != null) {
            throw new ConflictException("A picked-up loan cannot be cancelled");
        }
        loan.setStatus(LoanStatus.CANCELLED);
        return toResponse(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findPending() {
        return loanRepository.findByStatusOrderByCreatedAtAsc(LoanStatus.PENDING)
                .stream().map(this::toResponse).toList();
    }

    public LoanResponse approve(Long id) {
        LoanRequest loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ConflictException("Only PENDING requests can be approved");
        }

        // Lock the physical item before checking overlapping approved/check-out reservations.
        EquipmentItem item = itemRepository.findByIdForUpdate(loan.getEquipmentItem().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipment item not found: " + loan.getEquipmentItem().getId()));

        if (!item.isActive()) {
            throw new ConflictException("Retired equipment cannot be approved");
        }

        List<LoanRequest> overlapping = loanRepository.findOverlapping(
                item.getId(),
                List.of(LoanStatus.APPROVED, LoanStatus.CHECKED_OUT),
                loan.getStartDate(),
                loan.getEndDate());
        if (!overlapping.isEmpty()) {
            throw new ConflictException("Equipment is unavailable for the requested overlapping dates");
        }

        loan.setStatus(LoanStatus.APPROVED);
        LoanRequest saved = loanRepository.save(loan);
        notificationRepository.save(new Notification(
                loan.getStudent(),
                "Your loan request #" + loan.getId() + " was approved.",
                NotificationType.LOAN_APPROVED));
        return toResponse(saved);
    }

    public LoanResponse decline(Long id) {
        LoanRequest loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ConflictException("Only PENDING requests can be declined");
        }
        loan.setStatus(LoanStatus.DECLINED);
        LoanRequest saved = loanRepository.save(loan);
        notificationRepository.save(new Notification(
                loan.getStudent(),
                "Your loan request #" + loan.getId() + " was declined.",
                NotificationType.LOAN_DECLINED));
        return toResponse(saved);
    }

    public LoanResponse recordPickup(Long id) {
        LoanRequest loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new ConflictException("Only APPROVED requests can be picked up");
        }

        EquipmentItem item = itemRepository.findByIdForUpdate(loan.getEquipmentItem().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipment item not found: " + loan.getEquipmentItem().getId()));

        List<LoanRequest> checkedOut = loanRepository.findByEquipmentItem_IdAndStatus(
                item.getId(), LoanStatus.CHECKED_OUT);
        if (checkedOut.stream().anyMatch(other -> !other.getId().equals(loan.getId()))) {
            throw new ConflictException("This equipment is still checked out");
        }

        loan.setPickupTimestamp(Instant.now());
        loan.setStatus(LoanStatus.CHECKED_OUT);
        return toResponse(loanRepository.save(loan));
    }

    public LoanResponse recordReturn(Long id) {
        LoanRequest loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.CHECKED_OUT) {
            throw new ConflictException("Only CHECKED_OUT requests can be returned");
        }
        loan.setReturnTimestamp(Instant.now());
        loan.setStatus(LoanStatus.RETURNED);
        return toResponse(loanRepository.save(loan));
    }

    private void requireVisible(User currentUser, LoanRequest loan) {
        if (currentUser.getRole().name().equals("STAFF")) {
            return;
        }
        if (!loan.getStudent().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You cannot view another student's loan");
        }
    }

    private User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new ForbiddenException("Authentication is required");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private LoanRequest findLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan request not found: " + id));
    }

    private LoanResponse toResponse(LoanRequest loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getStudent().getId(),
                loan.getStudent().getFullName(),
                loan.getEquipmentItem().getId(),
                loan.getEquipmentItem().getAssetName(),
                loan.getStartDate(),
                loan.getEndDate(),
                loan.getStatus(),
                loan.getPickupTimestamp(),
                loan.getReturnTimestamp(),
                loan.getCreatedAt()
        );
    }
}
