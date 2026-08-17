package com.sicmss.communication.dto;

import com.sicmss.communication.entity.AnnouncementStatus;
import com.sicmss.communication.entity.Priority;
import com.sicmss.communication.entity.TargetAudience;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for announcement responses.
 */
public class AnnouncementResponseDto {

    private UUID id;
    private UUID createdById;
    private String createdByFirstName;
    private String createdByLastName;
    private String title;
    private String content;
    private TargetAudience targetAudience;
    private UUID targetClassId;
    private String targetClassName;
    private UUID targetDepartmentId;
    private String targetDepartmentName;
    private Priority priority;
    private AnnouncementStatus status;
    private LocalDate publishDate;
    private LocalDate expiryDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCreatedById() { return createdById; }
    public void setCreatedById(UUID createdById) { this.createdById = createdById; }

    public String getCreatedByFirstName() { return createdByFirstName; }
    public void setCreatedByFirstName(String createdByFirstName) { this.createdByFirstName = createdByFirstName; }

    public String getCreatedByLastName() { return createdByLastName; }
    public void setCreatedByLastName(String createdByLastName) { this.createdByLastName = createdByLastName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public TargetAudience getTargetAudience() { return targetAudience; }
    public void setTargetAudience(TargetAudience targetAudience) { this.targetAudience = targetAudience; }

    public UUID getTargetClassId() { return targetClassId; }
    public void setTargetClassId(UUID targetClassId) { this.targetClassId = targetClassId; }

    public String getTargetClassName() { return targetClassName; }
    public void setTargetClassName(String targetClassName) { this.targetClassName = targetClassName; }

    public UUID getTargetDepartmentId() { return targetDepartmentId; }
    public void setTargetDepartmentId(UUID targetDepartmentId) { this.targetDepartmentId = targetDepartmentId; }

    public String getTargetDepartmentName() { return targetDepartmentName; }
    public void setTargetDepartmentName(String targetDepartmentName) { this.targetDepartmentName = targetDepartmentName; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public AnnouncementStatus getStatus() { return status; }
    public void setStatus(AnnouncementStatus status) { this.status = status; }

    public LocalDate getPublishDate() { return publishDate; }
    public void setPublishDate(LocalDate publishDate) { this.publishDate = publishDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
