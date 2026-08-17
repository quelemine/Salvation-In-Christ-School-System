package com.sicmss.students.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * DTO for parent registration with user account creation and student assignment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParentRegistrationDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    private String address;

    private String occupation;

    @NotNull(message = "Student IDs are required")
    private List<UUID> studentIds;

    @NotNull(message = "Relationship is required")
    private String relationship;
}
