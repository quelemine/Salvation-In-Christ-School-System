package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.CurrencyCreateDto;
import com.sicmss.finance.dto.CurrencyResponseDto;
import com.sicmss.finance.repository.CurrencyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for currency operations.
 */
@Tag(name = "Currencies", description = "Currency management endpoints")
@RestController
@RequestMapping("/currencies")
public class CurrencyController {

    private final CurrencyRepository currencyRepository;

    public CurrencyController(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    /**
     * Create currency.
     */
    @Operation(summary = "Create currency", description = "Create a new currency")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<CurrencyResponseDto>> createCurrency(@Valid @RequestBody CurrencyCreateDto dto) {
        if (currencyRepository.existsByCode(dto.getCode())) {
            return ResponseEntity.badRequest().build();
        }

        com.sicmss.finance.entity.Currency currency = new com.sicmss.finance.entity.Currency();
        currency.setCode(dto.getCode());
        currency.setName(dto.getName());
        currency.setSymbol(dto.getSymbol());
        currency.setIsActive(dto.getIsActive());

        com.sicmss.finance.entity.Currency saved = currencyRepository.save(currency);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Currency created successfully", toResponseDto(saved)));
    }

    /**
     * Get all currencies.
     */
    @Operation(summary = "Get all currencies", description = "Get all currencies")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CurrencyResponseDto>>> getAllCurrencies() {
        List<com.sicmss.finance.entity.Currency> currencies = currencyRepository.findAll();
        List<CurrencyResponseDto> dtos = currencies.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Currencies retrieved successfully", dtos));
    }

    /**
     * Get currency by ID.
     */
    @Operation(summary = "Get currency by ID", description = "Get currency by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CurrencyResponseDto>> getCurrencyById(@PathVariable UUID id) {
        com.sicmss.finance.entity.Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Currency not found"));
        return ResponseEntity.ok(ApiResponse.success("Currency retrieved successfully", toResponseDto(currency)));
    }

    /**
     * Convert entity to DTO.
     */
    private CurrencyResponseDto toResponseDto(com.sicmss.finance.entity.Currency currency) {
        CurrencyResponseDto dto = new CurrencyResponseDto();
        dto.setId(currency.getId());
        dto.setCode(currency.getCode());
        dto.setName(currency.getName());
        dto.setSymbol(currency.getSymbol());
        dto.setIsActive(currency.getIsActive());
        return dto;
    }
}
