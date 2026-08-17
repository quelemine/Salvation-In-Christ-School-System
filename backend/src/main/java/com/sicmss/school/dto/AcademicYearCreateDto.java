package com.sicmss.school.dto;

import com.sicmss.school.entity.AcademicYearStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO for creating an academic year.
 */
public class AcademicYearCreateDto {

    @NotBlank(message = "Academic year name is required")
    @Size(max = 50, message = "Academic year name must not exceed 50 characters")
    private String name;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private AcademicYearStatus status = AcademicYearStatus.INACTIVE;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    // Getters and Setters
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
}
