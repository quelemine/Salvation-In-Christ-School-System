package com.sicmss.finance.dto;

import com.sicmss.finance.entity.FeeCategoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating a new fee category
 */
public class FeeCategoryCreateDto {

    @NotBlank(message = "Code is required")
    @Size(max = 50, message = "Code must not exceed 50 characters")
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    private String description;

    @NotNull(message = "Status is required")
    private FeeCategoryStatus status = FeeCategoryStatus.ACTIVE;

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public FeeCategoryStatus getStatus() {
        return status;
    }

    public void setStatus(FeeCategoryStatus status) {
        this.status = status;
    }
}
