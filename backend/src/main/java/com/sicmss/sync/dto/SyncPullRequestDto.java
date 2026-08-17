package com.sicmss.sync.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for sync pull request.
 */
public class SyncPullRequestDto {

    @NotNull
    private LocalDateTime lastSyncTimestamp;

    @NotEmpty
    private List<String> entityTypes;

    private int clientChangesCount;

    public SyncPullRequestDto() {}

    public SyncPullRequestDto(LocalDateTime lastSyncTimestamp, List<String> entityTypes, int clientChangesCount) {
        this.lastSyncTimestamp = lastSyncTimestamp;
        this.entityTypes = entityTypes;
        this.clientChangesCount = clientChangesCount;
    }

    // Getters and Setters
    public LocalDateTime getLastSyncTimestamp() {
        return lastSyncTimestamp;
    }

    public void setLastSyncTimestamp(LocalDateTime lastSyncTimestamp) {
        this.lastSyncTimestamp = lastSyncTimestamp;
    }

    public List<String> getEntityTypes() {
        return entityTypes;
    }

    public void setEntityTypes(List<String> entityTypes) {
        this.entityTypes = entityTypes;
    }

    public int getClientChangesCount() {
        return clientChangesCount;
    }

    public void setClientChangesCount(int clientChangesCount) {
        this.clientChangesCount = clientChangesCount;
    }
}
