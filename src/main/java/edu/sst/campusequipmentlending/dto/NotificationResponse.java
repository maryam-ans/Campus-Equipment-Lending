package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String message,
        NotificationType notificationType,
        boolean read,
        Instant createdAt
) {
}
