package com.sicmss.school.dto;

import com.sicmss.school.entity.AcademicYearStatus;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for academic year response.
 */
public class AcademicYearResponseDto {

    private UUID id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private AcademicYearStatus status;
    private String description;
    private String createdAt;
    private String updatedAt;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public AcademicYearStatus getStatus() { return status; }
    public void setStatus(AcademicYearStatus status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
