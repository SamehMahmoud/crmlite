package com.crmlite.api.notification.repos;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.crmlite.api.notification.dto.NotificationDTO;
import com.crmlite.api.notification.dto.NotificationSummaryDTO;
import com.crmlite.api.notification.entities.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    @Query(value = """
            WITH recipients AS (
                SELECT user_id
                FROM user_org
                WHERE org_id = :orgId
                  AND role = :role
            ), created_notification AS (
                INSERT INTO notification (id, title, body, org_id, created_at)
                SELECT :notificationId, :title, :body, :orgId, :createdAt
                WHERE EXISTS (SELECT 1 FROM recipients)
                RETURNING id
            ), created_targets AS (
                INSERT INTO notification_target (id, notification_id, user_id, read_at)
                SELECT gen_random_uuid()::varchar, created_notification.id, recipients.user_id, NULL
                FROM created_notification
                CROSS JOIN recipients
                RETURNING user_id
            )
            SELECT user_id FROM created_targets
            """, nativeQuery = true)
    List<String> createForOrganizationRole(
            @Param("notificationId") String notificationId,
            @Param("title") String title,
            @Param("body") String body,
            @Param("orgId") String orgId,
            @Param("createdAt") Instant createdAt,
            @Param("role") String role);

    @Query("""
            SELECT new com.crmlite.api.notification.dto.NotificationDTO(
                n.id, n.title, n.body, n.createdAt,
                CASE WHEN target.readAt IS NULL THEN false ELSE true END
            )
            FROM NotificationTarget target
            JOIN target.notification n
            WHERE n.orgId = :orgId
              AND target.userId = :userId
            ORDER BY n.createdAt DESC
            """)
    List<NotificationDTO> findNotificationsForUser(
            @Param("orgId") String orgId,
            @Param("userId") String userId,
            Pageable pageable);

    @Query("""
            SELECT new com.crmlite.api.notification.dto.NotificationSummaryDTO(COUNT(target))
            FROM NotificationTarget target
            WHERE target.notification.orgId = :orgId
              AND target.userId = :userId
              AND target.readAt IS NULL
            """)
    NotificationSummaryDTO getUnreadNotificationSummaryByOrgIdAndUserId(
            @Param("orgId") String orgId,
            @Param("userId") String userId);

    @Modifying
    @Query("""
            UPDATE NotificationTarget target
            SET target.readAt = COALESCE(target.readAt, :readAt)
            WHERE target.notification.id = :notificationId
              AND target.userId = :userId
            """)
    int markAsRead(
            @Param("notificationId") String notificationId,
            @Param("userId") String userId,
            @Param("readAt") Instant readAt);

    @Query("""
            SELECT DISTINCT notification
            FROM Notification notification
            LEFT JOIN FETCH notification.targets
            WHERE notification.id = :notificationId
            """)
    Optional<Notification> findByIdWithTargets(@Param("notificationId") String notificationId);
}
