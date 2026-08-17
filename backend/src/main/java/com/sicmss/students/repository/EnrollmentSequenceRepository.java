package com.sicmss.students.repository;

import com.sicmss.students.entity.EnrollmentSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EnrollmentSequence entity.
 * Supports concurrency-safe enrollment number generation.
 */
@Repository
public interface EnrollmentSequenceRepository extends JpaRepository<EnrollmentSequence, UUID> {

    @Query("SELECT es FROM EnrollmentSequence es JOIN es.department d JOIN es.academicYear ay WHERE d.id = :departmentId AND ay.id = :academicYearId")
    Optional<EnrollmentSequence> findByDepartmentIdAndAcademicYearId(@Param("departmentId") UUID departmentId, @Param("academicYearId") UUID academicYearId);

    @Modifying
    @Query("UPDATE EnrollmentSequence es SET es.currentSequence = :newSequence, es.version = es.version + 1, es.lastUpdated = CURRENT_TIMESTAMP WHERE es.id = :id AND es.version = :oldVersion")
    int incrementSequence(@Param("id") UUID id, @Param("newSequence") int newSequence, @Param("oldVersion") int oldVersion);
}
