package com.sicmss.finance.entity;

import com.sicmss.common.entity.BaseEntity;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.SchoolClass;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * FeeStructure entity representing fee structures for classes in academic years.
 */
@Entity
@Table(name = "fee_structures", indexes = {
    @Index(name = "idx_fee_structures_academic_year", columnList = "academic_year_id"),
    @Index(name = "idx_fee_structures_class", columnList = "class_id"),
    @Index(name = "idx_fee_structures_category", columnList = "fee_category_id"),
    @Index(name = "idx_fee_structures_currency", columnList = "currency_id"),
    @Index(name = "idx_fee_structures_status", columnList = "status")
})
@SQLDelete(sql = "UPDATE fee_structures SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class FeeStructure extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_category_id")
    private FeeCategory feeCategory;

    @Column(name = "fee_name", nullable = false, length = 100)
    private String feeName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "term", length = 50)
    private String term;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FeeStructureStatus status = FeeStructureStatus.ACTIVE;

    // Getters and Setters
    public AcademicYear getAcademicYear() { return academicYear; }
    public void setAcademicYear(AcademicYear academicYear) { this.academicYear = academicYear; }

    public SchoolClass getSchoolClass() { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }

    public FeeCategory getFeeCategory() { return feeCategory; }
    public void setFeeCategory(FeeCategory feeCategory) { this.feeCategory = feeCategory; }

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

    public Currency getCurrency() { return currency; }
    public void setCurrency(Currency currency) { this.currency = currency; }

    public FeeStructureStatus getStatus() { return status; }
    public void setStatus(FeeStructureStatus status) { this.status = status; }
}
