package com.sicmss.sync.repository;

import com.sicmss.sync.entity.SyncQueue;
import com.sicmss.sync.entity.enums.SyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SyncQueue entity.
 */
@Repository
public interface SyncQueueRepository extends JpaRepository<SyncQueue, UUID> {

    /**
     * Find pending sync items by entity type.
     */
    List<SyncQueue> findBySyncStatusAndEntityType(SyncStatus syncStatus, String entityType);

    /**
     * Find all pending sync items.
     */
    List<SyncQueue> findBySyncStatus(SyncStatus syncStatus);

    /**
     * Find sync items by entity ID.
     */
    Optional<SyncQueue> findByEntityId(String entityId);

    /**
     * Find sync items by entity type and entity ID.
     */
    Optional<SyncQueue> findByEntityTypeAndEntityId(String entityType, String entityId);

    /**
     * Count pending sync items by entity type.
     */
    long countBySyncStatusAndEntityType(SyncStatus syncStatus, String entityType);

    /**
     * Count all pending sync items.
     */
    long countBySyncStatus(SyncStatus syncStatus);

    /**
     * Find sync items created after a timestamp.
     */
    @Query("SELECT sq FROM SyncQueue sq WHERE sq.createdAt > :timestamp")
    List<SyncQueue> findCreatedAfter(@Param("timestamp") LocalDateTime timestamp);

    /**
     * Find failed sync items with retry count below threshold.
     */
    @Query("SELECT sq FROM SyncQueue sq WHERE sq.syncStatus = :status AND sq.retryCount < :maxRetries")
    List<SyncQueue> findFailedWithRetryCountBelow(@Param("status") SyncStatus status, @Param("maxRetries") int maxRetries);

    /**
     * Delete completed sync items older than specified days.
     */
    @Query("DELETE FROM SyncQueue sq WHERE sq.syncStatus = :status AND sq.processedAt < :cutoffDate")
    void deleteOldCompleted(@Param("status") SyncStatus status, @Param("cutoffDate") LocalDateTime cutoffDate);
}
