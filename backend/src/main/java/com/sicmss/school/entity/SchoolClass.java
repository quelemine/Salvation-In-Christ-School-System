package com.sicmss.school.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;

/**
 * SchoolClass entity representing classes within departments.
 * Classes include: Nursery 1, Nursery 2, ABC, K-1, K-2, Grade 1-9.
 */
@Entity
@Table(name = "school_classes", indexes = {
    @Index(name = "idx_school_classes_name", columnList = "name"),
    @Index(name = "idx_school_classes_department_id", columnList = "department_id"),
    @Index(name = "idx_school_classes_status", columnList = "status")
})
public class SchoolClass extends BaseEntity {

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ClassStatus status = ClassStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(name = "capacity")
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

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
