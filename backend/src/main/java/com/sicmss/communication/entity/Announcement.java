package com.sicmss.communication.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;

import java.util.UUID;

/**
 * Announcement entity representing school announcements.
 */
@Entity
@Table(name = "announcements", indexes = {
    @Index(name = "idx_announcements_created_by", columnList = "created_by_id"),
    @Index(name = "idx_announcements_target_audience", columnList = "target_audience"),
    @Index(name = "idx_announcements_priority", columnList = "priority"),
    @Index(name = "idx_announcements_status", columnList = "status"),
    @Index(name = "idx_announcements_publish_date", columnList = "publish_date")
})
public class Announcement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_audience", nullable = false, length = 30)
    private TargetAudience targetAudience;

    @Column(name = "target_class_id")
    private UUID targetClassId;

    @Column(name = "target_department_id")
    private UUID targetDepartmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 10)
    private Priority priority = Priority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AnnouncementStatus status = AnnouncementStatus.DRAFT;

    @Column(name = "publish_date")
    private java.time.LocalDate publishDate;

    @Column(name = "expiry_date")
    private java.time.LocalDate expiryDate;

    // Getters and Setters
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public TargetAudience getTargetAudience() { return targetAudience; }
    public void setTargetAudience(TargetAudience targetAudience) { this.targetAudience = targetAudience; }

    public UUID getTargetClassId() { return targetClassId; }
    public void setTargetClassId(UUID targetClassId) { this.targetClassId = targetClassId; }

    public UUID getTargetDepartmentId() { return targetDepartmentId; }
    public void setTargetDepartmentId(UUID targetDepartmentId) { this.targetDepartmentId = targetDepartmentId; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public AnnouncementStatus getStatus() { return status; }
    public void setStatus(AnnouncementStatus status) { this.status = status; }

    public java.time.LocalDate getPublishDate() { return publishDate; }
    public void setPublishDate(java.time.LocalDate publishDate) { this.publishDate = publishDate; }

    public java.time.LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(java.time.LocalDate expiryDate) { this.expiryDate = expiryDate; }
}
