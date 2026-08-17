package com.sicmss.grades.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.grades.dto.AssessmentCreateDto;
import com.sicmss.grades.dto.AssessmentResponseDto;
import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for assessment operations.
 */
@Tag(name = "Assessments", description = "Assessment management endpoints")
@RestController
@RequestMapping("/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    /**
     * Create assessment.
     */
    @Operation(summary = "Create assessment", description = "Create a new assessment")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<AssessmentResponseDto>> createAssessment(@Valid @RequestBody AssessmentCreateDto dto) {
        AssessmentResponseDto assessment = assessmentService.createAssessment(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assessment created successfully", assessment));
    }

    /**
     * Get assessment by ID.
     */
    @Operation(summary = "Get assessment by ID", description = "Get assessment by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AssessmentResponseDto>> getAssessmentById(@PathVariable UUID id) {
        AssessmentResponseDto assessment = assessmentService.getAssessmentById(id);
        return ResponseEntity.ok(ApiResponse.success("Assessment retrieved successfully", assessment));
    }

    /**
     * Get all assessments with pagination.
     */
    @Operation(summary = "Get all assessments", description = "Get all assessments with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Page<AssessmentResponseDto>>> getAllAssessments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "assessmentDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Page<AssessmentResponseDto> assessmentPage = assessmentService.getAllAssessments(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Assessments retrieved successfully", assessmentPage));
    }

    /**
     * Get assessments by subject.
     */
    @Operation(summary = "Get assessments by subject", description = "Get assessments for a subject")
    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AssessmentResponseDto>>> getAssessmentsBySubject(@PathVariable UUID subjectId) {
        List<AssessmentResponseDto> assessments = assessmentService.getAssessmentsBySubject(subjectId);
        return ResponseEntity.ok(ApiResponse.success("Assessments retrieved successfully", assessments));
    }

    /**
     * Get assessments by class.
     */
    @Operation(summary = "Get assessments by class", description = "Get assessments for a class")
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AssessmentResponseDto>>> getAssessmentsByClass(@PathVariable UUID classId) {
        List<AssessmentResponseDto> assessments = assessmentService.getAssessmentsByClass(classId);
        return ResponseEntity.ok(ApiResponse.success("Assessments retrieved successfully", assessments));
    }

    /**
     * Get assessments by class and academic year.
     */
    @Operation(summary = "Get assessments by class and academic year", description = "Get assessments for a class in an academic year")
    @GetMapping("/class/{classId}/academic-year/{academicYearId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AssessmentResponseDto>>> getAssessmentsByClassAndAcademicYear(
            @PathVariable UUID classId,
            @PathVariable UUID academicYearId) {
        List<AssessmentResponseDto> assessments = assessmentService.getAssessmentsByClassAndAcademicYear(classId, academicYearId);
        return ResponseEntity.ok(ApiResponse.success("Assessments retrieved successfully", assessments));
    }

    /**
     * Get assessments by status.
     */
    @Operation(summary = "Get assessments by status", description = "Get assessments by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AssessmentResponseDto>>> getAssessmentsByStatus(@PathVariable AssessmentStatus status) {
        List<AssessmentResponseDto> assessments = assessmentService.getAssessmentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Assessments retrieved successfully", assessments));
    }

    /**
     * Update assessment status.
     */
    @Operation(summary = "Update assessment status", description = "Update assessment status")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AssessmentResponseDto>> updateAssessmentStatus(
            @PathVariable UUID id,
            @RequestBody AssessmentStatus status) {
        AssessmentResponseDto assessment = assessmentService.updateAssessmentStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Assessment status updated successfully", assessment));
    }

    /**
     * Delete assessment.
     */
    @Operation(summary = "Delete assessment", description = "Delete an assessment")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAssessment(@PathVariable UUID id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.ok(ApiResponse.success("Assessment deleted successfully", null));
    }
}
