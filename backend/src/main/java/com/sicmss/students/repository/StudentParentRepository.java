package com.sicmss.students.repository;

import com.sicmss.students.entity.StudentParent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for StudentParent entity.
 */
@Repository
public interface StudentParentRepository extends JpaRepository<StudentParent, UUID> {

    @Query("SELECT sp FROM StudentParent sp JOIN sp.student s WHERE s.id = :studentId")
    List<StudentParent> findByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT sp FROM StudentParent sp JOIN sp.student s WHERE s.id = :studentId AND sp.isEmergencyContact = true")
    List<StudentParent> findByStudentIdAndIsEmergencyContactTrue(@Param("studentId") UUID studentId);

    @Query("SELECT sp FROM StudentParent sp WHERE sp.parent.id = :parentId")
    List<StudentParent> findByParentId(@Param("parentId") UUID parentId);
}
