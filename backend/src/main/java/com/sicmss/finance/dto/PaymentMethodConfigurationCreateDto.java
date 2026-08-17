package com.sicmss.finance.dto;

import com.sicmss.finance.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO for creating/updating payment method configuration.
 */
public class PaymentMethodConfigurationCreateDto {

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private Boolean isEnabled = true;

    private String displayName;

    private String description;

    private Boolean requiresReference = false;

    private BigDecimal minimumAmount;

    private BigDecimal maximumAmount;

    private BigDecimal processingFeePercentage;

    private BigDecimal fixedProcessingFee;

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
