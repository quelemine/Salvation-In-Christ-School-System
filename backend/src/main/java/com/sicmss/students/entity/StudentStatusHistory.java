package com.sicmss.students.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * StudentStatusHistory entity tracking student status changes for audit trail.
 */
@Entity
@Table(name = "student_status_history", indexes = {
    @Index(name = "idx_student_status_history_student_id", columnList = "student_id"),
    @Index(name = "idx_student_status_history_date", columnList = "status_change_date")
})
public class StudentStatusHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private StudentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private StudentStatus newStatus;

    @Column(name = "status_change_date", nullable = false)
    private LocalDateTime statusChangeDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id")
    private User changedByUser;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    // Getters and Setters
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public StudentStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(StudentStatus previousStatus) { this.previousStatus = previousStatus; }

    public StudentStatus getNewStatus() { return newStatus; }
    public void setNewStatus(StudentStatus newStatus) { this.newStatus = newStatus; }

    public LocalDateTime getStatusChangeDate() { return statusChangeDate; }
    public void setStatusChangeDate(LocalDateTime statusChangeDate) { this.statusChangeDate = statusChangeDate; }

    public User getChangedByUser() { return changedByUser; }
    public void setChangedByUser(User changedByUser) { this.changedByUser = changedByUser; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
