package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Waiver;
import com.sicmss.finance.entity.WaiverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for waiver operations.
 */
@Repository
public interface WaiverRepository extends JpaRepository<Waiver, UUID> {

    @Query("SELECT w FROM Waiver w JOIN w.studentFee sf JOIN sf.student s WHERE s.id = :studentId")
    List<Waiver> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT w FROM Waiver w JOIN w.studentFee sf WHERE sf.id = :studentFeeId")
    List<Waiver> findByStudentFeeId(@Param("studentFeeId") UUID studentFeeId);

    @Query("SELECT w FROM Waiver w WHERE w.status = :status")
    List<Waiver> findByStatus(@Param("status") WaiverStatus status);

    @Query("SELECT w FROM Waiver w JOIN w.student s WHERE s.id = :studentId AND w.status = :status")
    List<Waiver> findByStudentIdAndStatus(@Param("studentId") UUID studentId, @Param("status") WaiverStatus status);

    @Query("SELECT SUM(w.amount) FROM Waiver w JOIN w.studentFee sf WHERE sf.id = :studentFeeId AND w.status = :status")
    Double getTotalWaiverByStudentFeeAndStatus(@Param("studentFeeId") UUID studentFeeId, @Param("status") WaiverStatus status);
}
