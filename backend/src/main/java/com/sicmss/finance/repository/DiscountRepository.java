package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Discount;
import com.sicmss.finance.entity.DiscountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for discount operations.
 */
@Repository
public interface DiscountRepository extends JpaRepository<Discount, UUID> {

    @Query("SELECT d FROM Discount d JOIN d.student st WHERE st.id = :studentId")
    List<Discount> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT d FROM Discount d JOIN d.studentFee sf WHERE sf.id = :studentFeeId")
    List<Discount> findByStudentFeeId(@Param("studentFeeId") UUID studentFeeId);

    @Query("SELECT d FROM Discount d WHERE d.status = :status")
    List<Discount> findByStatus(@Param("status") DiscountStatus status);

    @Query("SELECT d FROM Discount d JOIN d.student st WHERE st.id = :studentId AND d.status = :status")
    List<Discount> findByStudentIdAndStatus(@Param("studentId") UUID studentId, @Param("status") DiscountStatus status);

    @Query("SELECT SUM(d.amount) FROM Discount d JOIN d.studentFee sf WHERE sf.id = :studentFeeId AND d.status = :status")
    Double getTotalDiscountByStudentFeeAndStatus(@Param("studentFeeId") UUID studentFeeId, @Param("status") DiscountStatus status);
}
