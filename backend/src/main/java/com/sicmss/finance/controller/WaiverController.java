package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.WaiverCreateDto;
import com.sicmss.finance.dto.WaiverResponseDto;
import com.sicmss.finance.service.WaiverService;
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
 * REST controller for waiver operations.
 */
@Tag(name = "Waivers", description = "Waiver management endpoints")
@RestController
@RequestMapping("/waivers")
public class WaiverController {

    private final WaiverService waiverService;

    public WaiverController(WaiverService waiverService) {
        this.waiverService = waiverService;
    }

    /**
     * Create waiver.
     */
    @Operation(summary = "Create waiver", description = "Create a new waiver")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'FINANCE_STAFF')")
    public ResponseEntity<ApiResponse<WaiverResponseDto>> createWaiver(@Valid @RequestBody WaiverCreateDto dto) {
        WaiverResponseDto waiver = waiverService.createWaiver(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Waiver created successfully", waiver));
    }

    /**
     * Get waiver by ID.
     */
    @Operation(summary = "Get waiver by ID", description = "Get waiver by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<WaiverResponseDto>> getWaiverById(@PathVariable UUID id) {
        WaiverResponseDto waiver = waiverService.getWaiverById(id);
        return ResponseEntity.ok(ApiResponse.success("Waiver retrieved successfully", waiver));
    }

    /**
     * Get waivers by student.
     */
    @Operation(summary = "Get waivers by student", description = "Get waivers for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<WaiverResponseDto>>> getWaiversByStudent(@PathVariable UUID studentId) {
        List<WaiverResponseDto> waivers = waiverService.getWaiversByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Waivers retrieved successfully", waivers));
    }

    /**
     * Approve waiver.
     */
    @Operation(summary = "Approve waiver", description = "Approve a waiver")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<WaiverResponseDto>> approveWaiver(@PathVariable UUID id, @RequestParam UUID approvedById) {
        WaiverResponseDto waiver = waiverService.approveWaiver(id, approvedById);
        return ResponseEntity.ok(ApiResponse.success("Waiver approved successfully", waiver));
    }
}
