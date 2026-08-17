package com.sicmss.grades.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.grades.dto.GradeCreateDto;
import com.sicmss.grades.dto.GradeResponseDto;
import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.service.GradeService;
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
 * REST controller for grade operations.
 */
@Tag(name = "Grades", description = "Grade management endpoints")
@RestController
@RequestMapping("/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    /**
     * Create grade.
     */
    @Operation(summary = "Create grade", description = "Create a new grade")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<GradeResponseDto>> createGrade(@Valid @RequestBody GradeCreateDto dto) {
        GradeResponseDto grade = gradeService.createGrade(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Grade created successfully", grade));
    }

    /**
     * Get grade by ID.
     */
    @Operation(summary = "Get grade by ID", description = "Get grade by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GradeResponseDto>> getGradeById(@PathVariable UUID id) {
        GradeResponseDto grade = gradeService.getGradeById(id);
        return ResponseEntity.ok(ApiResponse.success("Grade retrieved successfully", grade));
    }

    /**
     * Get all grades with pagination.
     */
    @Operation(summary = "Get all grades", description = "Get all grades with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Page<GradeResponseDto>>> getAllGrades(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Page<GradeResponseDto> gradePage = gradeService.getAllGrades(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Grades retrieved successfully", gradePage));
    }

    /**
     * Get grades by assessment.
     */
    @Operation(summary = "Get grades by assessment", description = "Get grades for an assessment")
    @GetMapping("/assessment/{assessmentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<GradeResponseDto>>> getGradesByAssessment(@PathVariable UUID assessmentId) {
        List<GradeResponseDto> grades = gradeService.getGradesByAssessment(assessmentId);
        return ResponseEntity.ok(ApiResponse.success("Grades retrieved successfully", grades));
    }

    /**
     * Get grades by student.
     */
    @Operation(summary = "Get grades by student", description = "Get grades for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<GradeResponseDto>>> getGradesByStudent(@PathVariable UUID studentId) {
        List<GradeResponseDto> grades = gradeService.getGradesByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Grades retrieved successfully", grades));
    }

    /**
     * Get grades by student and subject.
     */
    @Operation(summary = "Get grades by student and subject", description = "Get grades for a student in a subject")
    @GetMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<GradeResponseDto>>> getGradesByStudentAndSubject(
            @PathVariable UUID studentId,
            @PathVariable UUID subjectId) {
        List<GradeResponseDto> grades = gradeService.getGradesByStudentAndSubject(studentId, subjectId);
        return ResponseEntity.ok(ApiResponse.success("Grades retrieved successfully", grades));
    }

    /**
     * Get grades by class and subject.
     */
    @Operation(summary = "Get grades by class and subject", description = "Get grades for a class in a subject")
    @GetMapping("/class/{classId}/subject/{subjectId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<GradeResponseDto>>> getGradesByClassAndSubject(
            @PathVariable UUID classId,
            @PathVariable UUID subjectId) {
        List<GradeResponseDto> grades = gradeService.getGradesByClassAndSubject(classId, subjectId);
        return ResponseEntity.ok(ApiResponse.success("Grades retrieved successfully", grades));
    }

    /**
     * Update grade status.
     */
    @Operation(summary = "Update grade status", description = "Update grade status")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradeResponseDto>> updateGradeStatus(
            @PathVariable UUID id,
            @RequestBody AssessmentStatus status) {
        GradeResponseDto grade = gradeService.updateGradeStatus(id, status, null, null);
        return ResponseEntity.ok(ApiResponse.success("Grade status updated successfully", grade));
    }

    /**
     * Delete grade.
     */
    @Operation(summary = "Delete grade", description = "Delete a grade")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteGrade(@PathVariable UUID id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.ok(ApiResponse.success("Grade deleted successfully", null));
    }

    /**
     * Get student statistics.
     */
    @Operation(summary = "Get student statistics", description = "Get academic statistics for a student")
    @GetMapping("/student/{studentId}/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Object>> getStudentStatistics(@PathVariable UUID studentId) {
        Object stats = gradeService.getStudentStatistics(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student statistics retrieved successfully", stats));
    }

    /**
     * Get class statistics.
     */
    @Operation(summary = "Get class statistics", description = "Get academic statistics for a class")
    @GetMapping("/class/{classId}/statistics")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Object>> getClassStatistics(@PathVariable UUID classId) {
        Object stats = gradeService.getClassStatistics(classId);
        return ResponseEntity.ok(ApiResponse.success("Class statistics retrieved successfully", stats));
    }
}
