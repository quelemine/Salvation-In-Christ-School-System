package com.sicmss.finance.repository;

import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for exchange rate operations.
 */
@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, UUID> {

    @Query("SELECT er FROM ExchangeRate er JOIN er.baseCurrency bc JOIN er.targetCurrency tc WHERE bc = :baseCurrency AND tc = :targetCurrency AND er.effectiveDate <= :effectiveDate AND er.isActive = true ORDER BY er.effectiveDate DESC")
    Optional<ExchangeRate> findByBaseCurrencyAndTargetCurrencyAndEffectiveDateLessThanEqualAndIsActiveTrue(
            @Param("baseCurrency") Currency baseCurrency, 
            @Param("targetCurrency") Currency targetCurrency, 
            @Param("effectiveDate") LocalDate effectiveDate);

    @Query("SELECT er FROM ExchangeRate er JOIN er.baseCurrency bc JOIN er.targetCurrency tc WHERE bc = :baseCurrency AND tc = :targetCurrency AND er.effectiveDate <= :effectiveDate AND er.isActive = true ORDER BY er.effectiveDate DESC")
    List<ExchangeRate> findLatestExchangeRate(@Param("baseCurrency") Currency baseCurrency, 
                                               @Param("targetCurrency") Currency targetCurrency,
                                               @Param("effectiveDate") LocalDate effectiveDate);

    @Query("SELECT er FROM ExchangeRate er JOIN er.baseCurrency bc JOIN er.targetCurrency tc WHERE bc = :baseCurrency AND tc = :targetCurrency")
    List<ExchangeRate> findByBaseCurrencyAndTargetCurrency(@Param("baseCurrency") Currency baseCurrency, @Param("targetCurrency") Currency targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.effectiveDate = :effectiveDate")
    List<ExchangeRate> findByEffectiveDate(@Param("effectiveDate") LocalDate effectiveDate);
}
