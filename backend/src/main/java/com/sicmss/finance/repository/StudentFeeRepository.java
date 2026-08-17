package com.sicmss.finance.repository;

import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.students.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentFee entity.
 */
@Repository
public interface StudentFeeRepository extends JpaRepository<StudentFee, UUID> {

    @Query("SELECT sf FROM StudentFee sf JOIN sf.student st WHERE st.id = :studentId")
    List<StudentFee> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT sf FROM StudentFee sf JOIN sf.student s WHERE s = :student")
    List<StudentFee> findByStudent(@Param("student") Student student);

    @Query("SELECT sf FROM StudentFee sf JOIN sf.student s JOIN sf.feeStructure fs WHERE s = :student AND fs.id = :feeStructureId")
    Optional<StudentFee> findByStudentAndFeeStructure(
        @Param("student") Student student,
        @Param("feeStructureId") UUID feeStructureId
    );

    @Query("SELECT sf FROM StudentFee sf WHERE sf.paymentStatus = :status")
    List<StudentFee> findByPaymentStatus(@Param("status") PaymentStatus status);

    @Query("SELECT sf FROM StudentFee sf JOIN sf.student st WHERE st.id = :studentId AND sf.paymentStatus = :status")
    List<StudentFee> findByStudentIdAndPaymentStatus(
        @Param("studentId") UUID studentId,
        @Param("status") PaymentStatus status
    );

    @Query("SELECT SUM(sf.balanceAmount) FROM StudentFee sf WHERE sf.paymentStatus = :status")
    Double getTotalOutstandingByStatus(@Param("status") PaymentStatus status);
}
