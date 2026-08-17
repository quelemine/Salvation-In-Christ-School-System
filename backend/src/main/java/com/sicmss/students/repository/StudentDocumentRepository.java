package com.sicmss.students.repository;

import com.sicmss.students.entity.StudentDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for StudentDocument entity.
 */
@Repository
public interface StudentDocumentRepository extends JpaRepository<StudentDocument, UUID> {

    @Query("SELECT sd FROM StudentDocument sd JOIN sd.student s WHERE s.id = :studentId")
    List<StudentDocument> findByStudentId(@Param("studentId") UUID studentId);
}
