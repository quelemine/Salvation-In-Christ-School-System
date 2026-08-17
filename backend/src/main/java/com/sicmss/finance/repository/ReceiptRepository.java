package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for receipt operations.
 */
@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {

    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    @Query("SELECT r FROM Receipt r JOIN r.student s WHERE s.id = :studentId")
    List<Receipt> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT r FROM Receipt r JOIN r.payment p WHERE p.id = :paymentId")
    List<Receipt> findByPaymentId(@Param("paymentId") UUID paymentId);

    List<Receipt> findByReceiptDate(LocalDate receiptDate);

    @Query("SELECT r FROM Receipt r WHERE r.receiptDate >= :startDate AND r.receiptDate <= :endDate")
    List<Receipt> findReceiptsByDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    boolean existsByReceiptNumber(String receiptNumber);
}
