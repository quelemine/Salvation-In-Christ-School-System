package com.sicmss.sync.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO for sync push response.
 */
public class SyncPushResponseDto {

    private boolean success;
    private int processed;
    private int failed;
    private List<ConflictDto> conflicts;
    private Map<String, String> idMappings;
    private List<SyncErrorDto> errors;
    private String serverTimestamp;

    public SyncPushResponseDto() {}

    public SyncPushResponseDto(boolean success, int processed, int failed, String serverTimestamp) {
        this.success = success;
        this.processed = processed;
        this.failed = failed;
        this.serverTimestamp = serverTimestamp;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getProcessed() {
        return processed;
    }

    public void setProcessed(int processed) {
        this.processed = processed;
    }

    public int getFailed() {
        return failed;
    }

    public void setFailed(int failed) {
        this.failed = failed;
    }

    public List<ConflictDto> getConflicts() {
        return conflicts;
    }

    public void setConflicts(List<ConflictDto> conflicts) {
        this.conflicts = conflicts;
    }

    public Map<String, String> getIdMappings() {
        return idMappings;
    }

    public void setIdMappings(Map<String, String> idMappings) {
        this.idMappings = idMappings;
    }

    public List<SyncErrorDto> getErrors() {
        return errors;
    }

    public void setErrors(List<SyncErrorDto> errors) {
        this.errors = errors;
    }

    public String getServerTimestamp() {
        return serverTimestamp;
    }

    public void setServerTimestamp(String serverTimestamp) {
        this.serverTimestamp = serverTimestamp;
    }

    /**
     * Inner DTO for sync errors.
     */
    public static class SyncErrorDto {
        private String entityType;
        private String entityId;
        private String message;
        private String code;

        public SyncErrorDto() {}

        public SyncErrorDto(String entityType, String entityId, String message, String code) {
            this.entityType = entityType;
            this.entityId = entityId;
            this.message = message;
            this.code = code;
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

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}
