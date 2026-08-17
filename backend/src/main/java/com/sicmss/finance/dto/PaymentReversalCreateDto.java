package com.sicmss.finance.dto;

import com.sicmss.finance.entity.ReversalStatus;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for creating payment reversals.
 */
public class PaymentReversalCreateDto {

    @NotNull
    private String paymentId;
    @NotNull
    private String reversalReason;
    private ReversalStatus status = ReversalStatus.PENDING;
    private String requestedById;

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getReversalReason() {
        return reversalReason;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public ReversalStatus getStatus() {
        return status;
    }

    public void setStatus(ReversalStatus status) {
        this.status = status;
    }

    public String getRequestedById() {
        return requestedById;
    }

    public void setRequestedById(String requestedById) {
        this.requestedById = requestedById;
    }
}
