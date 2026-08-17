package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.FeeStructureCreateDto;
import com.sicmss.finance.dto.FeeStructureResponseDto;
import com.sicmss.finance.dto.FeeStructureUpdateDto;
import com.sicmss.finance.entity.FeeStructureStatus;
import com.sicmss.finance.service.FeeStructureService;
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
 * REST controller for FeeStructure operations.
 */
@Tag(name = "Fee Structures", description = "Fee structure management endpoints")
@RestController
@RequestMapping("/finance/fees")
public class FeeStructureController {

    private final FeeStructureService feeStructureService;

    public FeeStructureController(FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    @Operation(summary = "Create a new fee structure", description = "Create a new fee structure for a class in an academic year")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<FeeStructureResponseDto>> createFeeStructure(@Valid @RequestBody FeeStructureCreateDto dto) {
        FeeStructureResponseDto createdFeeStructure = feeStructureService.createFeeStructure(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fee structure created successfully", createdFeeStructure));
    }

    @Operation(summary = "Get fee structure by ID", description = "Retrieve a fee structure by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<FeeStructureResponseDto>> getFeeStructureById(
            @Parameter(description = "Fee structure ID") @PathVariable UUID id) {
        FeeStructureResponseDto feeStructure = feeStructureService.getFeeStructureById(id);
        return ResponseEntity.ok(ApiResponse.success(feeStructure));
    }

    @Operation(summary = "Get all fee structures", description = "Retrieve all fee structures")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<FeeStructureResponseDto>>> getAllFeeStructures() {
        List<FeeStructureResponseDto> feeStructures = feeStructureService.getAllFeeStructures();
        return ResponseEntity.ok(ApiResponse.success(feeStructures));
    }

    @Operation(summary = "Get fee structures with pagination", description = "Retrieve fee structures with pagination")
    @GetMapping("/paginated")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<FeeStructureResponseDto>>> getFeeStructures(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<FeeStructureResponseDto> feeStructures = feeStructureService.getFeeStructures(pageable);
        return ResponseEntity.ok(ApiResponse.success(feeStructures));
    }

    @Operation(summary = "Get fee structures by academic year", description = "Retrieve fee structures for a specific academic year")
    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<FeeStructureResponseDto>>> getFeeStructuresByAcademicYear(
            @Parameter(description = "Academic year ID") @PathVariable UUID academicYearId) {
        List<FeeStructureResponseDto> feeStructures = feeStructureService.getFeeStructuresByAcademicYear(academicYearId);
        return ResponseEntity.ok(ApiResponse.success(feeStructures));
    }

    @Operation(summary = "Get fee structures by class", description = "Retrieve fee structures for a specific class")
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<FeeStructureResponseDto>>> getFeeStructuresByClass(
            @Parameter(description = "Class ID") @PathVariable UUID classId) {
        List<FeeStructureResponseDto> feeStructures = feeStructureService.getFeeStructuresByClass(classId);
        return ResponseEntity.ok(ApiResponse.success(feeStructures));
    }

    @Operation(summary = "Get fee structures by status", description = "Retrieve fee structures by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<FeeStructureResponseDto>>> getFeeStructuresByStatus(
            @Parameter(description = "Fee structure status") @PathVariable FeeStructureStatus status) {
        List<FeeStructureResponseDto> feeStructures = feeStructureService.getFeeStructuresByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(feeStructures));
    }

    @Operation(summary = "Update fee structure", description = "Update an existing fee structure")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<FeeStructureResponseDto>> updateFeeStructure(
            @Parameter(description = "Fee structure ID") @PathVariable UUID id,
            @Valid @RequestBody FeeStructureUpdateDto dto) {
        FeeStructureResponseDto updatedFeeStructure = feeStructureService.updateFeeStructure(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Fee structure updated successfully", updatedFeeStructure));
    }

    @Operation(summary = "Delete fee structure", description = "Delete a fee structure by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFeeStructure(
            @Parameter(description = "Fee structure ID") @PathVariable UUID id) {
        feeStructureService.deleteFeeStructure(id);
        return ResponseEntity.ok(ApiResponse.success("Fee structure deleted successfully", null));
    }
}
