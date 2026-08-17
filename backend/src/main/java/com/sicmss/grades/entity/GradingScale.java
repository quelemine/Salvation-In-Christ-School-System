package com.sicmss.grades.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

/**
 * Entity for grading scales.
 */
@Entity
@Table(name = "grading_scales", indexes = {
    @Index(name = "idx_grading_scales_name", columnList = "name"),
    @Index(name = "idx_grading_scales_grade_letter", columnList = "grade_letter")
})
@SQLDelete(sql = "UPDATE grading_scales SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class GradingScale extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "minimum_percentage", nullable = false)
    private BigDecimal minimumPercentage;

    @Column(name = "maximum_percentage", nullable = false)
    private BigDecimal maximumPercentage;

    @Column(name = "grade_letter", nullable = false, length = 5)
    private String gradeLetter;

    @Column(name = "grade_point")
    private BigDecimal gradePoint;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_passing", nullable = false)
    private Boolean isPassing = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Constructors
    public GradingScale() {}

    public GradingScale(String name, BigDecimal minimumPercentage, BigDecimal maximumPercentage, String gradeLetter) {
        this.name = name;
        this.minimumPercentage = minimumPercentage;
        this.maximumPercentage = maximumPercentage;
        this.gradeLetter = gradeLetter;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMinimumPercentage() {
        return minimumPercentage;
    }

    public void setMinimumPercentage(BigDecimal minimumPercentage) {
        this.minimumPercentage = minimumPercentage;
    }

    public BigDecimal getMaximumPercentage() {
        return maximumPercentage;
    }

    public void setMaximumPercentage(BigDecimal maximumPercentage) {
        this.maximumPercentage = maximumPercentage;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public BigDecimal getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(BigDecimal gradePoint) {
        this.gradePoint = gradePoint;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsPassing() {
        return isPassing;
    }

    public void setIsPassing(Boolean isPassing) {
        this.isPassing = isPassing;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
