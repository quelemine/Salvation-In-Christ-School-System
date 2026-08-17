package com.sicmss.school.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * AcademicYear entity representing academic years.
 * Includes start date, end date, and active status.
 */
@Entity
@Table(name = "academic_years", indexes = {
    @Index(name = "idx_academic_years_name", columnList = "name"),
    @Index(name = "idx_academic_years_status", columnList = "status")
})
public class AcademicYear extends BaseEntity {

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AcademicYearStatus status = AcademicYearStatus.INACTIVE;

    @Column(name = "description", length = 500)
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
