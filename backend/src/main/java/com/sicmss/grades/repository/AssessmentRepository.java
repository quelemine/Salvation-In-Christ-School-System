package com.sicmss.grades.repository;

import com.sicmss.grades.entity.Assessment;
import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.entity.AssessmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for assessment operations.
 */
@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    @Query("SELECT a FROM Assessment a JOIN a.subject s WHERE s.id = :subjectId")
    List<Assessment> findBySubjectId(@Param("subjectId") UUID subjectId);

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc WHERE sc.id = :classId")
    List<Assessment> findByClassId(@Param("classId") UUID classId);

    @Query("SELECT a FROM Assessment a JOIN a.academicYear ay WHERE ay.id = :academicYearId")
    List<Assessment> findByAcademicYearId(@Param("academicYearId") UUID academicYearId);

    List<Assessment> findByAssessmentType(AssessmentType assessmentType);

    List<Assessment> findByStatus(AssessmentStatus status);

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc JOIN a.academicYear ay WHERE sc.id = :classId AND ay.id = :academicYearId")
    List<Assessment> findByClassIdAndAcademicYearId(@Param("classId") UUID classId, @Param("academicYearId") UUID academicYearId);

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc JOIN a.academicYear ay JOIN a.subject s WHERE sc.id = :classId AND ay.id = :academicYearId AND s.id = :subjectId")
    List<Assessment> findByClassAndAcademicYearAndSubject(
            @Param("classId") UUID classId,
            @Param("academicYearId") UUID academicYearId,
            @Param("subjectId") UUID subjectId
    );

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc WHERE sc.id = :classId AND a.assessmentDate >= :startDate AND a.assessmentDate <= :endDate")
    List<Assessment> findByClassIdAndDateRange(
            @Param("classId") UUID classId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT a FROM Assessment a JOIN a.academicYear ay WHERE ay.id = :academicYearId AND a.status = :status")
    List<Assessment> findByAcademicYearAndStatus(
            @Param("academicYearId") UUID academicYearId,
            @Param("status") AssessmentStatus status
    );

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc WHERE sc.id = :classId")
    Page<Assessment> findByClassId(@Param("classId") UUID classId, Pageable pageable);

    @Query("SELECT a FROM Assessment a JOIN a.subject s WHERE s.id = :subjectId")
    Page<Assessment> findBySubjectId(@Param("subjectId") UUID subjectId, Pageable pageable);

    @Query("SELECT a FROM Assessment a JOIN a.schoolClass sc WHERE sc.id = :classId ORDER BY a.assessmentDate DESC")
    Page<Assessment> findByClassIdOrderByDateDesc(
            @Param("classId") UUID classId,
            Pageable pageable
    );

    @Query("SELECT a FROM Assessment a JOIN a.subject s WHERE s.id = :subjectId ORDER BY a.assessmentDate DESC")
    Page<Assessment> findBySubjectIdOrderByDateDesc(
            @Param("subjectId") UUID subjectId,
            Pageable pageable
    );
}
