package com.sicmss.communication.repository;

import com.sicmss.communication.entity.Notification;
import com.sicmss.communication.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Notification entity.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Query("SELECT n FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId ORDER BY n.createdAt DESC")
    Page<Notification> findByUser(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT n FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId AND n.isRead = false ORDER BY n.createdAt DESC")
    Page<Notification> findUnread(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT n FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId AND n.type = :type ORDER BY n.createdAt DESC")
    Page<Notification> findByUserAndType(@Param("userId") UUID userId, @Param("type") NotificationType type, Pageable pageable);

    @Query("SELECT COUNT(n) FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId AND n.isRead = false")
    Long countUnread(@Param("userId") UUID userId);

    @Query("SELECT n FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.message) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Notification> search(@Param("userId") UUID userId, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT n FROM Notification n JOIN n.user u WHERE n.deletedAt IS NULL AND u.id = :userId AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findRecentUnread(@Param("userId") UUID userId);
}
