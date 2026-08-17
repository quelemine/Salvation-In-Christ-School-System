package com.sicmss.school.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.school.dto.AcademicYearCreateDto;
import com.sicmss.school.dto.AcademicYearResponseDto;
import com.sicmss.school.dto.AcademicYearUpdateDto;
import com.sicmss.school.service.AcademicYearService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for AcademicYear operations.
 */
@Tag(name = "Academic Years", description = "Academic year management endpoints")
@RestController
@RequestMapping("/academic-years")
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    public AcademicYearController(AcademicYearService academicYearService) {
        this.academicYearService = academicYearService;
    }

    @Operation(summary = "Create a new academic year", description = "Create a new academic year with the provided details")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponseDto>> createAcademicYear(@Valid @RequestBody AcademicYearCreateDto dto) {
        AcademicYearResponseDto createdAcademicYear = academicYearService.createAcademicYear(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Academic year created successfully", createdAcademicYear));
    }

    @Operation(summary = "Get academic year by ID", description = "Retrieve an academic year by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<AcademicYearResponseDto>> getAcademicYearById(
            @Parameter(description = "Academic year ID") @PathVariable UUID id) {
        AcademicYearResponseDto academicYear = academicYearService.getAcademicYearById(id);
        return ResponseEntity.ok(ApiResponse.success(academicYear));
    }

    @Operation(summary = "Get all academic years", description = "Retrieve all academic years")
    @GetMapping
    public ResponseEntity<ApiResponse<List<AcademicYearResponseDto>>> getAllAcademicYears() {
        List<AcademicYearResponseDto> academicYears = academicYearService.getAllAcademicYears();
        return ResponseEntity.ok(ApiResponse.success(academicYears));
    }

    @Operation(summary = "Get academic years with pagination", description = "Retrieve academic years with pagination")
    @GetMapping("/paginated")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<AcademicYearResponseDto>>> getAcademicYears(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<AcademicYearResponseDto> academicYears = academicYearService.getAcademicYears(pageable);
        return ResponseEntity.ok(ApiResponse.success(academicYears));
    }

    @Operation(summary = "Get active academic year", description = "Retrieve the currently active academic year")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<AcademicYearResponseDto>> getActiveAcademicYear() {
        AcademicYearResponseDto academicYear = academicYearService.getActiveAcademicYear();
        return ResponseEntity.ok(ApiResponse.success(academicYear));
    }

    @Operation(summary = "Update academic year", description = "Update an existing academic year's details")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponseDto>> updateAcademicYear(
            @Parameter(description = "Academic year ID") @PathVariable UUID id,
            @Valid @RequestBody AcademicYearUpdateDto dto) {
        AcademicYearResponseDto updatedAcademicYear = academicYearService.updateAcademicYear(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Academic year updated successfully", updatedAcademicYear));
    }

    @Operation(summary = "Delete academic year", description = "Delete an academic year by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAcademicYear(
            @Parameter(description = "Academic year ID") @PathVariable UUID id) {
        academicYearService.deleteAcademicYear(id);
        return ResponseEntity.ok(ApiResponse.success("Academic year deleted successfully", null));
    }

    @Operation(summary = "Set active academic year", description = "Set an academic year as the active one")
    @PatchMapping("/{id}/set-active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponseDto>> setActiveAcademicYear(
            @Parameter(description = "Academic year ID") @PathVariable UUID id) {
        AcademicYearResponseDto academicYear = academicYearService.setActiveAcademicYear(id);
        return ResponseEntity.ok(ApiResponse.success("Academic year set as active successfully", academicYear));
    }
}
