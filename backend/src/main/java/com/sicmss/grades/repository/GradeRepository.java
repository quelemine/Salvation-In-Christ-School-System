package com.sicmss.grades.repository;

import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.entity.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for grade operations.
 */
@Repository
public interface GradeRepository extends JpaRepository<Grade, UUID> {

    @Query("SELECT g FROM Grade g JOIN g.assessment a WHERE a.id = :assessmentId")
    List<Grade> findByAssessmentId(@Param("assessmentId") UUID assessmentId);

    @Query("SELECT g FROM Grade g JOIN g.student s WHERE s.id = :studentId")
    List<Grade> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT g FROM Grade g JOIN g.assessment a JOIN g.student s WHERE a.id = :assessmentId AND s.id = :studentId")
    Optional<Grade> findByAssessmentIdAndStudentId(@Param("assessmentId") UUID assessmentId, @Param("studentId") UUID studentId);

    @Query("SELECT g FROM Grade g WHERE g.status = :status")
    List<Grade> findByStatus(@Param("status") AssessmentStatus status);

    @Query("SELECT g FROM Grade g JOIN g.student s JOIN g.assessment a JOIN a.subject sub WHERE s.id = :studentId AND sub.id = :subjectId")
    List<Grade> findByStudentIdAndSubjectId(
            @Param("studentId") UUID studentId,
            @Param("subjectId") UUID subjectId
    );

    @Query("SELECT g FROM Grade g JOIN g.assessment a JOIN a.schoolClass sc JOIN a.subject sub WHERE sc.id = :classId AND sub.id = :subjectId")
    List<Grade> findByClassIdAndSubjectId(
            @Param("classId") UUID classId,
            @Param("subjectId") UUID subjectId
    );

    @Query("SELECT AVG(g.percentage) FROM Grade g JOIN g.student s WHERE s.id = :studentId")
    Double calculateStudentAverage(@Param("studentId") UUID studentId);

    @Query("SELECT AVG(g.percentage) FROM Grade g JOIN g.assessment a JOIN a.schoolClass sc WHERE sc.id = :classId")
    Double calculateClassAverage(@Param("classId") UUID classId);

    @Query("SELECT AVG(g.percentage) FROM Grade g JOIN g.assessment a JOIN a.subject s WHERE s.id = :subjectId")
    Double calculateSubjectAverage(@Param("subjectId") UUID subjectId);

    @Query("SELECT COUNT(g) FROM Grade g JOIN g.student s WHERE s.id = :studentId AND g.percentage >= 50")
    long countPassedByStudent(@Param("studentId") UUID studentId);

    @Query("SELECT COUNT(g) FROM Grade g JOIN g.student s WHERE s.id = :studentId AND g.percentage < 50")
    long countFailedByStudent(@Param("studentId") UUID studentId);

    @Query("SELECT g FROM Grade g JOIN g.student s WHERE s.id = :studentId")
    Page<Grade> findByStudentId(@Param("studentId") UUID studentId, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT g FROM Grade g JOIN g.assessment a WHERE a.id = :assessmentId")
    Page<Grade> findByAssessmentId(@Param("assessmentId") UUID assessmentId, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END FROM Grade g JOIN g.assessment a JOIN g.student s WHERE a.id = :assessmentId AND s.id = :studentId")
    boolean existsByAssessmentIdAndStudentId(@Param("assessmentId") UUID assessmentId, @Param("studentId") UUID studentId);
}
