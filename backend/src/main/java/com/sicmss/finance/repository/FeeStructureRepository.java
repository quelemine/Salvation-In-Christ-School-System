package com.sicmss.finance.repository;

import com.sicmss.finance.entity.FeeStructure;
import com.sicmss.finance.entity.FeeStructureStatus;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for FeeStructure entity.
 */
@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, UUID> {

    @Query("SELECT f FROM FeeStructure f JOIN f.academicYear ay WHERE ay = :academicYear")
    List<FeeStructure> findByAcademicYear(@Param("academicYear") AcademicYear academicYear);

    @Query("SELECT f FROM FeeStructure f JOIN f.schoolClass sc WHERE sc = :schoolClass")
    List<FeeStructure> findBySchoolClass(@Param("schoolClass") SchoolClass schoolClass);

    @Query("SELECT f FROM FeeStructure f JOIN f.academicYear ay JOIN f.schoolClass sc WHERE ay = :academicYear AND sc = :schoolClass AND f.feeName = :feeName")
    Optional<FeeStructure> findByAcademicYearAndSchoolClassAndFeeName(
        @Param("academicYear") AcademicYear academicYear,
        @Param("schoolClass") SchoolClass schoolClass,
        @Param("feeName") String feeName
    );

    @Query("SELECT f FROM FeeStructure f WHERE f.status = :status")
    List<FeeStructure> findByStatus(@Param("status") FeeStructureStatus status);

    @Query("SELECT f FROM FeeStructure f JOIN f.academicYear ay JOIN f.schoolClass sc WHERE ay = :academicYear AND sc = :schoolClass AND f.status = :status")
    List<FeeStructure> findByAcademicYearAndSchoolClassAndStatus(
        @Param("academicYear") AcademicYear academicYear,
        @Param("schoolClass") SchoolClass schoolClass,
        @Param("status") FeeStructureStatus status
    );
}
