package com.sicmss.finance.dto;

import com.sicmss.finance.entity.FeeStructureStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for updating an existing FeeStructure.
 */
public class FeeStructureUpdateDto {

    @NotBlank(message = "Fee name is required")
    private String feeName;

    private String description;

    private UUID feeCategoryId;

    private String term;

    private String department;

    private LocalDate dueDate;

    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private UUID currencyId;

    private FeeStructureStatus status;

    // Getters and Setters
    public String getFeeName() { return feeName; }
    public void setFeeName(String feeName) { this.feeName = feeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public UUID getFeeCategoryId() { return feeCategoryId; }
    public void setFeeCategoryId(UUID feeCategoryId) { this.feeCategoryId = feeCategoryId; }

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
