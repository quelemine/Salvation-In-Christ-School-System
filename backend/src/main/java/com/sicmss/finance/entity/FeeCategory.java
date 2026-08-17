package com.sicmss.finance.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

/**
 * Entity for fee categories (e.g., Tuition, Registration, Examination, etc.)
 */
@Entity
@Table(name = "fee_categories", indexes = {
    @Index(name = "idx_fee_categories_code", columnList = "code"),
    @Index(name = "idx_fee_categories_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_fee_categories_code", columnNames = {"code"})
})
@SQLDelete(sql = "UPDATE fee_categories SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class FeeCategory extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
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
