package com.sicmss.sync.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO for sync pull response.
 */
public class SyncPullResponseDto {

    private boolean success;
    private String syncTimestamp;
    private Map<String, List<Object>> entities;
    private Map<String, List<String>> deletedEntities;

    public SyncPullResponseDto() {}

    public SyncPullResponseDto(boolean success, String syncTimestamp) {
        this.success = success;
        this.syncTimestamp = syncTimestamp;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getSyncTimestamp() {
        return syncTimestamp;
    }

    public void setSyncTimestamp(String syncTimestamp) {
        this.syncTimestamp = syncTimestamp;
    }

    public Map<String, List<Object>> getEntities() {
        return entities;
    }

    public void setEntities(Map<String, List<Object>> entities) {
        this.entities = entities;
    }

    public Map<String, List<String>> getDeletedEntities() {
        return deletedEntities;
    }

    public void setDeletedEntities(Map<String, List<String>> deletedEntities) {
        this.deletedEntities = deletedEntities;
    }
}
