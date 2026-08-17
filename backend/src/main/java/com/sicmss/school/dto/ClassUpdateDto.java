package com.sicmss.school.dto;

import com.sicmss.school.entity.ClassStatus;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * DTO for updating a class.
 */
public class ClassUpdateDto {

    @Size(max = 50, message = "Class name must not exceed 50 characters")
    private String name;

    @Size(max = 20, message = "Class code must not exceed 20 characters")
    private String code;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private ClassStatus status;

    private UUID departmentId;

    private Integer capacity;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ClassStatus getStatus() { return status; }
    public void setStatus(ClassStatus status) { this.status = status; }

    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
