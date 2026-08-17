package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Invoice;
import com.sicmss.finance.entity.InvoiceStatus;
import com.sicmss.students.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Invoice entity.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    @Query("SELECT i FROM Invoice i JOIN i.student s WHERE s = :student")
    List<Invoice> findByStudent(@Param("student") Student student);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceNumber = :invoiceNumber")
    Optional<Invoice> findByInvoiceNumber(@Param("invoiceNumber") String invoiceNumber);

    @Query("SELECT i FROM Invoice i WHERE i.status = :status")
    List<Invoice> findByStatus(@Param("status") InvoiceStatus status);

    @Query("SELECT i FROM Invoice i JOIN i.student st WHERE st.id = :studentId AND i.status = :status")
    List<Invoice> findByStudentIdAndStatus(
        @Param("studentId") UUID studentId,
        @Param("status") InvoiceStatus status
    );

    @Query("SELECT i FROM Invoice i WHERE i.dueDate < :currentDate AND i.status = :status")
    List<Invoice> findOverdueInvoices(
        @Param("currentDate") LocalDate currentDate,
        @Param("status") InvoiceStatus status
    );

    @Query("SELECT SUM(i.netAmount) FROM Invoice i WHERE i.status = :status")
    Double getTotalInvoiceAmountByStatus(@Param("status") InvoiceStatus status);
}
