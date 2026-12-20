package com.crmlite.api.notification.dto;

import java.time.Instant;

import com.crmlite.api.notification.entities.Notification;
import com.crmlite.api.notification.entities.NotificationTarget;

public record NotificationDTO(
        String id,
        String title,
        String body,
        Instant createdAt,
        boolean read
) {
    public static NotificationDTO fromEntity(Notification notification, boolean read) {
        return new NotificationDTO(
                notification.getId(),
                notification.getTitle(),
                notification.getBody(),
                notification.getCreatedAt(),
                read
        );
    }

    public static NotificationDTO fromEntity(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getTitle(),
                notification.getBody(),
                notification.getCreatedAt(),
                false
        );
    }

    public static NotificationDTO fromEntity(NotificationTarget target) {
        return fromEntity(target.getNotification(), target.isRead());
    }
}
