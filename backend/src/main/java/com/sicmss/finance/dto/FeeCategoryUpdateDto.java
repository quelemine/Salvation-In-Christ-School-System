package com.sicmss.finance.dto;

import com.sicmss.finance.entity.FeeCategoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating an existing fee category
 */
public class FeeCategoryUpdateDto {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    private String description;

    private FeeCategoryStatus status;

    // Getters and Setters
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
