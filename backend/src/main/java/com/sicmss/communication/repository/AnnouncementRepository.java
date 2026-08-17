package com.sicmss.communication.repository;

import com.sicmss.communication.entity.Announcement;
import com.sicmss.communication.entity.AnnouncementStatus;
import com.sicmss.communication.entity.Priority;
import com.sicmss.communication.entity.TargetAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Announcement entity.
 */
@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL ORDER BY a.createdAt DESC")
    Page<Announcement> findAllActive(Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.status = :status ORDER BY a.createdAt DESC")
    Page<Announcement> findByStatus(@Param("status") AnnouncementStatus status, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.targetAudience = :audience ORDER BY a.createdAt DESC")
    Page<Announcement> findByTargetAudience(@Param("audience") TargetAudience audience, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.priority = :priority ORDER BY a.createdAt DESC")
    Page<Announcement> findByPriority(@Param("priority") Priority priority, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.publishDate <= :currentDate AND (a.expiryDate IS NULL OR a.expiryDate >= :currentDate) ORDER BY a.createdAt DESC")
    Page<Announcement> findActiveAnnouncements(@Param("currentDate") LocalDate currentDate, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.targetClassId = :classId ORDER BY a.createdAt DESC")
    Page<Announcement> findByTargetClass(@Param("classId") UUID classId, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND a.targetDepartmentId = :departmentId ORDER BY a.createdAt DESC")
    Page<Announcement> findByTargetDepartment(@Param("departmentId") UUID departmentId, Pageable pageable);

    @Query("SELECT a FROM Announcement a JOIN a.createdBy u WHERE a.deletedAt IS NULL AND u.id = :userId ORDER BY a.createdAt DESC")
    Page<Announcement> findByCreatedBy(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.deletedAt IS NULL AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Announcement> search(@Param("keyword") String keyword, Pageable pageable);
}
