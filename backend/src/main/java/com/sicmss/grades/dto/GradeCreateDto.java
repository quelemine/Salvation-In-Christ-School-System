package com.sicmss.grades.dto;

import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.grades.entity.AssessmentStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO for creating grades.
 */
public class GradeCreateDto {

    @NotNull(message = "Assessment ID is required")
    private String assessmentId;

    @NotNull(message = "Student ID is required")
    private String studentId;

    @NotNull(message = "Score is required")
    private BigDecimal score;

    private BigDecimal percentage;
    private String gradeLetter;
    private BigDecimal gradePoint;
    private String remarks;
    private AssessmentStatus status = AssessmentStatus.DRAFT;
    private String enteredById;

    // Sync fields for offline support
    private SyncSource syncSource = SyncSource.SERVER;

    // Getters and Setters
    public String getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(String assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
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

    public String getEnteredById() {
        return enteredById;
    }

    public void setEnteredById(String enteredById) {
        this.enteredById = enteredById;
    }

    public SyncSource getSyncSource() {
        return syncSource;
    }

    public void setSyncSource(SyncSource syncSource) {
        this.syncSource = syncSource;
    }
}
