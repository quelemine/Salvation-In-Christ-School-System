package com.sicmss.finance.repository;

import com.sicmss.finance.entity.PaymentReversal;
import com.sicmss.finance.entity.ReversalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for payment reversal operations.
 */
@Repository
public interface PaymentReversalRepository extends JpaRepository<PaymentReversal, UUID> {

    @Query("SELECT pr FROM PaymentReversal pr JOIN pr.originalPayment p WHERE p.id = :paymentId")
    List<PaymentReversal> findByOriginalPaymentId(@Param("paymentId") UUID paymentId);

    List<PaymentReversal> findByStatus(ReversalStatus status);

    @Query("SELECT pr FROM PaymentReversal pr JOIN pr.originalPayment p WHERE p.id = :paymentId AND pr.status = :status")
    List<PaymentReversal> findByPaymentIdAndStatus(@Param("paymentId") UUID paymentId, @Param("status") ReversalStatus status);

    @Query("SELECT CASE WHEN COUNT(pr) > 0 THEN true ELSE false END FROM PaymentReversal pr JOIN pr.originalPayment p WHERE p.id = :paymentId AND pr.status = :status")
    boolean existsByOriginalPaymentIdAndStatus(@Param("paymentId") UUID paymentId, @Param("status") ReversalStatus status);
}
