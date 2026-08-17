package com.sicmss.finance.dto;

import com.sicmss.finance.entity.FeeStructureStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for creating a new FeeStructure.
 */
public class FeeStructureCreateDto {

    @NotNull(message = "Academic year ID is required")
    private UUID academicYearId;

    @NotNull(message = "Class ID is required")
    private UUID classId;

    private UUID feeCategoryId;

    @NotBlank(message = "Fee name is required")
    @Size(max = 100, message = "Fee name must not exceed 100 characters")
    private String feeName;

    private String description;

    private String term;

    private String department;

    private LocalDate dueDate;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Currency is required")
    private UUID currencyId;

    private FeeStructureStatus status = FeeStructureStatus.ACTIVE;

    // Getters and Setters
    public UUID getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(UUID academicYearId) { this.academicYearId = academicYearId; }

    public UUID getClassId() { return classId; }
    public void setClassId(UUID classId) { this.classId = classId; }

    public UUID getFeeCategoryId() { return feeCategoryId; }
    public void setFeeCategoryId(UUID feeCategoryId) { this.feeCategoryId = feeCategoryId; }

    public String getFeeName() { return feeName; }
    public void setFeeName(String feeName) { this.feeName = feeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public UUID getCurrencyId() { return currencyId; }
    public void setCurrencyId(UUID currencyId) { this.currencyId = currencyId; }

    public FeeStructureStatus getStatus() { return status; }
    public void setStatus(FeeStructureStatus status) { this.status = status; }
}
