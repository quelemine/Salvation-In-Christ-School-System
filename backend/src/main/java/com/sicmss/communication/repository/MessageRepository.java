package com.sicmss.communication.repository;

import com.sicmss.communication.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Message entity.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query("SELECT m FROM Message m JOIN m.receiver r WHERE m.deletedAt IS NULL AND r.id = :userId ORDER BY m.sentAt DESC")
    Page<Message> findInbox(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT m FROM Message m JOIN m.sender s WHERE m.deletedAt IS NULL AND s.id = :userId ORDER BY m.sentAt DESC")
    Page<Message> findSent(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT m FROM Message m JOIN m.receiver r WHERE m.deletedAt IS NULL AND r.id = :userId AND m.readStatus = false ORDER BY m.sentAt DESC")
    Page<Message> findUnread(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT m FROM Message m JOIN m.receiver r WHERE m.deletedAt IS NULL AND r.id = :userId AND (LOWER(m.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.messageBody) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Message> searchInbox(@Param("userId") UUID userId, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(m) FROM Message m JOIN m.receiver r WHERE m.deletedAt IS NULL AND r.id = :userId AND m.readStatus = false")
    Long countUnread(@Param("userId") UUID userId);

    @Query("SELECT m FROM Message m JOIN m.sender s JOIN m.receiver r WHERE m.deletedAt IS NULL AND (s.id = :userId1 OR r.id = :userId1) AND (s.id = :userId2 OR r.id = :userId2) ORDER BY m.sentAt DESC")
    List<Message> findConversation(@Param("userId1") UUID userId1, @Param("userId2") UUID userId2);
}
