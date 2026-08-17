package com.sicmss.grades.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.grades.dto.SubjectCreateDto;
import com.sicmss.grades.dto.SubjectResponseDto;
import com.sicmss.grades.service.SubjectService;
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
 * REST controller for subject operations.
 */
@Tag(name = "Subjects", description = "Subject management endpoints")
@RestController
@RequestMapping("/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    /**
     * Create subject.
     */
    @Operation(summary = "Create subject", description = "Create a new subject")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SubjectResponseDto>> createSubject(@Valid @RequestBody SubjectCreateDto dto) {
        SubjectResponseDto subject = subjectService.createSubject(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subject created successfully", subject));
    }

    /**
     * Get subject by ID.
     */
    @Operation(summary = "Get subject by ID", description = "Get subject by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SubjectResponseDto>> getSubjectById(@PathVariable UUID id) {
        SubjectResponseDto subject = subjectService.getSubjectById(id);
        return ResponseEntity.ok(ApiResponse.success("Subject retrieved successfully", subject));
    }

    /**
     * Get all subjects.
     */
    @Operation(summary = "Get all subjects", description = "Get all subjects")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SubjectResponseDto>>> getAllSubjects() {
        List<SubjectResponseDto> subjects = subjectService.getAllSubjects();
        return ResponseEntity.ok(ApiResponse.success("Subjects retrieved successfully", subjects));
    }

    /**
     * Get active subjects.
     */
    @Operation(summary = "Get active subjects", description = "Get active subjects")
    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SubjectResponseDto>>> getActiveSubjects() {
        List<SubjectResponseDto> subjects = subjectService.getActiveSubjects();
        return ResponseEntity.ok(ApiResponse.success("Active subjects retrieved successfully", subjects));
    }

    /**
     * Get subjects by department.
     */
    @Operation(summary = "Get subjects by department", description = "Get subjects by department")
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SubjectResponseDto>>> getSubjectsByDepartment(@PathVariable UUID departmentId) {
        List<SubjectResponseDto> subjects = subjectService.getSubjectsByDepartment(departmentId);
        return ResponseEntity.ok(ApiResponse.success("Subjects retrieved successfully", subjects));
    }

    /**
     * Delete subject.
     */
    @Operation(summary = "Delete subject", description = "Delete a subject")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable UUID id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(ApiResponse.success("Subject deleted successfully", null));
    }
}
