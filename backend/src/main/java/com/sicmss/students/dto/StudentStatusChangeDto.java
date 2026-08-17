package com.sicmss.students.dto;

import com.sicmss.students.entity.StudentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for changing student status.
 */
public class StudentStatusChangeDto {

    @NotNull(message = "New status is required")
    private StudentStatus newStatus;

    @Size(max = 500, message = "Reason must not exceed 500 characters")
    private String reason;

    // Getters and Setters
    public StudentStatus getNewStatus() { return newStatus; }
    public void setNewStatus(StudentStatus newStatus) { this.newStatus = newStatus; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
