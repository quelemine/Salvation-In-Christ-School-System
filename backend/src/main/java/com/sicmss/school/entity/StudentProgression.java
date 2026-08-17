package com.sicmss.school.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.students.entity.Student;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * StudentProgression entity tracking student academic placement history.
 * Preserves historical records when students are promoted.
 * Updated to reference Student entity and include department tracking.
 */
@Entity
@Table(name = "student_progressions", indexes = {
    @Index(name = "idx_student_progressions_student_id", columnList = "student_id"),
    @Index(name = "idx_student_progressions_department_id", columnList = "department_id"),
    @Index(name = "idx_student_progressions_class_id", columnList = "class_id"),
    @Index(name = "idx_student_progressions_academic_year_id", columnList = "academic_year_id"),
    @Index(name = "idx_student_progressions_enrollment_number", columnList = "enrollment_number"),
    @Index(name = "idx_student_progressions_is_current", columnList = "is_current"),
    @Index(name = "idx_student_progressions_start_date", columnList = "start_date")
})
public class StudentProgression extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "enrollment_number", nullable = false, unique = true, length = 20)
    private String enrollmentNumber;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "promotion_date")
    private LocalDate promotionDate;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "is_current", nullable = false)
    private Boolean current = true;

    // Getters and Setters
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public SchoolClass getSchoolClass() { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }

    public AcademicYear getAcademicYear() { return academicYear; }
    public void setAcademicYear(AcademicYear academicYear) { this.academicYear = academicYear; }

    public String getEnrollmentNumber() { return enrollmentNumber; }
    public void setEnrollmentNumber(String enrollmentNumber) { this.enrollmentNumber = enrollmentNumber; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalDate getPromotionDate() { return promotionDate; }
    public void setPromotionDate(LocalDate promotionDate) { this.promotionDate = promotionDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getCurrent() { return current; }
    public void setCurrent(Boolean current) { this.current = current; }
}
