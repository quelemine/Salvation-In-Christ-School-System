package com.sicmss.grades.repository;

import com.sicmss.grades.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for subject operations.
 */
@Repository
public interface SubjectRepository extends JpaRepository<Subject, UUID> {

    @Query("SELECT s FROM Subject s WHERE s.code = :code")
    Optional<Subject> findByCode(@Param("code") String code);

    @Query("SELECT s FROM Subject s WHERE s.isActive = true")
    List<Subject> findByIsActiveTrue();

    @Query("SELECT s FROM Subject s JOIN s.department d WHERE d.id = :departmentId")
    List<Subject> findByDepartmentId(@Param("departmentId") UUID departmentId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Subject s WHERE s.code = :code")
    boolean existsByCode(@Param("code") String code);
}
