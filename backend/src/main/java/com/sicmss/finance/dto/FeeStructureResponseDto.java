package com.sicmss.finance.dto;

import com.sicmss.finance.entity.FeeStructureStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for FeeStructure response.
 */
public class FeeStructureResponseDto {

    private UUID id;
    private UUID academicYearId;
    private String academicYearName;
    private UUID classId;
    private String className;
    private UUID feeCategoryId;
    private String feeCategoryName;
    private String feeName;
    private String description;
    private String term;
    private String department;
    private java.time.LocalDate dueDate;
    private BigDecimal amount;
    private UUID currencyId;
    private String currencyCode;
    private String currencySymbol;
    private FeeStructureStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(UUID academicYearId) { this.academicYearId = academicYearId; }

    public String getAcademicYearName() { return academicYearName; }
    public void setAcademicYearName(String academicYearName) { this.academicYearName = academicYearName; }

    public UUID getClassId() { return classId; }
    public void setClassId(UUID classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public UUID getFeeCategoryId() { return feeCategoryId; }
    public void setFeeCategoryId(UUID feeCategoryId) { this.feeCategoryId = feeCategoryId; }

    public String getFeeCategoryName() { return feeCategoryName; }
    public void setFeeCategoryName(String feeCategoryName) { this.feeCategoryName = feeCategoryName; }

    public String getFeeName() { return feeName; }
    public void setFeeName(String feeName) { this.feeName = feeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public java.time.LocalDate getDueDate() { return dueDate; }
    public void setDueDate(java.time.LocalDate dueDate) { this.dueDate = dueDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public UUID getCurrencyId() { return currencyId; }
    public void setCurrencyId(UUID currencyId) { this.currencyId = currencyId; }

    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }

    public FeeStructureStatus getStatus() { return status; }
    public void setStatus(FeeStructureStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
