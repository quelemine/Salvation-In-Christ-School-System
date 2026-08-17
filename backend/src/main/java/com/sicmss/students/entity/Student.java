package com.sicmss.students.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Student entity representing student profiles with permanent identity.
 * Each student has a permanent student_id (STU-XXXXXX) that never changes.
 */
@Entity
@Table(name = "students", indexes = {
    @Index(name = "idx_students_student_id", columnList = "student_id"),
    @Index(name = "idx_students_admission_number", columnList = "admission_number"),
    @Index(name = "idx_students_student_status", columnList = "student_status"),
    @Index(name = "idx_students_user_id", columnList = "user_id")
})
public class Student extends BaseEntity {

    @Column(name = "student_id", nullable = false, unique = true, length = 20)
    private String studentId; // Permanent ID: STU-000016

    @Column(name = "admission_number", nullable = false, unique = true, length = 20)
    private String admissionNumber;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 10)
    private Gender gender;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "nationality", length = 100)
    private String nationality = "Nigeria";

    @Column(name = "profile_image", length = 500)
    private String profileImage;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "medical_summary", columnDefinition = "TEXT")
    private String medicalSummary;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "previous_school", length = 200)
    private String previousSchool;

    @Enumerated(EnumType.STRING)
    @Column(name = "student_status", nullable = false, length = 20)
    private StudentStatus studentStatus = StudentStatus.ACTIVE;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // Getters and Setters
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

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
