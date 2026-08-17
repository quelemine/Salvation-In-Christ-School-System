package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for currency operations.
 */
@Repository
public interface CurrencyRepository extends JpaRepository<Currency, UUID> {

    @Query("SELECT c FROM Currency c WHERE c.code = :code")
    Optional<Currency> findByCode(@Param("code") String code);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Currency c WHERE c.code = :code")
    boolean existsByCode(@Param("code") String code);
}
