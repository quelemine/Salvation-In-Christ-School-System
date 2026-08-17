package com.sicmss.students.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;

/**
 * StudentParent entity representing parent/guardian relationships.
 * Supports multiple parents per student.
 */
@Entity
@Table(name = "student_parents", indexes = {
    @Index(name = "idx_student_parents_student_id", columnList = "student_id"),
    @Index(name = "idx_student_parents_parent_id", columnList = "parent_id"),
    @Index(name = "idx_student_parents_emergency", columnList = "is_emergency_contact")
})
public class StudentParent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private User parent;

    @Column(name = "parent_name", nullable = false, length = 200)
    private String parentName;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship", nullable = false, length = 20)
    private ParentRelationship relationship;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "is_emergency_contact")
    private Boolean isEmergencyContact = false;

    @Column(name = "is_primary_contact")
    private Boolean isPrimaryContact = false;

    @Column(name = "occupation", length = 100)
    private String occupation;

    // Getters and Setters
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public User getParent() { return parent; }
    public void setParent(User parent) { this.parent = parent; }

    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }

    public ParentRelationship getRelationship() { return relationship; }
    public void setRelationship(ParentRelationship relationship) { this.relationship = relationship; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Boolean getIsEmergencyContact() { return isEmergencyContact; }
    public void setIsEmergencyContact(Boolean isEmergencyContact) { this.isEmergencyContact = isEmergencyContact; }

    public Boolean getIsPrimaryContact() { return isPrimaryContact; }
    public void setIsPrimaryContact(Boolean isPrimaryContact) { this.isPrimaryContact = isPrimaryContact; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
}
