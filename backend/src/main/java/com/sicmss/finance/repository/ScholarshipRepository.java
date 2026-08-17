package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Scholarship;
import com.sicmss.finance.entity.ScholarshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for scholarship operations.
 */
@Repository
public interface ScholarshipRepository extends JpaRepository<Scholarship, UUID> {

    @Query("SELECT s FROM Scholarship s JOIN s.student st WHERE st.id = :studentId")
    List<Scholarship> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT s FROM Scholarship s WHERE s.status = :status")
    List<Scholarship> findByStatus(@Param("status") ScholarshipStatus status);

    @Query("SELECT s FROM Scholarship s JOIN s.student st WHERE st.id = :studentId AND s.status = :status")
    List<Scholarship> findByStudentIdAndStatus(@Param("studentId") UUID studentId, @Param("status") ScholarshipStatus status);

    @Query("SELECT s FROM Scholarship s WHERE s.status = :status AND s.startDate <= :date AND (s.endDate IS NULL OR s.endDate >= :date)")
    List<Scholarship> findActiveScholarships(@Param("status") ScholarshipStatus status, @Param("date") LocalDate date);

    @Query("SELECT SUM(s.amount) FROM Scholarship s JOIN s.student st WHERE st.id = :studentId AND s.status = :status")
    Double getTotalScholarshipByStudentAndStatus(@Param("studentId") UUID studentId, @Param("status") ScholarshipStatus status);
}
