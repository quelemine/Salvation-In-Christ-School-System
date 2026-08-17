package com.sicmss.communication.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.communication.dto.NotificationCreateDto;
import com.sicmss.communication.dto.NotificationResponseDto;
import com.sicmss.communication.entity.NotificationType;
import com.sicmss.communication.service.NotificationService;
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

import java.util.List;
import java.util.UUID;

/**
 * REST controller for Notification operations.
 */
@Tag(name = "Notifications", description = "Notification management endpoints")
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Operation(summary = "Create a new notification", description = "Create a new notification for a user")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> createNotification(
            @Valid @RequestBody NotificationCreateDto dto) {
        NotificationResponseDto createdNotification = notificationService.createNotification(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Notification created successfully", createdNotification));
    }

    @Operation(summary = "Get notification by ID", description = "Retrieve a notification by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> getNotificationById(
            @Parameter(description = "Notification ID") @PathVariable UUID id) {
        NotificationResponseDto notification = notificationService.getNotificationById(id);
        return ResponseEntity.ok(ApiResponse.success(notification));
    }

    @Operation(summary = "Get notifications for user", description = "Retrieve notifications for the authenticated user")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<NotificationResponseDto>>> getNotifications(
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<NotificationResponseDto> notifications = notificationService.getNotificationsByUser(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @Operation(summary = "Get unread notifications", description = "Retrieve unread notifications for the authenticated user")
    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<NotificationResponseDto>>> getUnreadNotifications(
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<NotificationResponseDto> notifications = notificationService.getUnreadNotifications(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @Operation(summary = "Get notifications by type", description = "Retrieve notifications by type for the authenticated user")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<NotificationResponseDto>>> getNotificationsByType(
            @Parameter(description = "Notification type") @PathVariable NotificationType type,
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<NotificationResponseDto> notifications = notificationService.getNotificationsByUserAndType(userId, type, pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @Operation(summary = "Get unread count", description = "Get count of unread notifications for the authenticated user")
    @GetMapping("/unread/count")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @Operation(summary = "Search notifications", description = "Search notifications by keyword for the authenticated user")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<NotificationResponseDto>>> searchNotifications(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<NotificationResponseDto> notifications = notificationService.searchNotifications(userId, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @Operation(summary = "Get recent unread notifications", description = "Get recent unread notifications for the authenticated user")
    @GetMapping("/recent-unread")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>> getRecentUnread(
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        List<NotificationResponseDto> notifications = notificationService.getRecentUnread(userId);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @Operation(summary = "Mark notification as read", description = "Mark a notification as read")
    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> markAsRead(
            @Parameter(description = "Notification ID") @PathVariable UUID id) {
        NotificationResponseDto notification = notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
    }

    @Operation(summary = "Mark all notifications as read", description = "Mark all notifications as read for the authenticated user")
    @PutMapping("/read-all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", null));
    }

    @Operation(summary = "Delete notification", description = "Delete a notification by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @Parameter(description = "Notification ID") @PathVariable UUID id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully", null));
    }
}
