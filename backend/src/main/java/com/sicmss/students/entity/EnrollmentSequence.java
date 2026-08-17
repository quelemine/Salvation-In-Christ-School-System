package com.sicmss.students.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.Department;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * EnrollmentSequence entity for concurrency-safe enrollment number generation.
 * Uses optimistic locking with version field to prevent duplicate enrollment numbers.
 */
@Entity
@Table(name = "enrollment_sequence", uniqueConstraints = {
    @UniqueConstraint(name = "uk_enrollment_sequence", columnNames = {"department_id", "academic_year_id"})
})
public class EnrollmentSequence extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "current_sequence", nullable = false)
    private Integer currentSequence = 0;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;

    // Getters and Setters
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public AcademicYear getAcademicYear() { return academicYear; }
    public void setAcademicYear(AcademicYear academicYear) { this.academicYear = academicYear; }

    public Integer getCurrentSequence() { return currentSequence; }
    public void setCurrentSequence(Integer currentSequence) { this.currentSequence = currentSequence; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
