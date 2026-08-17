package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.PaymentMethodConfigurationCreateDto;
import com.sicmss.finance.dto.PaymentMethodConfigurationResponseDto;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.service.PaymentMethodConfigurationService;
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
 * REST controller for payment method configuration operations.
 */
@Tag(name = "Payment Method Configuration", description = "Payment method configuration endpoints")
@RestController
@RequestMapping("/finance/payment-methods")
public class PaymentMethodConfigurationController {

    private final PaymentMethodConfigurationService paymentMethodConfigurationService;

    public PaymentMethodConfigurationController(PaymentMethodConfigurationService paymentMethodConfigurationService) {
        this.paymentMethodConfigurationService = paymentMethodConfigurationService;
    }

    @Operation(summary = "Create or update payment method configuration", description = "Create or update payment method configuration")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<PaymentMethodConfigurationResponseDto>> createOrUpdateConfiguration(
            @Valid @RequestBody PaymentMethodConfigurationCreateDto dto) {
        PaymentMethodConfigurationResponseDto response = paymentMethodConfigurationService.createOrUpdateConfiguration(dto);
        return ResponseEntity.ok(ApiResponse.success("Payment method configuration saved successfully", response));
    }

    @Operation(summary = "Get payment method configuration by payment method", description = "Get payment method configuration by payment method")
    @GetMapping("/{paymentMethod}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PaymentMethodConfigurationResponseDto>> getConfigurationByPaymentMethod(
            @PathVariable PaymentMethod paymentMethod) {
        PaymentMethodConfigurationResponseDto response = paymentMethodConfigurationService.getConfigurationByPaymentMethod(paymentMethod);
        return ResponseEntity.ok(ApiResponse.success("Payment method configuration retrieved successfully", response));
    }

    @Operation(summary = "Get all payment method configurations", description = "Get all payment method configurations")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PaymentMethodConfigurationResponseDto>>> getAllConfigurations() {
        List<PaymentMethodConfigurationResponseDto> response = paymentMethodConfigurationService.getAllConfigurations();
        return ResponseEntity.ok(ApiResponse.success("Payment method configurations retrieved successfully", response));
    }

    @Operation(summary = "Get enabled payment method configurations", description = "Get enabled payment method configurations")
    @GetMapping("/enabled")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PaymentMethodConfigurationResponseDto>>> getEnabledConfigurations() {
        List<PaymentMethodConfigurationResponseDto> response = paymentMethodConfigurationService.getEnabledConfigurations();
        return ResponseEntity.ok(ApiResponse.success("Enabled payment method configurations retrieved successfully", response));
    }

    @Operation(summary = "Enable payment method", description = "Enable a payment method")
    @PatchMapping("/{paymentMethod}/enable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<PaymentMethodConfigurationResponseDto>> enablePaymentMethod(
            @PathVariable PaymentMethod paymentMethod) {
        PaymentMethodConfigurationResponseDto response = paymentMethodConfigurationService.enablePaymentMethod(paymentMethod);
        return ResponseEntity.ok(ApiResponse.success("Payment method enabled successfully", response));
    }

    @Operation(summary = "Disable payment method", description = "Disable a payment method")
    @PatchMapping("/{paymentMethod}/disable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<PaymentMethodConfigurationResponseDto>> disablePaymentMethod(
            @PathVariable PaymentMethod paymentMethod) {
        PaymentMethodConfigurationResponseDto response = paymentMethodConfigurationService.disablePaymentMethod(paymentMethod);
        return ResponseEntity.ok(ApiResponse.success("Payment method disabled successfully", response));
    }

    @Operation(summary = "Delete payment method configuration", description = "Delete payment method configuration")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteConfiguration(@PathVariable UUID id) {
        paymentMethodConfigurationService.deleteConfiguration(id);
        return ResponseEntity.ok(ApiResponse.success("Payment method configuration deleted successfully", null));
    }
}
