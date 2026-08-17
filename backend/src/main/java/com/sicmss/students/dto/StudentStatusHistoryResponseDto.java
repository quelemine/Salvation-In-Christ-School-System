package com.sicmss.students.dto;

import com.sicmss.students.entity.StudentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for student status history response.
 */
public class StudentStatusHistoryResponseDto {

    private UUID id;
    private UUID studentId;
    private StudentStatus previousStatus;
    private StudentStatus newStatus;
    private LocalDateTime statusChangeDate;
    private UUID changedByUserId;
    private String changedByUserName;
    private String reason;
    private String createdAt;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public StudentStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(StudentStatus previousStatus) { this.previousStatus = previousStatus; }

    public StudentStatus getNewStatus() { return newStatus; }
    public void setNewStatus(StudentStatus newStatus) { this.newStatus = newStatus; }

    public LocalDateTime getStatusChangeDate() { return statusChangeDate; }
    public void setStatusChangeDate(LocalDateTime statusChangeDate) { this.statusChangeDate = statusChangeDate; }

    public UUID getChangedByUserId() { return changedByUserId; }
    public void setChangedByUserId(UUID changedByUserId) { this.changedByUserId = changedByUserId; }

    public String getChangedByUserName() { return changedByUserName; }
    public void setChangedByUserName(String changedByUserName) { this.changedByUserName = changedByUserName; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
