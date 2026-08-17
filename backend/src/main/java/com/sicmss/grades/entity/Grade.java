package com.sicmss.grades.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.grades.entity.Assessment;
import com.sicmss.students.entity.Student;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

/**
 * Entity for student grades.
 */
@Entity
@Table(name = "grades", indexes = {
    @Index(name = "idx_grades_assessment_id", columnList = "assessment_id"),
    @Index(name = "idx_grades_student_id", columnList = "student_id"),
    @Index(name = "idx_grades_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_grades_assessment_student", columnNames = {"assessment_id", "student_id"})
})
@SQLDelete(sql = "UPDATE grades SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class Grade extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "score", nullable = false)
    private BigDecimal score;

    @Column(name = "percentage", nullable = false)
    private BigDecimal percentage;

    @Column(name = "grade_letter", length = 5)
    private String gradeLetter;

    @Column(name = "grade_point")
    private BigDecimal gradePoint;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssessmentStatus status = AssessmentStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entered_by_id")
    private User enteredBy;

    // Constructors
    public Grade() {}

    public Grade(Assessment assessment, Student student, BigDecimal score, BigDecimal percentage) {
        this.assessment = assessment;
        this.student = student;
        this.score = score;
        this.percentage = percentage;
    }

    // Getters and Setters
    public Assessment getAssessment() {
        return assessment;
    }

    public void setAssessment(Assessment assessment) {
        this.assessment = assessment;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public BigDecimal getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(BigDecimal gradePoint) {
        this.gradePoint = gradePoint;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public AssessmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssessmentStatus status) {
        this.status = status;
    }

    public User getEnteredBy() {
        return enteredBy;
    }

    public void setEnteredBy(User enteredBy) {
        this.enteredBy = enteredBy;
    }
}
