package com.sicmss.attendance.repository;

import com.sicmss.attendance.entity.Attendance;
import com.sicmss.attendance.entity.AttendanceStatus;
import com.sicmss.students.entity.Student;
import com.sicmss.school.entity.SchoolClass;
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
 * Repository for attendance operations.
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    @Query("SELECT a FROM Attendance a JOIN a.student s WHERE s.id = :studentId")
    List<Attendance> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT a FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId")
    List<Attendance> findBySchoolClassId(@Param("classId") UUID classId);

    List<Attendance> findByAttendanceDate(LocalDate date);

    @Query("SELECT a FROM Attendance a JOIN a.student s JOIN a.schoolClass sc WHERE s.id = :studentId AND sc.id = :classId AND a.attendanceDate = :date")
    Optional<Attendance> findByStudentIdAndSchoolClassIdAndAttendanceDate(
            @Param("studentId") UUID studentId, @Param("classId") UUID classId, @Param("date") LocalDate date
    );

    @Query("SELECT a FROM Attendance a JOIN a.student s WHERE s.id = :studentId AND a.attendanceDate = :date")
    List<Attendance> findByStudentIdAndAttendanceDate(@Param("studentId") UUID studentId, @Param("date") LocalDate date);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Attendance a JOIN a.student s JOIN a.schoolClass sc WHERE s.id = :studentId AND sc.id = :classId AND a.attendanceDate = :date")
    boolean existsByStudentIdAndSchoolClassIdAndAttendanceDate(@Param("studentId") UUID studentId, @Param("classId") UUID classId, @Param("date") LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.status = :status")
    List<Attendance> findByStatus(@Param("status") AttendanceStatus status);

    @Query("SELECT a FROM Attendance a JOIN a.student st WHERE st.id = :studentId AND a.attendanceDate >= :startDate AND a.attendanceDate <= :endDate")
    List<Attendance> findByStudentIdAndDateRange(
            @Param("studentId") UUID studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT a FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId AND a.attendanceDate >= :startDate AND a.attendanceDate <= :endDate")
    List<Attendance> findByClassIdAndDateRange(
            @Param("classId") UUID classId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT a FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId AND a.attendanceDate = :date")
    List<Attendance> findByClassIdAndDate(
            @Param("classId") UUID classId,
            @Param("date") LocalDate date
    );

    @Query("SELECT COUNT(a) FROM Attendance a JOIN a.student st WHERE st.id = :studentId AND a.attendanceDate >= :startDate AND a.attendanceDate <= :endDate AND a.status = :status")
    long countByStudentIdAndDateRangeAndStatus(
            @Param("studentId") UUID studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") AttendanceStatus status
    );

    @Query("SELECT COUNT(a) FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId AND a.attendanceDate = :date AND a.status = :status")
    long countByClassIdAndDateAndStatus(
            @Param("classId") UUID classId,
            @Param("date") LocalDate date,
            @Param("status") AttendanceStatus status
    );

    @Query("SELECT a FROM Attendance a JOIN a.student st WHERE st.id = :studentId ORDER BY a.attendanceDate DESC")
    Page<Attendance> findByStudentIdOrderByDateDesc(
            @Param("studentId") UUID studentId,
            Pageable pageable
    );

    @Query("SELECT a FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId ORDER BY a.attendanceDate DESC")
    Page<Attendance> findByClassIdOrderByDateDesc(
            @Param("classId") UUID classId,
            Pageable pageable
    );

    @Query("SELECT a FROM Attendance a JOIN a.student s WHERE s.id = :studentId")
    Page<Attendance> findByStudentId(@Param("studentId") UUID studentId, Pageable pageable);

    @Query("SELECT a FROM Attendance a JOIN a.schoolClass sc WHERE sc.id = :classId")
    Page<Attendance> findBySchoolClassId(@Param("classId") UUID classId, Pageable pageable);
}
