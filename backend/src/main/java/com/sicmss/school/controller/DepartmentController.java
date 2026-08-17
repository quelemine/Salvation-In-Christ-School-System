package com.sicmss.school.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.school.dto.DepartmentCreateDto;
import com.sicmss.school.dto.DepartmentResponseDto;
import com.sicmss.school.dto.DepartmentUpdateDto;
import com.sicmss.school.entity.DepartmentStatus;
import com.sicmss.school.service.DepartmentService;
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
 * REST controller for Department operations.
 */
@Tag(name = "Departments", description = "Department management endpoints")
@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @Operation(summary = "Create a new department", description = "Create a new department with the provided details")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> createDepartment(@Valid @RequestBody DepartmentCreateDto dto) {
        DepartmentResponseDto createdDepartment = departmentService.createDepartment(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Department created successfully", createdDepartment));
    }

    @Operation(summary = "Get department by ID", description = "Retrieve a department by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> getDepartmentById(
            @Parameter(description = "Department ID") @PathVariable UUID id) {
        DepartmentResponseDto department = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(ApiResponse.success(department));
    }

    @Operation(summary = "Get all departments", description = "Retrieve all departments")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponseDto>>> getAllDepartments() {
        List<DepartmentResponseDto> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @Operation(summary = "Get departments with pagination", description = "Retrieve departments with pagination")
    @GetMapping("/paginated")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>> getDepartments(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<DepartmentResponseDto> departments = departmentService.getDepartments(pageable);
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @Operation(summary = "Get departments by status", description = "Retrieve departments by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'VICE_PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<DepartmentResponseDto>>> getDepartmentsByStatus(
            @Parameter(description = "Department status") @PathVariable DepartmentStatus status) {
        List<DepartmentResponseDto> departments = departmentService.getDepartmentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @Operation(summary = "Update department", description = "Update an existing department's details")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> updateDepartment(
            @Parameter(description = "Department ID") @PathVariable UUID id,
            @Valid @RequestBody DepartmentUpdateDto dto) {
        DepartmentResponseDto updatedDepartment = departmentService.updateDepartment(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Department updated successfully", updatedDepartment));
    }

    @Operation(summary = "Delete department", description = "Delete a department by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(
            @Parameter(description = "Department ID") @PathVariable UUID id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.ok(ApiResponse.success("Department deleted successfully", null));
    }

    @Operation(summary = "Activate department", description = "Activate a department by ID")
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> activateDepartment(
            @Parameter(description = "Department ID") @PathVariable UUID id) {
        DepartmentResponseDto department = departmentService.activateDepartment(id);
        return ResponseEntity.ok(ApiResponse.success("Department activated successfully", department));
    }

    @Operation(summary = "Deactivate department", description = "Deactivate a department by ID")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> deactivateDepartment(
            @Parameter(description = "Department ID") @PathVariable UUID id) {
        DepartmentResponseDto department = departmentService.deactivateDepartment(id);
        return ResponseEntity.ok(ApiResponse.success("Department deactivated successfully", department));
    }
}
