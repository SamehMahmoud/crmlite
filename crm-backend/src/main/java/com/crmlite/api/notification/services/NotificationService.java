package com.crmlite.api.notification.services;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crmlite.api.notification.dto.NotificationDTO;
import com.crmlite.api.notification.dto.NotificationSummaryDTO;
import com.crmlite.api.notification.entities.Notification;
import com.crmlite.api.notification.events.NotificationEvent;
import com.crmlite.api.notification.repos.NotificationRepository;
import com.crmlite.api.organization.entities.UserOrg.UserRole;

@Service
public class NotificationService {

    private static final String ROLE_NOTIFICATION_TITLE = "New notification";
    private static final String ROLE_NOTIFICATION_BODY = "You have a new notification.";

    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(NotificationRepository notificationRepository, ApplicationEventPublisher publisher) {
        this.notificationRepository = notificationRepository;
        this.eventPublisher = publisher;
    }

    @Transactional
    public Notification create(String orgId, UserRole role) {
        if (orgId == null || orgId.isBlank()) {
            throw new IllegalArgumentException("Organization ID is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role is required");
        }

        String notificationId = UUID.randomUUID().toString();
        List<String> recipientIds = notificationRepository.createForOrganizationRole(
                notificationId,
                ROLE_NOTIFICATION_TITLE,
                ROLE_NOTIFICATION_BODY,
                orgId,
                Instant.now(),
                role.name());

        if (recipientIds.isEmpty()) {
            return null;
        }

        Notification result = notificationRepository.findByIdWithTargets(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));

        this.eventPublisher.publishEvent(new NotificationEvent(this, result));
        
        return result;
    }

    @Transactional
    public Notification createNotification(Notification notification) {
        return createNotification(notification, List.of());
    }

    @Transactional
    public Notification createNotification(Notification notification, Collection<String> userIds) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification is required");
        }
        if (userIds == null) {
            throw new IllegalArgumentException("Notification target users are required");
        }

        if (notification.getId() == null) {
            notification.setId(UUID.randomUUID().toString());
        }
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(Instant.now());
        }
        for (String userId : userIds.stream().distinct().toList()) {
            if (userId == null || userId.isBlank()) {
                throw new IllegalArgumentException("Notification target user ID is required");
            }
            notification.addTarget(userId);
        }

        Notification result = notificationRepository.save(notification);
        this.eventPublisher.publishEvent(new NotificationEvent(this, result));
        return result;
    }

    @Transactional(readOnly = true)
    public Notification getNotification(String notificationId) {
        return findNotification(notificationId);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsForUser(String orgId, String targetUserId, Pageable pageable) {
        return notificationRepository.findNotificationsForUser(
                orgId,
                targetUserId,
                pageable);
    }
/*


    @Transactional
    public Notification updateNotification(String notificationId, Notification update) {
        if (update == null) {
            throw new IllegalArgumentException("Notification update is required");
        }

        Notification notification = findNotification(notificationId);
        notification.setTitle(update.getTitle());
        notification.setBody(update.getBody());
        notification.setOrgId(update.getOrgId());

        return notificationRepository.save(notification);
    }

*/

/*

    @Transactional
    public void deleteNotification(String notificationId) {
        notificationRepository.delete(findNotification(notificationId));
    }
*/


    @Transactional(readOnly = true)
    public NotificationSummaryDTO getUnreadCount(String orgId, String userId){
        return this.notificationRepository.getUnreadNotificationSummaryByOrgIdAndUserId(orgId, userId);
    }

    @Transactional
    public void markAsRead(String notificationId, String userId) {
        int updated = notificationRepository.markAsRead(notificationId, userId, Instant.now());
        if (updated == 0) {
            throw new EntityNotFoundException(
                    "Unread notification not found for user: " + userId + ", notification: " + notificationId);
        }
    }

    private Notification findNotification(String notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));
    }
}
