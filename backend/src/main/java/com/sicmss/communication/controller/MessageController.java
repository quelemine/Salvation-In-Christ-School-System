package com.sicmss.communication.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.communication.dto.MessageCreateDto;
import com.sicmss.communication.dto.MessageResponseDto;
import com.sicmss.communication.service.MessageService;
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
 * REST controller for Message operations.
 */
@Tag(name = "Messages", description = "Message management endpoints")
@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(summary = "Create a new message", description = "Send a new message to a user")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<MessageResponseDto>> createMessage(
            @Valid @RequestBody MessageCreateDto dto,
            Authentication authentication) {
        UUID senderId = (UUID) authentication.getPrincipal();
        MessageResponseDto createdMessage = messageService.createMessage(dto, senderId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message sent successfully", createdMessage));
    }

    @Operation(summary = "Get message by ID", description = "Retrieve a message by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<MessageResponseDto>> getMessageById(
            @Parameter(description = "Message ID") @PathVariable UUID id) {
        MessageResponseDto message = messageService.getMessageById(id);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    @Operation(summary = "Get inbox", description = "Retrieve inbox messages for the authenticated user")
    @GetMapping("/inbox")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<MessageResponseDto>>> getInbox(
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<MessageResponseDto> messages = messageService.getInbox(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @Operation(summary = "Get sent messages", description = "Retrieve sent messages for the authenticated user")
    @GetMapping("/sent")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<MessageResponseDto>>> getSent(
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<MessageResponseDto> messages = messageService.getSent(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @Operation(summary = "Get unread messages", description = "Retrieve unread messages for the authenticated user")
    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<MessageResponseDto>>> getUnread(
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<MessageResponseDto> messages = messageService.getUnread(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @Operation(summary = "Search inbox", description = "Search inbox messages by keyword")
    @GetMapping("/inbox/search")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Page<MessageResponseDto>>> searchInbox(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            Pageable pageable,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Page<MessageResponseDto> messages = messageService.searchInbox(userId, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @Operation(summary = "Get unread count", description = "Get count of unread messages for the authenticated user")
    @GetMapping("/unread/count")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        Long count = messageService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @Operation(summary = "Get conversation", description = "Get conversation between two users")
    @GetMapping("/conversation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>> getConversation(
            @Parameter(description = "Other user ID") @RequestParam UUID otherUserId,
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        List<MessageResponseDto> messages = messageService.getConversation(userId, otherUserId);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @Operation(summary = "Mark message as read", description = "Mark a message as read")
    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<MessageResponseDto>> markAsRead(
            @Parameter(description = "Message ID") @PathVariable UUID id) {
        MessageResponseDto message = messageService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success("Message marked as read", message));
    }

    @Operation(summary = "Delete message", description = "Delete a message by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT')")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @Parameter(description = "Message ID") @PathVariable UUID id) {
        messageService.deleteMessage(id);
        return ResponseEntity.ok(ApiResponse.success("Message deleted successfully", null));
    }
}
