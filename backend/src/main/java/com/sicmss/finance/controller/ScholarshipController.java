package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.ScholarshipCreateDto;
import com.sicmss.finance.dto.ScholarshipResponseDto;
import com.sicmss.finance.service.ScholarshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for scholarship operations.
 */
@Tag(name = "Scholarships", description = "Scholarship management endpoints")
@RestController
@RequestMapping("/scholarships")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;

    public ScholarshipController(ScholarshipService scholarshipService) {
        this.scholarshipService = scholarshipService;
    }

    /**
     * Create scholarship.
     */
    @Operation(summary = "Create scholarship", description = "Create a new scholarship")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ScholarshipResponseDto>> createScholarship(@Valid @RequestBody ScholarshipCreateDto dto) {
        ScholarshipResponseDto scholarship = scholarshipService.createScholarship(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Scholarship created successfully", scholarship));
    }

    /**
     * Get scholarship by ID.
     */
    @Operation(summary = "Get scholarship by ID", description = "Get scholarship by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ScholarshipResponseDto>> getScholarshipById(@PathVariable UUID id) {
        ScholarshipResponseDto scholarship = scholarshipService.getScholarshipById(id);
        return ResponseEntity.ok(ApiResponse.success("Scholarship retrieved successfully", scholarship));
    }

    /**
     * Get scholarships by student.
     */
    @Operation(summary = "Get scholarships by student", description = "Get scholarships for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ScholarshipResponseDto>>> getScholarshipsByStudent(@PathVariable UUID studentId) {
        List<ScholarshipResponseDto> scholarships = scholarshipService.getScholarshipsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Scholarships retrieved successfully", scholarships));
    }

    /**
     * Get active scholarships.
     */
    @Operation(summary = "Get active scholarships", description = "Get all active scholarships")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<List<ScholarshipResponseDto>>> getActiveScholarships() {
        List<ScholarshipResponseDto> scholarships = scholarshipService.getActiveScholarships();
        return ResponseEntity.ok(ApiResponse.success("Active scholarships retrieved successfully", scholarships));
    }

    /**
     * Approve scholarship.
     */
    @Operation(summary = "Approve scholarship", description = "Approve a scholarship")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ScholarshipResponseDto>> approveScholarship(@PathVariable UUID id, @RequestParam UUID approvedById) {
        ScholarshipResponseDto scholarship = scholarshipService.approveScholarship(id, approvedById);
        return ResponseEntity.ok(ApiResponse.success("Scholarship approved successfully", scholarship));
    }

    /**
     * Activate scholarship.
     */
    @Operation(summary = "Activate scholarship", description = "Activate a scholarship")
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ScholarshipResponseDto>> activateScholarship(@PathVariable UUID id) {
        ScholarshipResponseDto scholarship = scholarshipService.activateScholarship(id);
        return ResponseEntity.ok(ApiResponse.success("Scholarship activated successfully", scholarship));
    }
}
