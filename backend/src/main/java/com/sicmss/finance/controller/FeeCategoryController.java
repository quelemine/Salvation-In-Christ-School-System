package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.FeeCategoryCreateDto;
import com.sicmss.finance.dto.FeeCategoryResponseDto;
import com.sicmss.finance.dto.FeeCategoryUpdateDto;
import com.sicmss.finance.service.FeeCategoryService;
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
 * REST controller for fee category operations
 */
@Tag(name = "Fee Categories", description = "Fee category management endpoints")
@RestController
@RequestMapping("/fee-categories")
public class FeeCategoryController {

    private final FeeCategoryService feeCategoryService;

    public FeeCategoryController(FeeCategoryService feeCategoryService) {
        this.feeCategoryService = feeCategoryService;
    }

    @Operation(summary = "Create fee category", description = "Create a new fee category")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<FeeCategoryResponseDto>> createFeeCategory(@Valid @RequestBody FeeCategoryCreateDto dto) {
        FeeCategoryResponseDto response = feeCategoryService.createFeeCategory(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fee category created successfully", response));
    }

    @Operation(summary = "Get fee category by ID", description = "Get fee category by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeeCategoryResponseDto>> getFeeCategoryById(@PathVariable UUID id) {
        FeeCategoryResponseDto response = feeCategoryService.getFeeCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success("Fee category retrieved successfully", response));
    }

    @Operation(summary = "Get fee category by code", description = "Get fee category by code")
    @GetMapping("/code/{code}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeeCategoryResponseDto>> getFeeCategoryByCode(@PathVariable String code) {
        FeeCategoryResponseDto response = feeCategoryService.getFeeCategoryByCode(code);
        return ResponseEntity.ok(ApiResponse.success("Fee category retrieved successfully", response));
    }

    @Operation(summary = "Get all fee categories", description = "Get all fee categories")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<FeeCategoryResponseDto>>> getAllFeeCategories() {
        List<FeeCategoryResponseDto> response = feeCategoryService.getAllFeeCategories();
        return ResponseEntity.ok(ApiResponse.success("Fee categories retrieved successfully", response));
    }

    @Operation(summary = "Get fee categories with pagination", description = "Get fee categories with pagination")
    @GetMapping("/paginated")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<FeeCategoryResponseDto>>> getFeeCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Direction.fromString(sortDirection), sortBy));
        
        Page<FeeCategoryResponseDto> response = feeCategoryService.getFeeCategories(pageable);
        return ResponseEntity.ok(ApiResponse.success("Fee categories retrieved successfully", response));
    }

    @Operation(summary = "Get fee categories by status", description = "Get fee categories by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<FeeCategoryResponseDto>>> getFeeCategoriesByStatus(@PathVariable String status) {
        com.sicmss.finance.entity.FeeCategoryStatus feeCategoryStatus = 
                com.sicmss.finance.entity.FeeCategoryStatus.valueOf(status.toUpperCase());
        List<FeeCategoryResponseDto> response = feeCategoryService.getFeeCategoriesByStatus(feeCategoryStatus);
        return ResponseEntity.ok(ApiResponse.success("Fee categories retrieved successfully", response));
    }

    @Operation(summary = "Search fee categories", description = "Search fee categories by name and status")
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<FeeCategoryResponseDto>>> searchFeeCategories(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        com.sicmss.finance.entity.FeeCategoryStatus feeCategoryStatus = null;
        if (status != null && !status.isEmpty()) {
            feeCategoryStatus = com.sicmss.finance.entity.FeeCategoryStatus.valueOf(status.toUpperCase());
        }
        
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.by("name"));
        
        Page<FeeCategoryResponseDto> response = feeCategoryService.searchFeeCategories(name, feeCategoryStatus, pageable);
        return ResponseEntity.ok(ApiResponse.success("Fee categories retrieved successfully", response));
    }

    @Operation(summary = "Update fee category", description = "Update an existing fee category")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<FeeCategoryResponseDto>> updateFeeCategory(
            @PathVariable UUID id, @Valid @RequestBody FeeCategoryUpdateDto dto) {
        FeeCategoryResponseDto response = feeCategoryService.updateFeeCategory(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Fee category updated successfully", response));
    }

    @Operation(summary = "Activate fee category", description = "Activate a fee category")
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<Void>> activateFeeCategory(@PathVariable UUID id) {
        feeCategoryService.activateFeeCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Fee category activated successfully", null));
    }

    @Operation(summary = "Deactivate fee category", description = "Deactivate a fee category")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<Void>> deactivateFeeCategory(@PathVariable UUID id) {
        feeCategoryService.deactivateFeeCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Fee category deactivated successfully", null));
    }

    @Operation(summary = "Delete fee category", description = "Delete a fee category (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFeeCategory(@PathVariable UUID id) {
        feeCategoryService.deleteFeeCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Fee category deleted successfully", null));
    }
}
