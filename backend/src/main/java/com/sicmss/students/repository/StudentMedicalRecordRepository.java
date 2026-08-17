package com.sicmss.students.repository;

import com.sicmss.students.entity.StudentMedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentMedicalRecord entity.
 */
@Repository
public interface StudentMedicalRecordRepository extends JpaRepository<StudentMedicalRecord, UUID> {

    @Query("SELECT smr FROM StudentMedicalRecord smr JOIN smr.student s WHERE s.id = :studentId")
    Optional<StudentMedicalRecord> findByStudentId(@Param("studentId") UUID studentId);
}
