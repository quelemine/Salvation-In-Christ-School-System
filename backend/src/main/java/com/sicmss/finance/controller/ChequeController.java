package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.ChequeCreateDto;
import com.sicmss.finance.dto.ChequeResponseDto;
import com.sicmss.finance.entity.ChequeStatus;
import com.sicmss.finance.service.ChequeService;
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
 * REST controller for cheque operations.
 */
@Tag(name = "Cheques", description = "Cheque management endpoints")
@RestController
@RequestMapping("/cheques")
public class ChequeController {

    private final ChequeService chequeService;

    public ChequeController(ChequeService chequeService) {
        this.chequeService = chequeService;
    }

    /**
     * Create cheque.
     */
    @Operation(summary = "Create cheque", description = "Create a new cheque for a payment")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> createCheque(@Valid @RequestBody ChequeCreateDto dto) {
        ChequeResponseDto cheque = chequeService.createCheque(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cheque created successfully", cheque));
    }

    /**
     * Get cheque by ID.
     */
    @Operation(summary = "Get cheque by ID", description = "Get cheque by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> getChequeById(@PathVariable UUID id) {
        ChequeResponseDto cheque = chequeService.getChequeById(id);
        return ResponseEntity.ok(ApiResponse.success("Cheque retrieved successfully", cheque));
    }

    /**
     * Get cheque by payment ID.
     */
    @Operation(summary = "Get cheque by payment", description = "Get cheque by payment ID")
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> getChequeByPaymentId(@PathVariable UUID paymentId) {
        ChequeResponseDto cheque = chequeService.getChequeByPaymentId(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Cheque retrieved successfully", cheque));
    }

    /**
     * Mark cheque as cleared.
     */
    @Operation(summary = "Mark cheque as cleared", description = "Mark a cheque as cleared")
    @PutMapping("/{id}/clear")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> markChequeCleared(@PathVariable UUID id) {
        ChequeResponseDto cheque = chequeService.markChequeCleared(id);
        return ResponseEntity.ok(ApiResponse.success("Cheque marked as cleared successfully", cheque));
    }

    /**
     * Mark cheque as bounced.
     */
    @Operation(summary = "Mark cheque as bounced", description = "Mark a cheque as bounced")
    @PutMapping("/{id}/bounce")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> markChequeBounced(@PathVariable UUID id, @RequestParam String bouncedReason) {
        ChequeResponseDto cheque = chequeService.markChequeBounced(id, bouncedReason);
        return ResponseEntity.ok(ApiResponse.success("Cheque marked as bounced successfully", cheque));
    }

    /**
     * Cancel cheque.
     */
    @Operation(summary = "Cancel cheque", description = "Cancel a cheque")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<ChequeResponseDto>> cancelCheque(@PathVariable UUID id) {
        ChequeResponseDto cheque = chequeService.cancelCheque(id);
        return ResponseEntity.ok(ApiResponse.success("Cheque cancelled successfully", cheque));
    }

    /**
     * Get cheques by status.
     */
    @Operation(summary = "Get cheques by status", description = "Get cheques by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<List<ChequeResponseDto>>> getChequesByStatus(@PathVariable ChequeStatus status) {
        List<ChequeResponseDto> cheques = chequeService.getChequesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Cheques retrieved successfully", cheques));
    }
}
