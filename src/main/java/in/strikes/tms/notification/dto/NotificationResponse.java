package in.strikes.tms.notification.dto;

import in.strikes.tms.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long tripId,
        NotificationType type,
        String title,
        String message,
        Boolean read,
        LocalDateTime createdAt
) {}
