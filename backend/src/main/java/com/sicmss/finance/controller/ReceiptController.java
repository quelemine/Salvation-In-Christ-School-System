package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.ReceiptResponseDto;
import com.sicmss.finance.service.ReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for receipt operations.
 */
@Tag(name = "Receipts", description = "Receipt management endpoints")
@RestController
@RequestMapping("/receipts")
public class ReceiptController {

    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    /**
     * Generate receipt for payment.
     */
    @Operation(summary = "Generate receipt", description = "Generate receipt for a payment")
    @PostMapping("/payment/{paymentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ReceiptResponseDto>> generateReceipt(@PathVariable UUID paymentId, @RequestParam String generatedById) {
        ReceiptResponseDto receipt = receiptService.generateReceipt(paymentId, generatedById);
        return ResponseEntity.ok(ApiResponse.success("Receipt generated successfully", receipt));
    }

    /**
     * Get receipt by ID.
     */
    @Operation(summary = "Get receipt by ID", description = "Get receipt by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ReceiptResponseDto>> getReceiptById(@PathVariable UUID id) {
        ReceiptResponseDto receipt = receiptService.getReceiptById(id);
        return ResponseEntity.ok(ApiResponse.success("Receipt retrieved successfully", receipt));
    }

    /**
     * Get receipts by student.
     */
    @Operation(summary = "Get receipts by student", description = "Get receipts for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ReceiptResponseDto>>> getReceiptsByStudent(@PathVariable UUID studentId) {
        List<ReceiptResponseDto> receipts = receiptService.getReceiptsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Receipts retrieved successfully", receipts));
    }
}
