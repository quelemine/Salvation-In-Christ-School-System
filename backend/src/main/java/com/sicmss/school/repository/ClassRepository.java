package com.sicmss.school.repository;

import com.sicmss.school.entity.ClassStatus;
import com.sicmss.school.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SchoolClass entity.
 */
@Repository
public interface ClassRepository extends JpaRepository<SchoolClass, UUID>, JpaSpecificationExecutor<SchoolClass> {

    @Query("SELECT sc FROM SchoolClass sc JOIN sc.department d WHERE d.id = :departmentId")
    List<SchoolClass> findByDepartmentId(@Param("departmentId") UUID departmentId);

    @Query("SELECT sc FROM SchoolClass sc WHERE sc.status = :status")
    List<SchoolClass> findByStatus(@Param("status") ClassStatus status);

    @Query("SELECT sc FROM SchoolClass sc JOIN sc.department d WHERE sc.name = :name AND d.id = :departmentId")
    Optional<SchoolClass> findByNameAndDepartmentId(@Param("name") String name, @Param("departmentId") UUID departmentId);

    @Query("SELECT sc FROM SchoolClass sc WHERE sc.code = :code")
    Optional<SchoolClass> findByCode(@Param("code") String code);

    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM SchoolClass sc JOIN sc.department d WHERE sc.name = :name AND d.id = :departmentId")
    boolean existsByNameAndDepartmentId(@Param("name") String name, @Param("departmentId") UUID departmentId);

    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM SchoolClass sc WHERE sc.code = :code")
    boolean existsByCode(@Param("code") String code);
}
