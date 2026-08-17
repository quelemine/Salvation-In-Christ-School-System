package com.sicmss.sync.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sicmss.common.dto.ApiResponse;
import com.sicmss.sync.dto.*;
import com.sicmss.sync.entity.SyncQueue;
import com.sicmss.sync.entity.enums.ActionType;
import com.sicmss.sync.entity.enums.SyncStatus;
import com.sicmss.sync.repository.SyncQueueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service for synchronization operations.
 * Handles push/pull of changes between client and server.
 */
@Service
public class SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncService.class);
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final int MAX_RETRY_COUNT = 3;

    private final SyncQueueRepository syncQueueRepository;
    private final ObjectMapper objectMapper;

    public SyncService(SyncQueueRepository syncQueueRepository, ObjectMapper objectMapper) {
        this.syncQueueRepository = syncQueueRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Process push request from client.
     * Uploads offline changes to server.
     */
    @Transactional
    public SyncPushResponseDto pushChanges(SyncPushRequestDto request) {
        log.info("Processing sync push request with {} changes", request.getChanges().size());

        SyncPushResponseDto response = new SyncPushResponseDto();
        response.setServerTimestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER));

        int processed = 0;
        int failed = 0;
        List<ConflictDto> conflicts = new ArrayList<>();
        Map<String, String> idMappings = new HashMap<>();
        List<SyncPushResponseDto.SyncErrorDto> errors = new ArrayList<>();

        try {
            for (SyncPushRequestDto.SyncChangeDto change : request.getChanges()) {
                try {
                    processChange(change, conflicts, idMappings);
                    processed++;
                } catch (ConflictException e) {
                    log.warn("Conflict detected for entity {} {}: {}", change.getEntityType(), change.getEntityId(), e.getMessage());
                    conflicts.add(e.getConflict());
                    failed++;
                } catch (Exception e) {
                    log.error("Error processing change for entity {} {}: {}", change.getEntityType(), change.getEntityId(), e.getMessage(), e);
                    errors.add(new SyncPushResponseDto.SyncErrorDto(
                        change.getEntityType(),
                        change.getEntityId(),
                        e.getMessage(),
                        "PROCESSING_ERROR"
                    ));
                    failed++;
                }
            }

            response.setSuccess(true);
            response.setProcessed(processed);
            response.setFailed(failed);
            response.setConflicts(conflicts);
            response.setIdMappings(idMappings);
            response.setErrors(errors);

            log.info("Sync push completed: {} processed, {} failed, {} conflicts", processed, failed, conflicts.size());

        } catch (Exception e) {
            log.error("Fatal error during sync push", e);
            response.setSuccess(false);
            response.setProcessed(processed);
            response.setFailed(request.getChanges().size() - processed);
            errors.add(new SyncPushResponseDto.SyncErrorDto(
                "SYSTEM",
                null,
                "System error: " + e.getMessage(),
                "SYSTEM_ERROR"
            ));
            response.setErrors(errors);
        }

        return response;
    }

    /**
     * Process pull request from client.
     * Downloads server changes to client.
     */
    public SyncPullResponseDto pullChanges(SyncPullRequestDto request) {
        log.info("Processing sync pull request for entity types: {}", request.getEntityTypes());

        SyncPullResponseDto response = new SyncPullResponseDto();
        response.setSyncTimestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER));

        try {
            LocalDateTime lastSync = request.getLastSyncTimestamp();
            Map<String, List<Object>> entities = new HashMap<>();
            Map<String, List<String>> deletedEntities = new HashMap<>();

            // For now, return empty data structure
            // This will be implemented when specific entities are extended with sync support
            for (String entityType : request.getEntityTypes()) {
                entities.put(entityType, new ArrayList<>());
                deletedEntities.put(entityType, new ArrayList<>());
            }

            response.setEntities(entities);
            response.setDeletedEntities(deletedEntities);
            response.setSuccess(true);

            log.info("Sync pull completed for {} entity types", request.getEntityTypes().size());

        } catch (Exception e) {
            log.error("Error during sync pull", e);
            response.setSuccess(false);
        }

        return response;
    }

    /**
     * Get synchronization status.
     */
    public SyncStatusResponseDto getSyncStatus() {
        log.info("Getting sync status");

        SyncStatusResponseDto response = new SyncStatusResponseDto();
        response.setServerTimestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER));

        try {
            long pendingCount = syncQueueRepository.countBySyncStatus(SyncStatus.PENDING);
            response.setPendingServerChanges((int) pendingCount);

            Map<String, SyncStatusResponseDto.EntitySyncStatus> entityStatus = new HashMap<>();
            
            // Get pending counts by entity type
            String[] entityTypes = {"ATTENDANCE", "GRADE", "PAYMENT", "STUDENT"};
            for (String entityType : entityTypes) {
                long count = syncQueueRepository.countBySyncStatusAndEntityType(SyncStatus.PENDING, entityType);
                entityStatus.put(entityType, new SyncStatusResponseDto.EntitySyncStatus(
                    LocalDateTime.now().format(TIMESTAMP_FORMATTER),
                    (int) count
                ));
            }

            response.setEntityTypes(entityStatus);

        } catch (Exception e) {
            log.error("Error getting sync status", e);
        }

        return response;
    }

    /**
     * Process individual change.
     */
    private void processChange(SyncPushRequestDto.SyncChangeDto change,
                                List<ConflictDto> conflicts,
                                Map<String, String> idMappings) throws ConflictException {

        log.debug("Processing change: {} {} {}", change.getAction(), change.getEntityType(), change.getEntityId());

        try {
            // Check for existing sync queue item
            Optional<SyncQueue> existing = syncQueueRepository.findByEntityTypeAndEntityId(
                change.getEntityType(), change.getEntityId()
            );

            if (existing.isPresent()) {
                SyncQueue existingItem = existing.get();

                // Check for conflict based on sync version
                if (existingItem.getSyncStatus() == SyncStatus.PROCESSING) {
                    throw new ConflictException(new ConflictDto(
                        change.getEntityType(),
                        change.getEntityId(),
                        "sync_version",
                        change.getClientSyncVersion(),
                        "SERVER_PROCESSING",
                        "MANUAL"
                    ));
                }

                // Update existing item
                existingItem.setActionType(change.getAction());
                existingItem.setPayload(objectMapper.writeValueAsString(change.getPayload()));
                existingItem.setClientTimestamp(LocalDateTime.now());
                existingItem.setSyncStatus(SyncStatus.PENDING);
                existingItem.setRetryCount(0);
                existingItem.setErrorMessage(null);

                syncQueueRepository.save(existingItem);
            } else {
                // Create new sync queue item
                SyncQueue newItem = new SyncQueue(
                    change.getEntityType(),
                    change.getEntityId(),
                    change.getAction(),
                    objectMapper.writeValueAsString(change.getPayload())
                );
                newItem.setClientTimestamp(LocalDateTime.now());
                newItem.setSyncStatus(SyncStatus.PENDING);

                syncQueueRepository.save(newItem);
            }

            log.debug("Change processed successfully: {} {}", change.getEntityType(), change.getEntityId());

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("JSON processing error for change {} {}: {}", change.getEntityType(), change.getEntityId(), e.getMessage());
            throw new RuntimeException("Failed to process change payload", e);
        }
    }

    /**
     * Retry failed sync items.
     */
    @Transactional
    public void retryFailedSyncs() {
        log.info("Retrying failed sync items");
        
        List<SyncQueue> failedItems = syncQueueRepository.findFailedWithRetryCountBelow(
            SyncStatus.FAILED, MAX_RETRY_COUNT
        );

        for (SyncQueue item : failedItems) {
            item.setSyncStatus(SyncStatus.PENDING);
            item.setRetryCount(item.getRetryCount() + 1);
            item.setErrorMessage(null);
            syncQueueRepository.save(item);
        }

        log.info("Retried {} failed sync items", failedItems.size());
    }

    /**
     * Clean up old completed sync items.
     */
    @Transactional
    public void cleanupOldSyncItems() {
        log.info("Cleaning up old completed sync items");
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        syncQueueRepository.deleteOldCompleted(SyncStatus.COMPLETED, cutoffDate);
        
        log.info("Cleanup completed");
    }

    /**
     * Custom exception for conflicts.
     */
    private static class ConflictException extends Exception {
        private final ConflictDto conflict;

        public ConflictException(ConflictDto conflict) {
            super("Conflict detected");
            this.conflict = conflict;
        }

        public ConflictDto getConflict() {
            return conflict;
        }
    }
}
