package com.sicmss.grades.dto;

import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.grades.entity.AssessmentStatus;

import java.math.BigDecimal;

/**
 * DTO for grade response.
 */
public class GradeResponseDto {

    private String id;
    private String assessmentId;
    private String assessmentTitle;
    private String assessmentType;
    private String assessmentMaximumScore;
    private String studentId;
    private String studentFirstName;
    private String studentLastName;
    private String studentIdNumber;
    private BigDecimal score;
    private BigDecimal percentage;
    private String gradeLetter;
    private BigDecimal gradePoint;
    private String remarks;
    private AssessmentStatus status;
    private String enteredById;
    private String enteredByFirstName;
    private String enteredByLastName;
    private String createdAt;
    private String updatedAt;

    // Sync fields for offline support
    private Long syncVersion;
    private SyncSource syncSource;
    private String lastSyncedAt;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(String assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }

    public String getAssessmentType() {
        return assessmentType;
    }

    public void setAssessmentType(String assessmentType) {
        this.assessmentType = assessmentType;
    }

    public String getAssessmentMaximumScore() {
        return assessmentMaximumScore;
    }

    public void setAssessmentMaximumScore(String assessmentMaximumScore) {
        this.assessmentMaximumScore = assessmentMaximumScore;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public void setStudentFirstName(String studentFirstName) {
        this.studentFirstName = studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }

    public void setStudentLastName(String studentLastName) {
        this.studentLastName = studentLastName;
    }

    public String getStudentIdNumber() {
        return studentIdNumber;
    }

    public void setStudentIdNumber(String studentIdNumber) {
        this.studentIdNumber = studentIdNumber;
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

    public String getEnteredByFirstName() {
        return enteredByFirstName;
    }

    public void setEnteredByFirstName(String enteredByFirstName) {
        this.enteredByFirstName = enteredByFirstName;
    }

    public String getEnteredByLastName() {
        return enteredByLastName;
    }

    public void setEnteredByLastName(String enteredByLastName) {
        this.enteredByLastName = enteredByLastName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getSyncVersion() {
        return syncVersion;
    }

    public void setSyncVersion(Long syncVersion) {
        this.syncVersion = syncVersion;
    }

    public SyncSource getSyncSource() {
        return syncSource;
    }

    public void setSyncSource(SyncSource syncSource) {
        this.syncSource = syncSource;
    }

    public String getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setLastSyncedAt(String lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }
}
