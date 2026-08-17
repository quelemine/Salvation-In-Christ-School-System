package com.sicmss.grades.repository;

import com.sicmss.grades.entity.GradingScale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for grading scale operations.
 */
@Repository
public interface GradingScaleRepository extends JpaRepository<GradingScale, UUID> {

    @Query("SELECT gs FROM GradingScale gs WHERE gs.isActive = true")
    List<GradingScale> findByIsActiveTrue();

    @Query("SELECT gs FROM GradingScale gs WHERE gs.isActive = true AND :percentage >= gs.minimumPercentage AND :percentage <= gs.maximumPercentage")
    Optional<GradingScale> findByPercentage(@Param("percentage") BigDecimal percentage);

    @Query("SELECT gs FROM GradingScale gs WHERE gs.isActive = true ORDER BY gs.minimumPercentage DESC")
    List<GradingScale> findAllActiveOrderByPercentageDesc();
}
