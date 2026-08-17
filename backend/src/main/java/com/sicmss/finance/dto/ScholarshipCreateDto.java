package com.sicmss.finance.dto;

import com.sicmss.finance.entity.DiscountType;
import com.sicmss.finance.entity.ScholarshipStatus;
import com.sicmss.finance.entity.ScholarshipType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for creating scholarships.
 */
public class ScholarshipCreateDto {

    @NotNull
    private String name;
    @NotNull
    private UUID studentId;
    private UUID currencyId;
    @NotNull
    private ScholarshipType scholarshipType;
    @NotNull
    private DiscountType valueType;
    private BigDecimal amount;
    private BigDecimal percentage;
    @NotNull
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private ScholarshipStatus status = ScholarshipStatus.PENDING;
    private UUID createdById;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public void setStudentId(UUID studentId) {
        this.studentId = studentId;
    }

    public UUID getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(UUID currencyId) {
        this.currencyId = currencyId;
    }

    public ScholarshipType getScholarshipType() {
        return scholarshipType;
    }

    public void setScholarshipType(ScholarshipType scholarshipType) {
        this.scholarshipType = scholarshipType;
    }

    public DiscountType getValueType() {
        return valueType;
    }

    public void setValueType(DiscountType valueType) {
        this.valueType = valueType;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ScholarshipStatus getStatus() {
        return status;
    }

    public void setStatus(ScholarshipStatus status) {
        this.status = status;
    }

    public String getCreatedById() {
        return createdById != null ? createdById.toString() : null;
    }

    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }
}
