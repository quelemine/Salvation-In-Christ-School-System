package com.sicmss.school.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.school.dto.StudentProgressionCreateDto;
import com.sicmss.school.dto.StudentProgressionResponseDto;
import com.sicmss.school.dto.StudentProgressionUpdateDto;
import com.sicmss.school.service.StudentProgressionService;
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
 * REST controller for StudentProgression operations.
 */
@Tag(name = "Student Progressions", description = "Student progression management endpoints")
@RestController
@RequestMapping("/student-progressions")
public class StudentProgressionController {

    private final StudentProgressionService studentProgressionService;

    public StudentProgressionController(StudentProgressionService studentProgressionService) {
        this.studentProgressionService = studentProgressionService;
    }

    @Operation(summary = "Create a student progression", description = "Create a new student progression record")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentProgressionResponseDto>> createStudentProgression(@Valid @RequestBody StudentProgressionCreateDto dto) {
        StudentProgressionResponseDto createdProgression = studentProgressionService.createStudentProgression(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student progression created successfully", createdProgression));
    }

    @Operation(summary = "Get student progression by ID", description = "Retrieve a student progression by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<StudentProgressionResponseDto>> getStudentProgressionById(
            @Parameter(description = "Student progression ID") @PathVariable UUID id) {
        StudentProgressionResponseDto progression = studentProgressionService.getStudentProgressionById(id);
        return ResponseEntity.ok(ApiResponse.success(progression));
    }

    @Operation(summary = "Get progressions by student", description = "Retrieve all progressions for a specific student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT')")
    public ResponseEntity<ApiResponse<List<StudentProgressionResponseDto>>> getProgressionsByStudent(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        List<StudentProgressionResponseDto> progressions = studentProgressionService.getProgressionsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success(progressions));
    }

    @Operation(summary = "Get current progression for student", description = "Retrieve the current progression for a specific student")
    @GetMapping("/student/{studentId}/current")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<StudentProgressionResponseDto>> getCurrentProgression(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        StudentProgressionResponseDto progression = studentProgressionService.getCurrentProgression(studentId);
        return ResponseEntity.ok(ApiResponse.success(progression));
    }

    @Operation(summary = "Get progressions by class", description = "Retrieve all progressions for a specific class")
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<StudentProgressionResponseDto>>> getProgressionsByClass(
            @Parameter(description = "Class ID") @PathVariable UUID classId) {
        List<StudentProgressionResponseDto> progressions = studentProgressionService.getProgressionsByClass(classId);
        return ResponseEntity.ok(ApiResponse.success(progressions));
    }

    @Operation(summary = "Get progressions by academic year", description = "Retrieve all progressions for a specific academic year")
    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentProgressionResponseDto>>> getProgressionsByAcademicYear(
            @Parameter(description = "Academic year ID") @PathVariable UUID academicYearId) {
        List<StudentProgressionResponseDto> progressions = studentProgressionService.getProgressionsByAcademicYear(academicYearId);
        return ResponseEntity.ok(ApiResponse.success(progressions));
    }

    @Operation(summary = "Get all progressions", description = "Retrieve all progressions with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<StudentProgressionResponseDto>>> getProgressions(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<StudentProgressionResponseDto> progressions = studentProgressionService.getProgressions(pageable);
        return ResponseEntity.ok(ApiResponse.success(progressions));
    }

    @Operation(summary = "Update student progression", description = "Update an existing student progression")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentProgressionResponseDto>> updateStudentProgression(
            @Parameter(description = "Student progression ID") @PathVariable UUID id,
            @Valid @RequestBody StudentProgressionUpdateDto dto) {
        StudentProgressionResponseDto updatedProgression = studentProgressionService.updateStudentProgression(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Student progression updated successfully", updatedProgression));
    }

    @Operation(summary = "Promote student", description = "Promote a student to a new class and academic year")
    @PostMapping("/student/{studentId}/promote")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentProgressionResponseDto>> promoteStudent(
            @Parameter(description = "Student ID") @PathVariable UUID studentId,
            @Parameter(description = "New class ID") @RequestParam UUID newClassId,
            @Parameter(description = "New academic year ID") @RequestParam UUID newAcademicYearId) {
        StudentProgressionResponseDto progression = studentProgressionService.promoteStudent(studentId, newClassId, newAcademicYearId);
        return ResponseEntity.ok(ApiResponse.success("Student promoted successfully", progression));
    }

    @Operation(summary = "Delete student progression", description = "Delete a student progression by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudentProgression(
            @Parameter(description = "Student progression ID") @PathVariable UUID id) {
        studentProgressionService.deleteStudentProgression(id);
        return ResponseEntity.ok(ApiResponse.success("Student progression deleted successfully", null));
    }
}
