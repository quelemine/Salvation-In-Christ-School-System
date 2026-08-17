package com.sicmss.finance.repository;

import com.sicmss.finance.entity.MobileMoneyProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Mobile Money provider operations.
 */
@Repository
public interface MobileMoneyProviderRepository extends JpaRepository<MobileMoneyProvider, UUID> {

    @Query("SELECT mmp FROM MobileMoneyProvider mmp WHERE mmp.code = :code")
    Optional<MobileMoneyProvider> findByCode(@Param("code") String code);

    @Query("SELECT mmp FROM MobileMoneyProvider mmp WHERE mmp.isActive = true")
    List<MobileMoneyProvider> findByIsActiveTrue();

    @Query("SELECT CASE WHEN COUNT(mmp) > 0 THEN true ELSE false END FROM MobileMoneyProvider mmp WHERE mmp.code = :code")
    boolean existsByCode(@Param("code") String code);
}
