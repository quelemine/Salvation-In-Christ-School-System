package com.sicmss.users.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.users.dto.ProfileImageUploadDto;
import com.sicmss.users.dto.UserCreateDto;
import com.sicmss.users.dto.UserResponseDto;
import com.sicmss.users.dto.UserUpdateDto;
import com.sicmss.users.entity.UserRole;
import com.sicmss.users.entity.UserStatus;
import com.sicmss.users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for User operations.
 * Provides endpoints for user CRUD operations.
 */
@Tag(name = "Users", description = "User management endpoints")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Create a new user.
     */
    @Operation(summary = "Create a new user", description = "Create a new user with the provided details")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(@Valid @RequestBody UserCreateDto userCreateDto) {
        UserResponseDto createdUser = userService.createUser(userCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", createdUser));
    }

    /**
     * Get user by ID.
     */
    @Operation(summary = "Get user by ID", description = "Retrieve a user by their ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Get user by email.
     */
    @Operation(summary = "Get user by email", description = "Retrieve a user by their email")
    @GetMapping("/email/{email}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserByEmail(
            @Parameter(description = "User email") @PathVariable String email) {
        UserResponseDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * Get all users with pagination.
     */
    @Operation(summary = "Get all users", description = "Retrieve all users with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>> getAllUsers(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponseDto> users = userService.getAllUsers(pageable);
        
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Get users by role.
     */
    @Operation(summary = "Get users by role", description = "Retrieve all users with a specific role")
    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getUsersByRole(
            @Parameter(description = "User role") @PathVariable UserRole role) {
        List<UserResponseDto> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Update user.
     */
    @Operation(summary = "Update user", description = "Update an existing user's details")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Valid @RequestBody UserUpdateDto userUpdateDto) {
        UserResponseDto updatedUser = userService.updateUser(id, userUpdateDto);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", updatedUser));
    }

    /**
     * Delete user (soft delete).
     */
    @Operation(summary = "Delete user", description = "Soft delete a user by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    /**
     * Change user password.
     */
    @Operation(summary = "Change password", description = "Change a user's password")
    @PostMapping("/{id}/change-password")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @RequestParam String currentPassword,
            @RequestParam String newPassword) {
        userService.changePassword(id, currentPassword, newPassword);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }

    /**
     * Update user status.
     */
    @Operation(summary = "Update user status", description = "Update a user's status")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Parameter(description = "New status") @RequestParam UserStatus status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("User status updated successfully", null));
    }

    /**
     * Upload profile image.
     */
    @Operation(summary = "Upload profile image", description = "Upload a profile image for the authenticated user")
    @PostMapping("/{id}/profile-image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponseDto>> uploadProfileImage(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @RequestParam("profileImage") MultipartFile file) {
        // Validate file size (max 500KB)
        if (file.getSize() > 500 * 1024) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File size exceeds maximum limit of 500KB"));
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/jpeg") && 
            !contentType.startsWith("image/jpg") && 
            !contentType.startsWith("image/png") && 
            !contentType.startsWith("image/webp"))) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid file type. Only JPG, JPEG, PNG, and WEBP are allowed"));
        }

        UserResponseDto updatedUser = userService.updateProfileImage(id, file);
        return ResponseEntity.ok(ApiResponse.success("Profile image uploaded successfully", updatedUser));
    }
}
