package com.sicmss.communication.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.communication.dto.AnnouncementCreateDto;
import com.sicmss.communication.dto.AnnouncementResponseDto;
import com.sicmss.communication.dto.AnnouncementUpdateDto;
import com.sicmss.communication.entity.AnnouncementStatus;
import com.sicmss.communication.entity.Priority;
import com.sicmss.communication.entity.TargetAudience;
import com.sicmss.communication.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for Announcement operations.
 */
@Tag(name = "Announcements", description = "Announcement management endpoints")
@RestController
@RequestMapping("/api/v1/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Operation(summary = "Create a new announcement", description = "Create a new announcement")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AnnouncementResponseDto>> createAnnouncement(
            @Valid @RequestBody AnnouncementCreateDto dto,
            Authentication authentication) {
        UUID createdById = (UUID) authentication.getPrincipal();
        AnnouncementResponseDto createdAnnouncement = announcementService.createAnnouncement(dto, createdById);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Announcement created successfully", createdAnnouncement));
    }

    @Operation(summary = "Get announcement by ID", description = "Retrieve an announcement by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<AnnouncementResponseDto>> getAnnouncementById(
            @Parameter(description = "Announcement ID") @PathVariable UUID id) {
        AnnouncementResponseDto announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(ApiResponse.success(announcement));
    }

    @Operation(summary = "Get all announcements", description = "Retrieve all announcements with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getAllAnnouncements(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getAllAnnouncements(pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Get announcements by status", description = "Retrieve announcements by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getAnnouncementsByStatus(
            @Parameter(description = "Announcement status") @PathVariable AnnouncementStatus status,
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getAnnouncementsByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Get announcements by target audience", description = "Retrieve announcements by target audience")
    @GetMapping("/audience/{audience}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getAnnouncementsByTargetAudience(
            @Parameter(description = "Target audience") @PathVariable TargetAudience audience,
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getAnnouncementsByTargetAudience(audience, pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Get announcements by priority", description = "Retrieve announcements by priority")
    @GetMapping("/priority/{priority}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getAnnouncementsByPriority(
            @Parameter(description = "Priority") @PathVariable Priority priority,
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getAnnouncementsByPriority(priority, pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Get active announcements", description = "Retrieve currently active announcements")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getActiveAnnouncements(
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getActiveAnnouncements(pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Get announcements created by user", description = "Retrieve announcements created by a specific user")
    @GetMapping("/created-by/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> getAnnouncementsByCreatedBy(
            @Parameter(description = "User ID") @PathVariable UUID userId,
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.getAnnouncementsByCreatedBy(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Search announcements", description = "Search announcements by keyword")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<AnnouncementResponseDto>>> searchAnnouncements(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            Pageable pageable) {
        Page<AnnouncementResponseDto> announcements = announcementService.searchAnnouncements(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }

    @Operation(summary = "Update announcement", description = "Update an existing announcement")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AnnouncementResponseDto>> updateAnnouncement(
            @Parameter(description = "Announcement ID") @PathVariable UUID id,
            @Valid @RequestBody AnnouncementUpdateDto dto) {
        AnnouncementResponseDto updatedAnnouncement = announcementService.updateAnnouncement(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Announcement updated successfully", updatedAnnouncement));
    }

    @Operation(summary = "Delete announcement", description = "Delete an announcement by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAnnouncement(
            @Parameter(description = "Announcement ID") @PathVariable UUID id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(ApiResponse.success("Announcement deleted successfully", null));
    }
}
