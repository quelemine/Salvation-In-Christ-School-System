package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Cheque;
import com.sicmss.finance.entity.ChequeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for cheque operations.
 */
@Repository
public interface ChequeRepository extends JpaRepository<Cheque, UUID> {

    @Query("SELECT c FROM Cheque c JOIN c.payment p WHERE p.id = :paymentId")
    Optional<Cheque> findByPaymentId(@Param("paymentId") UUID paymentId);

    @Query("SELECT c FROM Cheque c WHERE c.status = :status")
    List<Cheque> findByStatus(@Param("status") ChequeStatus status);

    @Query("SELECT c FROM Cheque c WHERE c.chequeNumber = :chequeNumber")
    Optional<Cheque> findByChequeNumber(@Param("chequeNumber") String chequeNumber);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Cheque c WHERE c.chequeNumber = :chequeNumber")
    boolean existsByChequeNumber(@Param("chequeNumber") String chequeNumber);
}
