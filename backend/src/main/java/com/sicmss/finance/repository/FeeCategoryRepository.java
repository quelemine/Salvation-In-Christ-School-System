package com.sicmss.finance.repository;

import com.sicmss.finance.entity.FeeCategory;
import com.sicmss.finance.entity.FeeCategoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for fee category operations
 */
@Repository
public interface FeeCategoryRepository extends JpaRepository<FeeCategory, UUID> {

    Optional<FeeCategory> findByCode(String code);

    boolean existsByCode(String code);

    List<FeeCategory> findByStatus(FeeCategoryStatus status);

    Page<FeeCategory> findByStatus(FeeCategoryStatus status, Pageable pageable);

    @Query("SELECT fc FROM FeeCategory fc WHERE " +
           "(:name IS NULL OR LOWER(fc.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:status IS NULL OR fc.status = :status)")
    Page<FeeCategory> searchFeeCategories(@Param("name") String name, 
                                          @Param("status") FeeCategoryStatus status, 
                                          Pageable pageable);
}
