package com.crmlite.api.notification.dto;

public record NotificationSummaryDTO(int unreadCount) {
    public NotificationSummaryDTO(long unreadCount) {
        this(Math.toIntExact(unreadCount));
    }
}
