package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentCategory;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateResourceException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentCategoryRepository;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import edu.sst.campusequipmentlending.repository.LoanRequestRepository;
import edu.sst.campusequipmentlending.entity.LoanStatus;
import edu.sst.campusequipmentlending.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@Transactional
public class EquipmentItemService {

    private final EquipmentItemRepository itemRepository;
    private final LendingDeskProfileRepository profileRepository;
    private final EquipmentCategoryRepository categoryRepository;
    private final LoanRequestRepository loanRepository;

    public EquipmentItemService(
            EquipmentItemRepository itemRepository,
            LendingDeskProfileRepository profileRepository,
            EquipmentCategoryRepository categoryRepository,
            LoanRequestRepository loanRepository) {
        this.itemRepository = itemRepository;
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.loanRepository = loanRepository;
    }

    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        requireTagAvailable(request.assetTag(), null);
        LendingDeskProfile owner = findOwner(request.ownerId());

        EquipmentItem item = new EquipmentItem(
                request.assetTag().trim(),
                request.assetName().trim(),
                request.description().trim(),
                owner
        );
        item.setCategories(resolveCategories(request.categories()));
        return toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return itemRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return toResponse(findItem(id));
    }

    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = findItem(id);
        requireTagAvailable(request.assetTag(), id);
        LendingDeskProfile owner = findOwner(request.ownerId());

        item.setAssetTag(request.assetTag().trim());
        item.setAssetName(request.assetName().trim());
        item.setDescription(request.description().trim());
        item.setCategories(resolveCategories(request.categories()));
        item.setOwner(owner);
        return toResponse(itemRepository.save(item));
    }

    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = findItem(id);

        // PATCH intentionally ignores null values; explicit null never clears a field.
        if (request.assetTag() != null) {
            requireTagAvailable(request.assetTag(), id);
            item.setAssetTag(request.assetTag().trim());
        }
        if (request.assetName() != null) {
            item.setAssetName(request.assetName().trim());
        }
        if (request.description() != null) {
            item.setDescription(request.description().trim());
        }
        if (request.categories() != null) {
            item.setCategories(resolveCategories(request.categories()));
        }
        if (request.ownerId() != null) {
            item.setOwner(findOwner(request.ownerId()));
        }
        if (request.active() != null) {
            item.setActive(request.active());
        }
        return toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        return itemRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        findOwner(ownerId); // Verify the owner exists before returning its listings.
        return itemRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public EquipmentItemResponse retire(Long id) {
        EquipmentItem item = findItem(id);
        item.retire();
        return toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAvailable(
            LocalDate startDate, LocalDate endDate, String category) {
        if (startDate == null || endDate == null) {
            throw new BadRequestException("Both startDate and endDate are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        List<EquipmentItem> candidates = category == null || category.trim().isEmpty()
                ? itemRepository.findByActiveTrue()
                : itemRepository.findAvailableByCategory(category);

        return candidates.stream()
                .filter(item -> loanRepository.findOverlapping(
                        item.getId(),
                        List.of(LoanStatus.APPROVED, LoanStatus.CHECKED_OUT),
                        startDate,
                        endDate).isEmpty())
                .map(this::toResponse)
                .toList();
    }

    private EquipmentItem findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment item not found: " + id));
    }

    private LendingDeskProfile findOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Lending desk owner not found: " + ownerId));
    }

    private void requireTagAvailable(String assetTag, Long currentId) {
        itemRepository.findByAssetTagIgnoreCase(assetTag.trim()).ifPresent(item -> {
            if (currentId == null || !item.getId().equals(currentId)) {
                throw new DuplicateResourceException("Asset tag already exists: " + assetTag);
            }
        });
    }

    private Set<EquipmentCategory> resolveCategories(Set<String> names) {
        if (names == null) {
            return new HashSet<>();
        }
        Set<EquipmentCategory> categories = new HashSet<>();
        for (String name : names) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            String trimmedName = name.trim();
            EquipmentCategory category = categoryRepository.findByNameIgnoreCase(trimmedName)
                    .orElseGet(() -> categoryRepository.save(new EquipmentCategory(trimmedName)));
            categories.add(category);
        }
        return categories;
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        Set<String> categories = item.getCategories().stream()
                .map(EquipmentCategory::getName)
                .collect(Collectors.toCollection(TreeSet::new));
        return new EquipmentItemResponse(
                item.getId(),
                item.getAssetTag(),
                item.getAssetName(),
                item.getDescription(),
                categories,
                item.getOwner().getId(),
                item.getOwner().getDeskName()
        );
    }
}
