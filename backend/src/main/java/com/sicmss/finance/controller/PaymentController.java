package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.PaymentCreateDto;
import com.sicmss.finance.dto.PaymentResponseDto;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for Payment operations.
 */
@Tag(name = "Payments", description = "Payment management endpoints")
@RestController
@RequestMapping("/finance/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Create a new payment", description = "Record a new payment from a student")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> createPayment(@Valid @RequestBody PaymentCreateDto dto) {
        PaymentResponseDto createdPayment = paymentService.createPayment(dto, dto.getSyncSource());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment recorded successfully", createdPayment));
    }

    @Operation(summary = "Get payment by ID", description = "Retrieve a payment by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> getPaymentById(
            @Parameter(description = "Payment ID") @PathVariable UUID id) {
        PaymentResponseDto payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    @Operation(summary = "Get payments by student", description = "Retrieve all payments for a specific student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getPaymentsByStudent(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        List<PaymentResponseDto> payments = paymentService.getPaymentsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @Operation(summary = "Get all payments", description = "Retrieve all payments with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<PaymentResponseDto>>> getAllPayments(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<PaymentResponseDto> payments = paymentService.getAllPayments(pageable);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @Operation(summary = "Get payments by date", description = "Retrieve payments for a specific date")
    @GetMapping("/date/{paymentDate}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getPaymentsByDate(
            @Parameter(description = "Payment date") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDate) {
        List<PaymentResponseDto> payments = paymentService.getPaymentsByDate(paymentDate);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @Operation(summary = "Get payments by method", description = "Retrieve payments by payment method")
    @GetMapping("/method/{paymentMethod}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getPaymentsByMethod(
            @Parameter(description = "Payment method") @PathVariable PaymentMethod paymentMethod) {
        List<PaymentResponseDto> payments = paymentService.getPaymentsByMethod(paymentMethod);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @Operation(summary = "Get payments between dates", description = "Retrieve payments within a date range")
    @GetMapping("/between")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getPaymentsBetweenDates(
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<PaymentResponseDto> payments = paymentService.getPaymentsBetweenDates(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }
}
