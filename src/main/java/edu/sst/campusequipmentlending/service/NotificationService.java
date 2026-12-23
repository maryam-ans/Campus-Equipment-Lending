package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.NotificationResponse;
import edu.sst.campusequipmentlending.entity.Notification;
import edu.sst.campusequipmentlending.entity.User;
import edu.sst.campusequipmentlending.exception.ForbiddenException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.NotificationRepository;
import edu.sst.campusequipmentlending.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findMyNotifications() {
        User currentUser = currentUser();
        return notificationRepository.findByRecipient_IdOrderByCreatedAtDesc(currentUser.getId())
                .stream().map(this::toResponse).toList();
    }

    public NotificationResponse markRead(Long notificationId) {
        User currentUser = currentUser();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found: " + notificationId));
        if (!notification.getRecipient().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You cannot access another student's notifications");
        }
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    private User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new ForbiddenException("Authentication is required");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
