package com.sicmss.finance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for creating exchange rates.
 */
public class ExchangeRateCreateDto {

    @NotNull(message = "Base currency ID is required")
    private UUID baseCurrencyId;

    @NotNull(message = "Target currency ID is required")
    private UUID targetCurrencyId;

    @NotNull(message = "Rate is required")
    @Positive(message = "Rate must be positive")
    private BigDecimal rate;

    @NotNull
    private LocalDate effectiveDate;

    private Boolean isActive = true;

    // Getters and Setters
    public UUID getBaseCurrencyId() {
        return baseCurrencyId;
    }

    public void setBaseCurrencyId(UUID baseCurrencyId) {
        this.baseCurrencyId = baseCurrencyId;
    }

    public UUID getTargetCurrencyId() {
        return targetCurrencyId;
    }

    public void setTargetCurrencyId(UUID targetCurrencyId) {
        this.targetCurrencyId = targetCurrencyId;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
