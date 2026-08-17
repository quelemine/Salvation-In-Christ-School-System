package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.DiscountCreateDto;
import com.sicmss.finance.dto.DiscountResponseDto;
import com.sicmss.finance.service.DiscountService;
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
 * REST controller for discount operations.
 */
@Tag(name = "Discounts", description = "Discount management endpoints")
@RestController
@RequestMapping("/discounts")
public class DiscountController {

    private final DiscountService discountService;

    public DiscountController(DiscountService discountService) {
        this.discountService = discountService;
    }

    /**
     * Create discount.
     */
    @Operation(summary = "Create discount", description = "Create a new discount")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<DiscountResponseDto>> createDiscount(@Valid @RequestBody DiscountCreateDto dto) {
        DiscountResponseDto discount = discountService.createDiscount(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Discount created successfully", discount));
    }

    /**
     * Get discount by ID.
     */
    @Operation(summary = "Get discount by ID", description = "Get discount by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DiscountResponseDto>> getDiscountById(@PathVariable UUID id) {
        DiscountResponseDto discount = discountService.getDiscountById(id);
        return ResponseEntity.ok(ApiResponse.success("Discount retrieved successfully", discount));
    }

    /**
     * Get discounts by student.
     */
    @Operation(summary = "Get discounts by student", description = "Get discounts for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DiscountResponseDto>>> getDiscountsByStudent(@PathVariable UUID studentId) {
        List<DiscountResponseDto> discounts = discountService.getDiscountsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Discounts retrieved successfully", discounts));
    }

    /**
     * Approve discount.
     */
    @Operation(summary = "Approve discount", description = "Approve a discount")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<DiscountResponseDto>> approveDiscount(@PathVariable UUID id, @RequestParam UUID approvedById) {
        DiscountResponseDto discount = discountService.approveDiscount(id, approvedById);
        return ResponseEntity.ok(ApiResponse.success("Discount approved successfully", discount));
    }
}
