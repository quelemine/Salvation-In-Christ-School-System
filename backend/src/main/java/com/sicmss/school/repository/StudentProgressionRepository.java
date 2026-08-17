package com.sicmss.school.repository;

import com.sicmss.school.entity.StudentProgression;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentProgression entity.
 * Updated to support Student entity and department tracking.
 */
@Repository
public interface StudentProgressionRepository extends JpaRepository<StudentProgression, UUID>, JpaSpecificationExecutor<StudentProgression> {

    @Query("SELECT sp FROM StudentProgression sp JOIN sp.student s WHERE s.id = :studentId")
    List<StudentProgression> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT sp FROM StudentProgression sp JOIN FETCH sp.student s JOIN FETCH sp.department d JOIN FETCH sp.schoolClass sc JOIN FETCH sp.academicYear ay WHERE s.id = :studentId")
    List<StudentProgression> findByStudentIdWithRelations(@Param("studentId") UUID studentId);

    @Query("SELECT sp FROM StudentProgression sp JOIN sp.student s WHERE s.id = :studentId ORDER BY sp.startDate DESC")
    List<StudentProgression> findByStudentIdOrderByStartDateDesc(@Param("studentId") UUID studentId);

    @Query("SELECT sp FROM StudentProgression sp JOIN FETCH sp.student s JOIN FETCH sp.department d JOIN FETCH sp.schoolClass sc JOIN FETCH sp.academicYear ay WHERE sc.id = :classId")
    List<StudentProgression> findBySchoolClassIdWithRelations(@Param("classId") UUID classId);

    @Query("SELECT sp FROM StudentProgression sp JOIN sp.schoolClass sc WHERE sc.id = :classId")
    List<StudentProgression> findBySchoolClassId(@Param("classId") UUID classId);

    @Query("SELECT sp FROM StudentProgression sp JOIN FETCH sp.student s JOIN FETCH sp.department d JOIN FETCH sp.schoolClass sc JOIN FETCH sp.academicYear ay WHERE ay.id = :academicYearId")
    List<StudentProgression> findByAcademicYearIdWithRelations(@Param("academicYearId") UUID academicYearId);

    @Query("SELECT sp FROM StudentProgression sp JOIN sp.academicYear ay WHERE ay.id = :academicYearId")
    List<StudentProgression> findByAcademicYearId(@Param("academicYearId") UUID academicYearId);

    @Query("SELECT sp FROM StudentProgression sp JOIN FETCH sp.student s JOIN FETCH sp.department d JOIN FETCH sp.schoolClass sc JOIN FETCH sp.academicYear ay")
    List<StudentProgression> findAllWithRelations();

    @Query("SELECT sp FROM StudentProgression sp JOIN FETCH sp.student s JOIN FETCH sp.department d JOIN FETCH sp.schoolClass sc JOIN FETCH sp.academicYear ay WHERE sp.id = :id")
    Optional<StudentProgression> findByIdWithRelations(@Param("id") UUID id);

    @Query("SELECT sp FROM StudentProgression sp WHERE sp.enrollmentNumber = :enrollmentNumber")
    Optional<StudentProgression> findByEnrollmentNumber(@Param("enrollmentNumber") String enrollmentNumber);

    @Query("SELECT CASE WHEN COUNT(sp) > 0 THEN true ELSE false END FROM StudentProgression sp WHERE sp.enrollmentNumber = :enrollmentNumber")
    boolean existsByEnrollmentNumber(@Param("enrollmentNumber") String enrollmentNumber);

    @Query("SELECT sp FROM StudentProgression sp JOIN sp.department d WHERE d.id = :departmentId")
    List<StudentProgression> findByDepartmentId(@Param("departmentId") UUID departmentId);
}
