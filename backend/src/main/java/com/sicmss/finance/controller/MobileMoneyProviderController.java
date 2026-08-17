package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.MobileMoneyProviderCreateDto;
import com.sicmss.finance.dto.MobileMoneyProviderResponseDto;
import com.sicmss.finance.service.MobileMoneyProviderService;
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
 * REST controller for Mobile Money provider operations.
 */
@Tag(name = "Mobile Money Providers", description = "Mobile Money provider management endpoints")
@RestController
@RequestMapping("/mobile-money-providers")
public class MobileMoneyProviderController {

    private final MobileMoneyProviderService mobileMoneyProviderService;

    public MobileMoneyProviderController(MobileMoneyProviderService mobileMoneyProviderService) {
        this.mobileMoneyProviderService = mobileMoneyProviderService;
    }

    /**
     * Create Mobile Money provider.
     */
    @Operation(summary = "Create Mobile Money provider", description = "Create a new Mobile Money provider")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<MobileMoneyProviderResponseDto>> createProvider(@Valid @RequestBody MobileMoneyProviderCreateDto dto) {
        MobileMoneyProviderResponseDto provider = mobileMoneyProviderService.createProvider(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Mobile Money provider created successfully", provider));
    }

    /**
     * Get provider by ID.
     */
    @Operation(summary = "Get provider by ID", description = "Get Mobile Money provider by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<MobileMoneyProviderResponseDto>> getProviderById(@PathVariable UUID id) {
        MobileMoneyProviderResponseDto provider = mobileMoneyProviderService.getProviderById(id);
        return ResponseEntity.ok(ApiResponse.success("Mobile Money provider retrieved successfully", provider));
    }

    /**
     * Get all active providers.
     */
    @Operation(summary = "Get active providers", description = "Get all active Mobile Money providers")
    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MobileMoneyProviderResponseDto>>> getActiveProviders() {
        List<MobileMoneyProviderResponseDto> providers = mobileMoneyProviderService.getActiveProviders();
        return ResponseEntity.ok(ApiResponse.success("Active Mobile Money providers retrieved successfully", providers));
    }
}
