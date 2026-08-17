package com.sicmss.school.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;

/**
 * Department entity representing school departments.
 * Departments include: Nursery, Kindergarten, Primary, Junior Secondary.
 */
@Entity
@Table(name = "departments", indexes = {
    @Index(name = "idx_departments_name", columnList = "name"),
    @Index(name = "idx_departments_code", columnList = "code"),
    @Index(name = "idx_departments_status", columnList = "status")
})
public class Department extends BaseEntity {

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DepartmentStatus status = DepartmentStatus.ACTIVE;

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
