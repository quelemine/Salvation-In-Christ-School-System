package com.sicmss.students.dto;

import com.sicmss.users.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for student registration with user account creation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String middleName;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private String gender;

    private String nationality = "Nigeria";

    private String address;

    private String medicalSummary;

    private String previousSchool;

    @NotNull(message = "Admission date is required")
    private LocalDate admissionDate;

    @NotNull(message = "Department is required")
    private UUID departmentId;

    @NotNull(message = "Class is required")
    private UUID classId;

    @NotNull(message = "Academic year is required")
    private UUID academicYearId;

    private String profileImage;
}
