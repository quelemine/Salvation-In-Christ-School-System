package com.sicmss.school.repository;

import com.sicmss.school.entity.Department;
import com.sicmss.school.entity.DepartmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Department entity.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID>, JpaSpecificationExecutor<Department> {

    @Query("SELECT d FROM Department d WHERE d.name = :name")
    Optional<Department> findByName(@Param("name") String name);

    @Query("SELECT d FROM Department d WHERE d.code = :code")
    Optional<Department> findByCode(@Param("code") String code);

    @Query("SELECT d FROM Department d WHERE d.status = :status")
    List<Department> findByStatus(@Param("status") DepartmentStatus status);

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Department d WHERE d.name = :name")
    boolean existsByName(@Param("name") String name);

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Department d WHERE d.code = :code")
    boolean existsByCode(@Param("code") String code);
}
