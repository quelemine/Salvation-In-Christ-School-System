package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.PaymentReversalCreateDto;
import com.sicmss.finance.dto.PaymentReversalResponseDto;
import com.sicmss.finance.service.PaymentReversalService;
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
 * REST controller for payment reversal operations.
 */
@Tag(name = "Payment Reversals", description = "Payment reversal management endpoints")
@RestController
@RequestMapping("/payment-reversals")
public class PaymentReversalController {

    private final PaymentReversalService paymentReversalService;

    public PaymentReversalController(PaymentReversalService paymentReversalService) {
        this.paymentReversalService = paymentReversalService;
    }

    /**
     * Create reversal request.
     */
    @Operation(summary = "Create reversal request", description = "Create a payment reversal request")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<PaymentReversalResponseDto>> createReversalRequest(@Valid @RequestBody PaymentReversalCreateDto dto) {
        PaymentReversalResponseDto reversal = paymentReversalService.createReversalRequest(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reversal request created successfully", reversal));
    }

    /**
     * Get reversal by ID.
     */
    @Operation(summary = "Get reversal by ID", description = "Get payment reversal by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PaymentReversalResponseDto>> getReversalById(@PathVariable UUID id) {
        PaymentReversalResponseDto reversal = paymentReversalService.getReversalById(id);
        return ResponseEntity.ok(ApiResponse.success("Reversal retrieved successfully", reversal));
    }

    /**
     * Get reversals by payment.
     */
    @Operation(summary = "Get reversals by payment", description = "Get reversals for a payment")
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<List<PaymentReversalResponseDto>>> getReversalsByPayment(@PathVariable UUID paymentId) {
        List<PaymentReversalResponseDto> reversals = paymentReversalService.getReversalsByPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Reversals retrieved successfully", reversals));
    }

    /**
     * Approve reversal.
     */
    @Operation(summary = "Approve reversal", description = "Approve a payment reversal")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentReversalResponseDto>> approveReversal(@PathVariable UUID id, @RequestParam String approvedById, @RequestParam(required = false) String approvalNotes) {
        PaymentReversalResponseDto reversal = paymentReversalService.approveReversal(id, approvedById, approvalNotes);
        return ResponseEntity.ok(ApiResponse.success("Reversal approved successfully", reversal));
    }

    /**
     * Reject reversal.
     */
    @Operation(summary = "Reject reversal", description = "Reject a payment reversal")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentReversalResponseDto>> rejectReversal(@PathVariable UUID id, @RequestParam String approvedById, @RequestParam(required = false) String approvalNotes) {
        PaymentReversalResponseDto reversal = paymentReversalService.rejectReversal(id, approvedById, approvalNotes);
        return ResponseEntity.ok(ApiResponse.success("Reversal rejected successfully", reversal));
    }
}
