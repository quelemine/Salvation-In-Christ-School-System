package com.sicmss.finance.entity;

import com.sicmss.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;

/**
 * Entity for cheque payments.
 */
@Entity
@Table(name = "cheques", indexes = {
    @Index(name = "idx_cheques_payment", columnList = "payment_id"),
    @Index(name = "idx_cheques_cheque_number", columnList = "cheque_number"),
    @Index(name = "idx_cheques_status", columnList = "status")
})
@SQLDelete(sql = "UPDATE cheques SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class Cheque extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "cheque_number", length = 50)
    private String chequeNumber;

    @Column(name = "account_holder", length = 100)
    private String accountHolder;

    @Column(name = "cheque_date")
    private LocalDate chequeDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ChequeStatus status = ChequeStatus.PENDING;

    @Column(name = "cleared_date")
    private LocalDate clearedDate;

    @Column(name = "bounced_reason", columnDefinition = "TEXT")
    private String bouncedReason;

    // Getters and Setters
    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getChequeNumber() {
        return chequeNumber;
    }

    public void setChequeNumber(String chequeNumber) {
        this.chequeNumber = chequeNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public LocalDate getChequeDate() {
        return chequeDate;
    }

    public void setChequeDate(LocalDate chequeDate) {
        this.chequeDate = chequeDate;
    }

    public ChequeStatus getStatus() {
        return status;
    }

    public void setStatus(ChequeStatus status) {
        this.status = status;
    }

    public LocalDate getClearedDate() {
        return clearedDate;
    }

    public void setClearedDate(LocalDate clearedDate) {
        this.clearedDate = clearedDate;
    }

    public String getBouncedReason() {
        return bouncedReason;
    }

    public void setBouncedReason(String bouncedReason) {
        this.bouncedReason = bouncedReason;
    }
}
