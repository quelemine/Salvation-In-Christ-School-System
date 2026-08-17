package com.sicmss.finance.entity;

/**
 * InvoiceStatus enum representing the status of invoices.
 */
public enum InvoiceStatus {
    DRAFT,
    ISSUED,
    PARTIALLY_PAID,
    PAID,
    OVERDUE,
    CANCELLED
}
