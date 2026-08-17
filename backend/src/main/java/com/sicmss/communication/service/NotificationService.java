package com.sicmss.communication.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.communication.dto.NotificationCreateDto;
import com.sicmss.communication.dto.NotificationResponseDto;
import com.sicmss.communication.entity.Notification;
import com.sicmss.communication.entity.NotificationType;
import com.sicmss.communication.repository.NotificationRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for Notification operations.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public NotificationResponseDto createNotification(NotificationCreateDto dto) {
        log.info("Creating notification for user: {} with type: {}", dto.getUserId(), dto.getType());

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + dto.getUserId()));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(dto.getTitle());
        notification.setMessage(dto.getMessage());
        notification.setType(dto.getType());
        notification.setIsRead(false);

        Notification savedNotification = notificationRepository.save(notification);
        log.info("Notification created successfully with ID: {}", savedNotification.getId());

        return toResponseDto(savedNotification);
    }

    public NotificationResponseDto getNotificationById(UUID id) {
        log.info("Fetching notification with ID: {}", id);
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));
        return toResponseDto(notification);
    }

    public Page<NotificationResponseDto> getNotificationsByUser(UUID userId, Pageable pageable) {
        log.info("Fetching notifications for user: {}", userId);
        Page<Notification> notifications = notificationRepository.findByUser(userId, pageable);
        return notifications.map(this::toResponseDto);
    }

    public Page<NotificationResponseDto> getUnreadNotifications(UUID userId, Pageable pageable) {
        log.info("Fetching unread notifications for user: {}", userId);
        Page<Notification> notifications = notificationRepository.findUnread(userId, pageable);
        return notifications.map(this::toResponseDto);
    }

    public Page<NotificationResponseDto> getNotificationsByUserAndType(UUID userId, NotificationType type, Pageable pageable) {
        log.info("Fetching notifications for user: {} with type: {}", userId, type);
        Page<Notification> notifications = notificationRepository.findByUserAndType(userId, type, pageable);
        return notifications.map(this::toResponseDto);
    }

    public Long getUnreadCount(UUID userId) {
        log.info("Getting unread notification count for user: {}", userId);
        return notificationRepository.countUnread(userId);
    }

    public Page<NotificationResponseDto> searchNotifications(UUID userId, String keyword, Pageable pageable) {
        log.info("Searching notifications for user: {} with keyword: {}", userId, keyword);
        Page<Notification> notifications = notificationRepository.search(userId, keyword, pageable);
        return notifications.map(this::toResponseDto);
    }

    public List<NotificationResponseDto> getRecentUnread(UUID userId) {
        log.info("Fetching recent unread notifications for user: {}", userId);
        List<Notification> notifications = notificationRepository.findRecentUnread(userId);
        return notifications.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional
    public NotificationResponseDto markAsRead(UUID id) {
        log.info("Marking notification as read with ID: {}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));

        notification.setIsRead(true);
        Notification updatedNotification = notificationRepository.save(notification);
        log.info("Notification marked as read successfully with ID: {}", updatedNotification.getId());

        return toResponseDto(updatedNotification);
    }

    @Transactional
    public void markAllAsRead(UUID userId) {
        log.info("Marking all notifications as read for user: {}", userId);

        List<Notification> unreadNotifications = notificationRepository.findUnread(userId, Pageable.unpaged()).getContent();
        unreadNotifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);
        log.info("All notifications marked as read for user: {}", userId);
    }

    @Transactional
    public void deleteNotification(UUID id) {
        log.info("Deleting notification with ID: {}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));

        notificationRepository.delete(notification);
        log.info("Notification deleted successfully with ID: {}", id);
    }

    private NotificationResponseDto toResponseDto(Notification notification) {
        NotificationResponseDto dto = new NotificationResponseDto();
        dto.setId(notification.getId());
        dto.setUserId(notification.getUser().getId());
        dto.setUserFirstName(notification.getUser().getFirstName());
        dto.setUserLastName(notification.getUser().getLastName());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setIsRead(notification.getIsRead());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setUpdatedAt(notification.getUpdatedAt());
        return dto;
    }
}
