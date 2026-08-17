package com.sicmss.finance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for creating a new StudentFee.
 */
public class StudentFeeCreateDto {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Fee structure ID is required")
    private UUID feeStructureId;

    @NotNull(message = "Total amount is required")
    @Positive(message = "Total amount must be positive")
    private BigDecimal totalAmount;

    @NotNull(message = "Currency is required")
    private UUID currencyId;

    // Getters and Setters
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public UUID getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(UUID feeStructureId) { this.feeStructureId = feeStructureId; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public UUID getCurrencyId() { return currencyId; }
    public void setCurrencyId(UUID currencyId) { this.currencyId = currencyId; }
}
