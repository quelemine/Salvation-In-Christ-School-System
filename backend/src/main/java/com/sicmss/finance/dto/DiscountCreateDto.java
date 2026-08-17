package com.sicmss.finance.dto;

import com.sicmss.finance.entity.DiscountType;
import com.sicmss.finance.entity.DiscountStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for creating discounts.
 */
public class DiscountCreateDto {

    private UUID studentId;
    private UUID studentFeeId;
    private UUID currencyId;
    @NotNull
    private DiscountType discountType;
    @NotNull
    private BigDecimal amount;
    private BigDecimal percentage;
    private String reason;
    private DiscountStatus status = DiscountStatus.PENDING;
    private UUID createdById;

    // Getters and Setters
    public UUID getStudentId() {
        return studentId;
    }

    public void setStudentId(UUID studentId) {
        this.studentId = studentId;
    }

    public UUID getStudentFeeId() {
        return studentFeeId;
    }

    public void setStudentFeeId(UUID studentFeeId) {
        this.studentFeeId = studentFeeId;
    }

    public UUID getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(UUID currencyId) {
        this.currencyId = currencyId;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public DiscountStatus getStatus() {
        return status;
    }

    public void setStatus(DiscountStatus status) {
        this.status = status;
    }

    public String getCreatedById() {
        return createdById != null ? createdById.toString() : null;
    }

    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }
}
