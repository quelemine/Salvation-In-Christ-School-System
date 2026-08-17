package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.ExchangeRateCreateDto;
import com.sicmss.finance.dto.ExchangeRateResponseDto;
import com.sicmss.finance.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for exchange rate operations.
 */
@Tag(name = "Exchange Rates", description = "Exchange rate management endpoints")
@RestController
@RequestMapping("/exchange-rates")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    /**
     * Create exchange rate.
     */
    @Operation(summary = "Create exchange rate", description = "Create a new exchange rate")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ExchangeRateResponseDto>> createExchangeRate(@Valid @RequestBody ExchangeRateCreateDto dto) {
        ExchangeRateResponseDto exchangeRate = exchangeRateService.createExchangeRate(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Exchange rate created successfully", exchangeRate));
    }

    /**
     * Get exchange rate by ID.
     */
    @Operation(summary = "Get exchange rate by ID", description = "Get exchange rate by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ExchangeRateResponseDto>> getExchangeRateById(@PathVariable UUID id) {
        ExchangeRateResponseDto exchangeRate = exchangeRateService.getExchangeRateById(id);
        return ResponseEntity.ok(ApiResponse.success("Exchange rate retrieved successfully", exchangeRate));
    }

    /**
     * Get latest exchange rate.
     */
    @Operation(summary = "Get latest exchange rate", description = "Get latest exchange rate for currency pair")
    @GetMapping("/latest")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ExchangeRateResponseDto>> getLatestExchangeRate(
            @RequestParam UUID baseCurrency,
            @RequestParam UUID targetCurrency) {
        ExchangeRateResponseDto exchangeRate = exchangeRateService.getLatestExchangeRate(baseCurrency, targetCurrency);
        return ResponseEntity.ok(ApiResponse.success("Latest exchange rate retrieved successfully", exchangeRate));
    }

    /**
     * Get exchange rates by currency pair.
     */
    @Operation(summary = "Get exchange rates by currency pair", description = "Get all exchange rates for currency pair")
    @GetMapping("/pair")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ExchangeRateResponseDto>>> getExchangeRatesByCurrencyPair(
            @RequestParam UUID baseCurrency,
            @RequestParam UUID targetCurrency) {
        List<ExchangeRateResponseDto> exchangeRates = exchangeRateService.getExchangeRatesByCurrencyPair(baseCurrency, targetCurrency);
        return ResponseEntity.ok(ApiResponse.success("Exchange rates retrieved successfully", exchangeRates));
    }

    /**
     * Convert amount.
     */
    @Operation(summary = "Convert amount", description = "Convert amount from one currency to another")
    @PostMapping("/convert")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BigDecimal>> convertAmount(
            @RequestParam BigDecimal amount,
            @RequestParam String fromCurrency,
            @RequestParam String toCurrency) {
        BigDecimal convertedAmount = exchangeRateService.convertAmount(amount, fromCurrency, toCurrency);
        return ResponseEntity.ok(ApiResponse.success("Amount converted successfully", convertedAmount));
    }
}
