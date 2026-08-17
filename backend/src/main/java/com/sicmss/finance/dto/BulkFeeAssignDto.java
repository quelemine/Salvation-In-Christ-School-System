package com.sicmss.finance.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * DTO for bulk fee assignment to multiple students
 */
public class BulkFeeAssignDto {

    @NotNull(message = "Fee structure ID is required")
    private UUID feeStructureId;

    @NotNull(message = "Student IDs are required")
    private List<UUID> studentIds;

    private String notes;

    // Getters and Setters
    public UUID getFeeStructureId() {
        return feeStructureId;
    }

    public void setFeeStructureId(UUID feeStructureId) {
        this.feeStructureId = feeStructureId;
    }

    public List<UUID> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<UUID> studentIds) {
        this.studentIds = studentIds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
