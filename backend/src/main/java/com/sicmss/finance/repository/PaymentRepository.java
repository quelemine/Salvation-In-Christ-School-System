package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.students.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for Payment entity.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    @Query("SELECT p FROM Payment p JOIN p.student s WHERE s = :student")
    List<Payment> findByStudent(@Param("student") Student student);

    @Query("SELECT p FROM Payment p JOIN p.student s WHERE s.id = :studentId")
    List<Payment> findByStudentId(@Param("studentId") UUID studentId);

    List<Payment> findByDate(LocalDate date);

    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);

    java.util.Optional<Payment> findByReferenceNumber(String referenceNumber);

    @Query("SELECT p FROM Payment p WHERE p.date >= :startDate AND p.date <= :endDate")
    List<Payment> findPaymentsByDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("SELECT SUM(p.amount) FROM Payment p JOIN p.student s WHERE s.id = :studentId")
    Double getTotalPaymentsByStudent(@Param("studentId") UUID studentId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.date >= :startDate AND p.date <= :endDate")
    Double getTotalPaymentsBetweenDates(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
