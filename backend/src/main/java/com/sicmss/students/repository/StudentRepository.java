package com.sicmss.students.repository;

import com.sicmss.school.entity.SchoolClass;
import com.sicmss.students.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Student entity.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, UUID>, JpaSpecificationExecutor<Student> {

    @Query("SELECT s FROM Student s WHERE s.studentId = :studentId")
    Optional<Student> findByStudentId(@Param("studentId") String studentId);

    @Query("SELECT s FROM Student s WHERE s.admissionNumber = :admissionNumber")
    Optional<Student> findByAdmissionNumber(@Param("admissionNumber") String admissionNumber);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Student s WHERE s.studentId = :studentId")
    boolean existsByStudentId(@Param("studentId") String studentId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Student s WHERE s.admissionNumber = :admissionNumber")
    boolean existsByAdmissionNumber(@Param("admissionNumber") String admissionNumber);

    @Query("SELECT MAX(s.studentId) FROM Student s WHERE s.studentId LIKE 'STU-%'")
    String findMaxStudentId();

    @Query("SELECT s FROM Student s WHERE s.user.id = :userId")
    Optional<Student> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT s FROM StudentProgression sp JOIN sp.student s WHERE sp.schoolClass = :schoolClass AND sp.current = true")
    List<Student> findBySchoolClass(@Param("schoolClass") SchoolClass schoolClass);

    @Query("SELECT s FROM StudentProgression sp JOIN sp.student s WHERE sp.department = :department AND sp.current = true")
    List<Student> findByDepartment(@Param("department") String department);
}
