package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // Find by user ID
    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.request " +
           "WHERE n.user.id = :userId " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    // Find unread notifications
    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.request " +
           "WHERE n.user.id = :userId " +
           "AND n.isRead = false " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findUnreadByUserId(@Param("userId") UUID userId, Pageable pageable);

    // Count unread notifications
    @Query("SELECT COUNT(n) FROM Notification n " +
           "WHERE n.user.id = :userId " +
           "AND n.isRead = false")
    Long countUnreadByUserId(@Param("userId") UUID userId);

    // Mark all as read
    @Modifying
    @Query("UPDATE Notification n " +
           "SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP " +
           "WHERE n.user.id = :userId " +
           "AND n.isRead = false")
    void markAllAsReadByUserId(@Param("userId") UUID userId);

    // Mark single as read
    @Modifying
    @Query("UPDATE Notification n " +
           "SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP " +
           "WHERE n.id = :notificationId")
    void markAsRead(@Param("notificationId") UUID notificationId);

    @Modifying
    @Query("DELETE FROM Notification n " +
           "WHERE n.id = :notificationId " +
           "  AND n.user.id = :userId")
    int deleteByIdAndUserId(
        @Param("notificationId") UUID notificationId,
        @Param("userId") UUID userId
    );

    // Opsional: kalau mau cek dulu sebelum delete
    boolean existsByIdAndUserId(UUID id, UUID userId);
}
