package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.InvoiceCreateDto;
import com.sicmss.finance.dto.InvoiceResponseDto;
import com.sicmss.finance.entity.InvoiceStatus;
import com.sicmss.finance.service.InvoiceService;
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
 * REST controller for Invoice operations.
 */
@Tag(name = "Invoices", description = "Invoice management endpoints")
@RestController
@RequestMapping("/finance/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @Operation(summary = "Create a new invoice", description = "Generate a new invoice for a student")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<InvoiceResponseDto>> createInvoice(@Valid @RequestBody InvoiceCreateDto dto) {
        InvoiceResponseDto createdInvoice = invoiceService.createInvoice(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invoice created successfully", createdInvoice));
    }

    @Operation(summary = "Get invoice by ID", description = "Retrieve an invoice by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<InvoiceResponseDto>> getInvoiceById(
            @Parameter(description = "Invoice ID") @PathVariable UUID id) {
        InvoiceResponseDto invoice = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }

    @Operation(summary = "Get invoice by number", description = "Retrieve an invoice by its invoice number")
    @GetMapping("/number/{invoiceNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<InvoiceResponseDto>> getInvoiceByNumber(
            @Parameter(description = "Invoice number") @PathVariable String invoiceNumber) {
        InvoiceResponseDto invoice = invoiceService.getInvoiceByNumber(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }

    @Operation(summary = "Get invoices by student", description = "Retrieve all invoices for a specific student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<InvoiceResponseDto>>> getInvoicesByStudent(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        List<InvoiceResponseDto> invoices = invoiceService.getInvoicesByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @Operation(summary = "Get all invoices", description = "Retrieve all invoices with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<InvoiceResponseDto>>> getAllInvoices(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<InvoiceResponseDto> invoices = invoiceService.getAllInvoices(pageable);
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @Operation(summary = "Get invoices by status", description = "Retrieve invoices by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<InvoiceResponseDto>>> getInvoicesByStatus(
            @Parameter(description = "Invoice status") @PathVariable InvoiceStatus status) {
        List<InvoiceResponseDto> invoices = invoiceService.getInvoicesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @Operation(summary = "Get overdue invoices", description = "Retrieve all overdue invoices")
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<InvoiceResponseDto>>> getOverdueInvoices() {
        List<InvoiceResponseDto> invoices = invoiceService.getOverdueInvoices();
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @Operation(summary = "Mark invoice as paid", description = "Mark an invoice as paid")
    @PostMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<InvoiceResponseDto>> markInvoiceAsPaid(
            @Parameter(description = "Invoice ID") @PathVariable UUID id) {
        InvoiceResponseDto invoice = invoiceService.markInvoiceAsPaid(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice marked as paid successfully", invoice));
    }

    @Operation(summary = "Cancel invoice", description = "Cancel an invoice")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<InvoiceResponseDto>> cancelInvoice(
            @Parameter(description = "Invoice ID") @PathVariable UUID id) {
        InvoiceResponseDto invoice = invoiceService.cancelInvoice(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice cancelled successfully", invoice));
    }
}
