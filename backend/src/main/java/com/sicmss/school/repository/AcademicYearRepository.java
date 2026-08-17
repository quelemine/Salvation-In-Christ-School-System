package com.sicmss.school.repository;

import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.AcademicYearStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AcademicYear entity.
 */
@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID>, JpaSpecificationExecutor<AcademicYear> {

    Optional<AcademicYear> findByName(String name);

    Optional<AcademicYear> findByStatus(AcademicYearStatus status);

    @Query("SELECT ay FROM AcademicYear ay WHERE ay.status = :status ORDER BY ay.startDate DESC")
    List<AcademicYear> findByStatusOrderByStartDateDesc(@Param("status") AcademicYearStatus status);

    boolean existsByName(String name);

    boolean existsByStatus(AcademicYearStatus status);
}
