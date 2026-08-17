package com.sicmss.sync.dto;

import com.sicmss.sync.entity.enums.ActionType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for sync push request.
 */
public class SyncPushRequestDto {

    @NotNull
    private LocalDateTime clientTimestamp;

    @NotEmpty
    private List<SyncChangeDto> changes;

    public SyncPushRequestDto() {}

    public SyncPushRequestDto(LocalDateTime clientTimestamp, List<SyncChangeDto> changes) {
        this.clientTimestamp = clientTimestamp;
        this.changes = changes;
    }

    // Getters and Setters
    public LocalDateTime getClientTimestamp() {
        return clientTimestamp;
    }

    public void setClientTimestamp(LocalDateTime clientTimestamp) {
        this.clientTimestamp = clientTimestamp;
    }

    public List<SyncChangeDto> getChanges() {
        return changes;
    }

    public void setChanges(List<SyncChangeDto> changes) {
        this.changes = changes;
    }

    /**
     * Inner DTO for individual sync changes.
     */
    public static class SyncChangeDto {
        @NotEmpty
        private String entityType;

        @NotEmpty
        private String entityId;

        @NotNull
        private ActionType action;

        @NotNull
        private Object payload;

        @NotNull
        private Long clientSyncVersion;

        public SyncChangeDto() {}

        public SyncChangeDto(String entityType, String entityId, ActionType action, Object payload, Long clientSyncVersion) {
            this.entityType = entityType;
            this.entityId = entityId;
            this.action = action;
            this.payload = payload;
            this.clientSyncVersion = clientSyncVersion;
        }

        // Getters and Setters
        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }

        public String getEntityId() {
            return entityId;
        }

        public void setEntityId(String entityId) {
            this.entityId = entityId;
        }

        public ActionType getAction() {
            return action;
        }

        public void setAction(ActionType action) {
            this.action = action;
        }

        public Object getPayload() {
            return payload;
        }

        public void setPayload(Object payload) {
            this.payload = payload;
        }

        public Long getClientSyncVersion() {
            return clientSyncVersion;
        }

        public void setClientSyncVersion(Long clientSyncVersion) {
            this.clientSyncVersion = clientSyncVersion;
        }
    }
}
