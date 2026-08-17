package com.sicmss.finance.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

/**
 * Entity for payment method configuration.
 */
@Entity
@Table(name = "payment_method_configurations", indexes = {
    @Index(name = "idx_payment_method_config_method", columnList = "payment_method"),
    @Index(name = "idx_payment_method_config_enabled", columnList = "is_enabled")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_payment_method_config_method", columnNames = {"payment_method"})
})
@SQLDelete(sql = "UPDATE payment_method_configurations SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class PaymentMethodConfiguration extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, unique = true)
    private PaymentMethod paymentMethod;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "requires_reference", nullable = false)
    private Boolean requiresReference = false;

    @Column(name = "minimum_amount", precision = 19, scale = 4)
    private BigDecimal minimumAmount;

    @Column(name = "maximum_amount", precision = 19, scale = 4)
    private BigDecimal maximumAmount;

    @Column(name = "processing_fee_percentage", precision = 5, scale = 2)
    private BigDecimal processingFeePercentage;

    @Column(name = "fixed_processing_fee", precision = 19, scale = 4)
    private BigDecimal fixedProcessingFee;

    @Column(name = "configuration_data", columnDefinition = "TEXT")
    private String configurationData;

    // Getters and Setters
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getRequiresReference() {
        return requiresReference;
    }

    public void setRequiresReference(Boolean requiresReference) {
        this.requiresReference = requiresReference;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public BigDecimal getMaximumAmount() {
        return maximumAmount;
    }

    public void setMaximumAmount(BigDecimal maximumAmount) {
        this.maximumAmount = maximumAmount;
    }

    public BigDecimal getProcessingFeePercentage() {
        return processingFeePercentage;
    }

    public void setProcessingFeePercentage(BigDecimal processingFeePercentage) {
        this.processingFeePercentage = processingFeePercentage;
    }

    public BigDecimal getFixedProcessingFee() {
        return fixedProcessingFee;
    }

    public void setFixedProcessingFee(BigDecimal fixedProcessingFee) {
        this.fixedProcessingFee = fixedProcessingFee;
    }

    public String getConfigurationData() {
        return configurationData;
    }

    public void setConfigurationData(String configurationData) {
        this.configurationData = configurationData;
    }
}
