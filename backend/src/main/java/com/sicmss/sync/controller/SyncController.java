package com.sicmss.sync.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.sync.dto.*;
import com.sicmss.sync.service.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for synchronization operations.
 */
@Tag(name = "Sync", description = "Synchronization endpoints for offline-first functionality")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/sync")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @Operation(summary = "Push offline changes to server", description = "Upload client changes made while offline")
    @PostMapping("/push")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<SyncPushResponseDto>> pushChanges(
            @Valid @RequestBody SyncPushRequestDto request) {
        SyncPushResponseDto response = syncService.pushChanges(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Pull server changes to client", description = "Download server changes since last sync")
    @GetMapping("/pull")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'ACCOUNTANT', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<SyncPullResponseDto>> pullChanges(
            @RequestParam String lastSyncTimestamp,
            @RequestParam(required = false) String[] entityTypes,
            @RequestParam(defaultValue = "0") int clientChangesCount) {
        
        SyncPullRequestDto request = new SyncPullRequestDto();
        request.setLastSyncTimestamp(java.time.LocalDateTime.parse(lastSyncTimestamp));
        request.setEntityTypes(entityTypes != null ? List.of(entityTypes) : List.of());
        request.setClientChangesCount(clientChangesCount);
        
        SyncPullResponseDto response = syncService.pullChanges(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get synchronization status", description = "Check current sync status and pending changes")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'ACCOUNTANT', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<SyncStatusResponseDto>> getSyncStatus() {
        SyncStatusResponseDto response = syncService.getSyncStatus();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
