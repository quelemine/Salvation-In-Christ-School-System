package com.sicmss.sync.dto;

/**
 * DTO for conflict information.
 */
public class ConflictDto {

    private String entityType;
    private String entityId;
    private String field;
    private Object localValue;
    private Object serverValue;
    private String resolutionStrategy;

    public ConflictDto() {}

    public ConflictDto(String entityType, String entityId, String field, Object localValue, Object serverValue, String resolutionStrategy) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.field = field;
        this.localValue = localValue;
        this.serverValue = serverValue;
        this.resolutionStrategy = resolutionStrategy;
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

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Object getLocalValue() {
        return localValue;
    }

    public void setLocalValue(Object localValue) {
        this.localValue = localValue;
    }

    public Object getServerValue() {
        return serverValue;
    }

    public void setServerValue(Object serverValue) {
        this.serverValue = serverValue;
    }

    public String getResolutionStrategy() {
        return resolutionStrategy;
    }

    public void setResolutionStrategy(String resolutionStrategy) {
        this.resolutionStrategy = resolutionStrategy;
    }
}
