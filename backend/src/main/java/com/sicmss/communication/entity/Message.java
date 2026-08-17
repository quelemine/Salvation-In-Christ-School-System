package com.sicmss.communication.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.users.entity.User;
import jakarta.persistence.*;

/**
 * Message entity representing internal messages between users.
 */
@Entity
@Table(name = "messages", indexes = {
    @Index(name = "idx_messages_sender", columnList = "sender_id"),
    @Index(name = "idx_messages_receiver", columnList = "receiver_id"),
    @Index(name = "idx_messages_sent_at", columnList = "sent_at"),
    @Index(name = "idx_messages_read_status", columnList = "read_status")
})
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    @Column(name = "message_body", columnDefinition = "TEXT", nullable = false)
    private String messageBody;

    @Column(name = "read_status", nullable = false)
    private Boolean readStatus = false;

    @Column(name = "sent_at", nullable = false)
    private java.time.LocalDateTime sentAt;

    // Getters and Setters
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getMessageBody() { return messageBody; }
    public void setMessageBody(String messageBody) { this.messageBody = messageBody; }

    public Boolean getReadStatus() { return readStatus; }
    public void setReadStatus(Boolean readStatus) { this.readStatus = readStatus; }

    public java.time.LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(java.time.LocalDateTime sentAt) { this.sentAt = sentAt; }
}
