package com.sicmss.students.dto;

import com.sicmss.students.entity.ParentRelationship;
import jakarta.validation.constraints.*;
import java.util.UUID;

/**
 * DTO for student parent/guardian information.
 */
public class StudentParentDto {

    @NotNull(message = "Parent name is required")
    @NotBlank(message = "Parent name cannot be blank")
    @Size(max = 200, message = "Parent name must not exceed 200 characters")
    private String parentName;

    @NotNull(message = "Relationship is required")
    private ParentRelationship relationship;

    @NotNull(message = "Phone number is required")
    @NotBlank(message = "Phone number cannot be blank")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNumber;

    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(max = 1000, message = "Address must not exceed 1000 characters")
    private String address;

    private Boolean isEmergencyContact = false;

    private Boolean isPrimaryContact = false;

    @Size(max = 100, message = "Occupation must not exceed 100 characters")
    private String occupation;

    // Getters and Setters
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
