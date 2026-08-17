package com.sicmss.communication.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.communication.dto.MessageCreateDto;
import com.sicmss.communication.dto.MessageResponseDto;
import com.sicmss.communication.entity.Message;
import com.sicmss.communication.repository.MessageRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for Message operations.
 */
@Service
public class MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageService(
            MessageRepository messageRepository,
            UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MessageResponseDto createMessage(MessageCreateDto dto, UUID senderId) {
        log.info("Creating message from sender: {} to receiver: {}", senderId, dto.getReceiverId());

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found with ID: " + senderId));

        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found with ID: " + dto.getReceiverId()));

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setSubject(dto.getSubject());
        message.setMessageBody(dto.getMessageBody());
        message.setReadStatus(false);
        message.setSentAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        log.info("Message created successfully with ID: {}", savedMessage.getId());

        return toResponseDto(savedMessage);
    }

    public MessageResponseDto getMessageById(UUID id) {
        log.info("Fetching message with ID: {}", id);
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with ID: " + id));
        return toResponseDto(message);
    }

    public Page<MessageResponseDto> getInbox(UUID userId, Pageable pageable) {
        log.info("Fetching inbox for user: {}", userId);
        Page<Message> messages = messageRepository.findInbox(userId, pageable);
        return messages.map(this::toResponseDto);
    }

    public Page<MessageResponseDto> getSent(UUID userId, Pageable pageable) {
        log.info("Fetching sent messages for user: {}", userId);
        Page<Message> messages = messageRepository.findSent(userId, pageable);
        return messages.map(this::toResponseDto);
    }

    public Page<MessageResponseDto> getUnread(UUID userId, Pageable pageable) {
        log.info("Fetching unread messages for user: {}", userId);
        Page<Message> messages = messageRepository.findUnread(userId, pageable);
        return messages.map(this::toResponseDto);
    }

    public Page<MessageResponseDto> searchInbox(UUID userId, String keyword, Pageable pageable) {
        log.info("Searching inbox for user: {} with keyword: {}", userId, keyword);
        Page<Message> messages = messageRepository.searchInbox(userId, keyword, pageable);
        return messages.map(this::toResponseDto);
    }

    public Long getUnreadCount(UUID userId) {
        log.info("Getting unread message count for user: {}", userId);
        return messageRepository.countUnread(userId);
    }

    public List<MessageResponseDto> getConversation(UUID userId1, UUID userId2) {
        log.info("Fetching conversation between users: {} and {}", userId1, userId2);
        List<Message> messages = messageRepository.findConversation(userId1, userId2);
        return messages.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional
    public MessageResponseDto markAsRead(UUID id) {
        log.info("Marking message as read with ID: {}", id);

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with ID: " + id));

        message.setReadStatus(true);
        Message updatedMessage = messageRepository.save(message);
        log.info("Message marked as read successfully with ID: {}", updatedMessage.getId());

        return toResponseDto(updatedMessage);
    }

    @Transactional
    public void deleteMessage(UUID id) {
        log.info("Deleting message with ID: {}", id);

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with ID: " + id));

        messageRepository.delete(message);
        log.info("Message deleted successfully with ID: {}", id);
    }

    private MessageResponseDto toResponseDto(Message message) {
        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(message.getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderFirstName(message.getSender().getFirstName());
        dto.setSenderLastName(message.getSender().getLastName());
        dto.setReceiverId(message.getReceiver().getId());
        dto.setReceiverFirstName(message.getReceiver().getFirstName());
        dto.setReceiverLastName(message.getReceiver().getLastName());
        dto.setSubject(message.getSubject());
        dto.setMessageBody(message.getMessageBody());
        dto.setReadStatus(message.getReadStatus());
        dto.setSentAt(message.getSentAt());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setUpdatedAt(message.getUpdatedAt());
        return dto;
    }
}
