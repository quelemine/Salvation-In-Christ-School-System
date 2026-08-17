package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.service.FinancialReportService;
import com.sicmss.finance.service.StudentFinancialStatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for financial reports.
 */
@Tag(name = "Financial Reports", description = "Financial reports endpoints")
@RestController
@RequestMapping("/reports/finance")
public class FinancialReportsController {

    private final FinancialReportService financialReportService;
    private final StudentFinancialStatementService studentFinancialStatementService;

    public FinancialReportsController(FinancialReportService financialReportService,
                                     StudentFinancialStatementService studentFinancialStatementService) {
        this.financialReportService = financialReportService;
        this.studentFinancialStatementService = studentFinancialStatementService;
    }

    /**
     * Daily collection report.
     */
    @Operation(summary = "Daily collection report", description = "Get daily collection report")
    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<FinancialReportService.DailyCollectionReport>> getDailyCollectionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        FinancialReportService.DailyCollectionReport report = financialReportService.getDailyCollectionReport(date);
        return ResponseEntity.ok(ApiResponse.success("Daily collection report retrieved successfully", report));
    }

    /**
     * Student balance report.
     */
    @Operation(summary = "Outstanding fees report", description = "Get outstanding fees report")
    @GetMapping("/outstanding")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<FinancialReportService.OutstandingFeesReport>> getOutstandingFeesReport() {
        FinancialReportService.OutstandingFeesReport report = financialReportService.getOutstandingFeesReport();
        return ResponseEntity.ok(ApiResponse.success("Outstanding fees report retrieved successfully", report));
    }

    /**
     * Payment report.
     */
    @Operation(summary = "Payment report", description = "Get payment report with filters")
    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<FinancialReportService.PaymentReport>> getPaymentReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        FinancialReportService.PaymentReport report = financialReportService.getPaymentReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Payment report retrieved successfully", report));
    }

    /**
     * Revenue summary.
     */
    @Operation(summary = "Revenue summary", description = "Get revenue summary")
    @GetMapping("/revenue-summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<FinancialReportService.RevenueSummaryReport>> getRevenueSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        FinancialReportService.RevenueSummaryReport report = financialReportService.getRevenueSummaryReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Revenue summary retrieved successfully", report));
    }

    /**
     * Student financial statement.
     */
    @Operation(summary = "Student financial statement", description = "Get student financial statement")
    @GetMapping("/student/{studentId}/statement")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StudentFinancialStatementService.StudentFinancialStatement>> getStudentFinancialStatement(
            @PathVariable UUID studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StudentFinancialStatementService.StudentFinancialStatement statement = studentFinancialStatementService.getStudentFinancialStatement(studentId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Student financial statement retrieved successfully", statement));
    }

    /**
     * Student balance summary.
     */
    @Operation(summary = "Student balance summary", description = "Get student balance summary")
    @GetMapping("/student/{studentId}/balance-summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StudentFinancialStatementService.StudentBalanceSummary>> getStudentBalanceSummary(
            @PathVariable UUID studentId) {
        StudentFinancialStatementService.StudentBalanceSummary summary = studentFinancialStatementService.getStudentBalanceSummary(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student balance summary retrieved successfully", summary));
    }
}
