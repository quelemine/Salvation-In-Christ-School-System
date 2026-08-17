package com.sicmss.school.dto;

import com.sicmss.school.entity.DepartmentStatus;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating a department.
 */
public class DepartmentUpdateDto {

    @Size(max = 100, message = "Department name must not exceed 100 characters")
    private String name;

    @Size(max = 10, message = "Department code must not exceed 10 characters")
    private String code;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private DepartmentStatus status;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public DepartmentStatus getStatus() { return status; }
    public void setStatus(DepartmentStatus status) { this.status = status; }
}
