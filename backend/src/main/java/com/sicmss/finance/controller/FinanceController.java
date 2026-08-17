package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.FinanceDashboardDto;
import com.sicmss.finance.service.FinanceDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for Finance Dashboard operations.
 */
@Tag(name = "Finance Dashboard", description = "Finance dashboard statistics endpoints")
@RestController
@RequestMapping("/finance/dashboard")
public class FinanceController {

    private final FinanceDashboardService financeDashboardService;

    public FinanceController(FinanceDashboardService financeDashboardService) {
        this.financeDashboardService = financeDashboardService;
    }

    @Operation(summary = "Get finance dashboard statistics", description = "Retrieve overall finance statistics for the dashboard")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<FinanceDashboardDto>> getFinanceDashboard() {
        FinanceDashboardDto dashboard = financeDashboardService.getFinanceDashboard();
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }
}
