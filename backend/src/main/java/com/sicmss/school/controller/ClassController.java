package com.sicmss.school.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.school.dto.ClassCreateDto;
import com.sicmss.school.dto.ClassResponseDto;
import com.sicmss.school.dto.ClassUpdateDto;
import com.sicmss.school.entity.ClassStatus;
import com.sicmss.school.service.ClassService;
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
 * REST controller for SchoolClass operations.
 */
@Tag(name = "Classes", description = "Class management endpoints")
@RestController
@RequestMapping("/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @Operation(summary = "Create a new class", description = "Create a new class with the provided details")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponseDto>> createClass(@Valid @RequestBody ClassCreateDto dto) {
        ClassResponseDto createdClass = classService.createClass(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Class created successfully", createdClass));
    }

    @Operation(summary = "Get class by ID", description = "Retrieve a class by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<ClassResponseDto>> getClassById(
            @Parameter(description = "Class ID") @PathVariable UUID id) {
        ClassResponseDto schoolClass = classService.getClassById(id);
        return ResponseEntity.ok(ApiResponse.success(schoolClass));
    }

    @Operation(summary = "Get all classes", description = "Retrieve all classes")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClassResponseDto>>> getAllClasses() {
        List<ClassResponseDto> classes = classService.getAllClasses();
        return ResponseEntity.ok(ApiResponse.success(classes));
    }

    @Operation(summary = "Get classes with pagination", description = "Retrieve classes with pagination")
    @GetMapping("/paginated")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<ClassResponseDto>>> getClasses(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<ClassResponseDto> classes = classService.getClasses(pageable);
        return ResponseEntity.ok(ApiResponse.success(classes));
    }

    @Operation(summary = "Get classes by department", description = "Retrieve classes by department ID")
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<ApiResponse<List<ClassResponseDto>>> getClassesByDepartment(
            @Parameter(description = "Department ID") @PathVariable UUID departmentId) {
        List<ClassResponseDto> classes = classService.getClassesByDepartment(departmentId);
        return ResponseEntity.ok(ApiResponse.success(classes));
    }

    @Operation(summary = "Get classes by status", description = "Retrieve classes by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<ClassResponseDto>>> getClassesByStatus(
            @Parameter(description = "Class status") @PathVariable ClassStatus status) {
        List<ClassResponseDto> classes = classService.getClassesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(classes));
    }

    @Operation(summary = "Update class", description = "Update an existing class's details")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponseDto>> updateClass(
            @Parameter(description = "Class ID") @PathVariable UUID id,
            @Valid @RequestBody ClassUpdateDto dto) {
        ClassResponseDto updatedClass = classService.updateClass(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Class updated successfully", updatedClass));
    }

    @Operation(summary = "Delete class", description = "Delete a class by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClass(
            @Parameter(description = "Class ID") @PathVariable UUID id) {
        classService.deleteClass(id);
        return ResponseEntity.ok(ApiResponse.success("Class deleted successfully", null));
    }

    @Operation(summary = "Activate class", description = "Activate a class by ID")
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponseDto>> activateClass(
            @Parameter(description = "Class ID") @PathVariable UUID id) {
        ClassResponseDto schoolClass = classService.activateClass(id);
        return ResponseEntity.ok(ApiResponse.success("Class activated successfully", schoolClass));
    }

    @Operation(summary = "Deactivate class", description = "Deactivate a class by ID")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponseDto>> deactivateClass(
            @Parameter(description = "Class ID") @PathVariable UUID id) {
        ClassResponseDto schoolClass = classService.deactivateClass(id);
        return ResponseEntity.ok(ApiResponse.success("Class deactivated successfully", schoolClass));
    }
}
