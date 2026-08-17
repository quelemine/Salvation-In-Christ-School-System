package com.sicmss.finance.dto;

import com.sicmss.finance.entity.WaiverStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for creating waivers.
 */
public class WaiverCreateDto {

    private UUID studentId;
    private UUID studentFeeId;
    private UUID currencyId;
    @NotNull
    private BigDecimal amount;
    private String reason;
    private WaiverStatus status = WaiverStatus.PENDING;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public WaiverStatus getStatus() {
        return status;
    }

    public void setStatus(WaiverStatus status) {
        this.status = status;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }
}
