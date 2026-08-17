package com.sicmss.sync.dto;

import java.util.Map;

/**
 * DTO for sync status response.
 */
public class SyncStatusResponseDto {

    private String serverTimestamp;
    private int pendingServerChanges;
    private Map<String, EntitySyncStatus> entityTypes;

    public SyncStatusResponseDto() {}

    public SyncStatusResponseDto(String serverTimestamp, int pendingServerChanges) {
        this.serverTimestamp = serverTimestamp;
        this.pendingServerChanges = pendingServerChanges;
    }

    // Getters and Setters
    public String getServerTimestamp() {
        return serverTimestamp;
    }

    public void setServerTimestamp(String serverTimestamp) {
        this.serverTimestamp = serverTimestamp;
    }

    public int getPendingServerChanges() {
        return pendingServerChanges;
    }

    public void setPendingServerChanges(int pendingServerChanges) {
        this.pendingServerChanges = pendingServerChanges;
    }

    public Map<String, EntitySyncStatus> getEntityTypes() {
        return entityTypes;
    }

    public void setEntityTypes(Map<String, EntitySyncStatus> entityTypes) {
        this.entityTypes = entityTypes;
    }

    /**
     * Inner DTO for entity sync status.
     */
    public static class EntitySyncStatus {
        private String lastModified;
        private int pendingChanges;

        public EntitySyncStatus() {}

        public EntitySyncStatus(String lastModified, int pendingChanges) {
            this.lastModified = lastModified;
            this.pendingChanges = pendingChanges;
        }

        // Getters and Setters
        public String getLastModified() {
            return lastModified;
        }

        public void setLastModified(String lastModified) {
            this.lastModified = lastModified;
        }

        public int getPendingChanges() {
            return pendingChanges;
        }

        public void setPendingChanges(int pendingChanges) {
            this.pendingChanges = pendingChanges;
        }
    }
}
