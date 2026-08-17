package com.sicmss.students.dto;

import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.students.entity.Gender;
import com.sicmss.students.entity.StudentStatus;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for student response.
 */
public class StudentResponseDto {

    private UUID id;
    private String studentId;
    private String admissionNumber;
    private String firstName;
    private String middleName;
    private String lastName;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String nationality;
    private String profileImage;
    private String address;
    private String medicalSummary;
    private LocalDate admissionDate;
    private String previousSchool;
    private StudentStatus studentStatus;
    private UUID userId;
    private String createdAt;
    private String updatedAt;
    
    // Current class information from StudentProgression
    private UUID currentClassId;
    private String currentClassName;
    private String currentClassCode;
    private UUID currentAcademicYearId;
    private String currentAcademicYearName;
    private UUID currentDepartmentId;
    private String currentDepartmentName;
    private String currentDepartmentCode;

    // Temporary password for new registrations
    private String temporaryPassword;

    // Sync fields for offline caching
    private Long syncVersion;
    private SyncSource syncSource;
    private String lastSyncedAt;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getAdmissionNumber() { return admissionNumber; }
    public void setAdmissionNumber(String admissionNumber) { this.admissionNumber = admissionNumber; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getMedicalSummary() { return medicalSummary; }
    public void setMedicalSummary(String medicalSummary) { this.medicalSummary = medicalSummary; }

    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate admissionDate) { this.admissionDate = admissionDate; }

    public String getPreviousSchool() { return previousSchool; }
    public void setPreviousSchool(String previousSchool) { this.previousSchool = previousSchool; }

    public StudentStatus getStudentStatus() { return studentStatus; }
    public void setStudentStatus(StudentStatus studentStatus) { this.studentStatus = studentStatus; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    // Current class information getters and setters
    public UUID getCurrentClassId() { return currentClassId; }
    public void setCurrentClassId(UUID currentClassId) { this.currentClassId = currentClassId; }

    public String getCurrentClassName() { return currentClassName; }
    public void setCurrentClassName(String currentClassName) { this.currentClassName = currentClassName; }

    public String getCurrentClassCode() { return currentClassCode; }
    public void setCurrentClassCode(String currentClassCode) { this.currentClassCode = currentClassCode; }

    public UUID getCurrentAcademicYearId() { return currentAcademicYearId; }
    public void setCurrentAcademicYearId(UUID currentAcademicYearId) { this.currentAcademicYearId = currentAcademicYearId; }

    public String getCurrentAcademicYearName() { return currentAcademicYearName; }
    public void setCurrentAcademicYearName(String currentAcademicYearName) { this.currentAcademicYearName = currentAcademicYearName; }

    public UUID getCurrentDepartmentId() { return currentDepartmentId; }
    public void setCurrentDepartmentId(UUID currentDepartmentId) { this.currentDepartmentId = currentDepartmentId; }

    public String getCurrentDepartmentName() { return currentDepartmentName; }
    public void setCurrentDepartmentName(String currentDepartmentName) { this.currentDepartmentName = currentDepartmentName; }

    public String getCurrentDepartmentCode() { return currentDepartmentCode; }
    public void setCurrentDepartmentCode(String currentDepartmentCode) { this.currentDepartmentCode = currentDepartmentCode; }

    public String getTemporaryPassword() { return temporaryPassword; }
    public void setTemporaryPassword(String temporaryPassword) { this.temporaryPassword = temporaryPassword; }

    public Long getSyncVersion() { return syncVersion; }
    public void setSyncVersion(Long syncVersion) { this.syncVersion = syncVersion; }

    public SyncSource getSyncSource() { return syncSource; }
    public void setSyncSource(SyncSource syncSource) { this.syncSource = syncSource; }

    public String getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(String lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}
