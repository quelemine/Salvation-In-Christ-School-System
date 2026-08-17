package com.sicmss.students.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.students.dto.*;
import com.sicmss.students.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
 * REST controller for Student management operations.
 */
@Tag(name = "Students", description = "Student management endpoints")
@RestController
@RequestMapping("/students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @Operation(summary = "Create a new student", description = "Create a new student with automatic ID generation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponseDto>> createStudent(@Valid @RequestBody StudentCreateDto dto) {
        StudentResponseDto createdStudent = studentService.createStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student created successfully", createdStudent));
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new student with user account", description = "Register a new student with automatic user account creation and default password generation")
    public ResponseEntity<ApiResponse<StudentResponseDto>> registerStudent(@Valid @RequestBody StudentRegistrationDto dto) {
        StudentResponseDto registeredStudent = studentService.registerStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered successfully. Temporary password: " + registeredStudent.getTemporaryPassword(), registeredStudent));
    }

    @GetMapping
    @Operation(summary = "Get all students", description = "Get all students with pagination")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Page<StudentResponseDto>>> getAllStudents(Pageable pageable) {
        Page<StudentResponseDto> students = studentService.getAllStudents(pageable);
        return ResponseEntity.ok(ApiResponse.success(students));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID", description = "Get student details by UUID")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getStudentById(@PathVariable UUID id) {
        StudentResponseDto student = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success(student));
    }

    @GetMapping("/student-id/{studentId}")
    @Operation(summary = "Get student by student ID", description = "Get student details by permanent student ID (STU-XXXXXX)")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getStudentByStudentId(@PathVariable String studentId) {
        StudentResponseDto student = studentService.getStudentByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success(student));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update student", description = "Update student profile information")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponseDto>> updateStudent(@PathVariable UUID id, @Valid @RequestBody StudentUpdateDto dto) {
        StudentResponseDto updatedStudent = studentService.updateStudent(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", updatedStudent));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete student", description = "Soft delete a student")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable UUID id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully", null));
    }

    @PostMapping("/{id}/parents")
    @Operation(summary = "Add parent to student", description = "Add a parent/guardian to a student")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentParentResponseDto>> addParent(@PathVariable UUID id, @Valid @RequestBody StudentParentDto dto) {
        StudentParentResponseDto parent = studentService.addParent(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Parent added successfully", parent));
    }

    @GetMapping("/{id}/parents")
    @Operation(summary = "Get student parents", description = "Get all parents/guardians for a student")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'PARENT')")
    public ResponseEntity<ApiResponse<List<StudentParentResponseDto>>> getStudentParents(@PathVariable UUID id) {
        List<StudentParentResponseDto> parents = studentService.getStudentParents(id);
        return ResponseEntity.ok(ApiResponse.success(parents));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Change student status", description = "Change student status with reason tracking")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponseDto>> changeStudentStatus(@PathVariable UUID id, @Valid @RequestBody StudentStatusChangeDto dto) {
        StudentResponseDto student = studentService.changeStudentStatus(id, dto, null);
        return ResponseEntity.ok(ApiResponse.success("Student status changed successfully", student));
    }

    @GetMapping("/{id}/status-history")
    @Operation(summary = "Get student status history", description = "Get status change history for a student")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentStatusHistoryResponseDto>>> getStudentStatusHistory(@PathVariable UUID id) {
        List<StudentStatusHistoryResponseDto> history = studentService.getStudentStatusHistory(id);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/parent/{parentId}")
    @Operation(summary = "Get children by parent", description = "Get all students linked to a parent")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PARENT')")
    public ResponseEntity<ApiResponse<List<StudentResponseDto>>> getChildrenByParent(@PathVariable UUID parentId) {
        List<StudentResponseDto> children = studentService.getChildrenByParent(parentId);
        return ResponseEntity.ok(ApiResponse.success(children));
    }

    @GetMapping("/{id}/report-card")
    @Operation(summary = "Get student report card", description = "Get complete student report card with grades and performance data")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<StudentReportCardDto>> getStudentReportCard(@PathVariable UUID id) {
        StudentReportCardDto reportCard = studentService.getStudentReportCard(id);
        return ResponseEntity.ok(ApiResponse.success(reportCard));
    }

    @GetMapping("/cache/sync")
    @Operation(summary = "Get student data for offline caching", description = "Get student data with sync metadata for offline caching. Data is filtered based on user permissions.")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<StudentResponseDto>>> getStudentsForCache(
            @Parameter(description = "Sync version for incremental updates") @RequestParam(required = false) Long sinceVersion,
            Pageable pageable) {
        Page<StudentResponseDto> students = studentService.getStudentsForCache(sinceVersion, pageable);
        return ResponseEntity.ok(ApiResponse.success(students));
    }
}
