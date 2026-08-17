package com.sicmss.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO for creating a new Invoice.
 */
public class InvoiceCreateDto {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    private UUID academicYearId;

    private String term;

    @NotBlank(message = "Invoice number is required")
    private String invoiceNumber;

    private List<InvoiceItemDto> items;

    private BigDecimal discountAmount;

    private BigDecimal scholarshipAmount;

    private BigDecimal waiverAmount;

    @NotNull(message = "Currency is required")
    private UUID currencyId;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private String notes;

    // Getters and Setters
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public UUID getCurrencyId() { return currencyId; }
    public void setCurrencyId(UUID currencyId) { this.currencyId = currencyId; }

    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public UUID getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(UUID academicYearId) { this.academicYearId = academicYearId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public List<InvoiceItemDto> getItems() { return items; }
    public void setItems(List<InvoiceItemDto> items) { this.items = items; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

    public BigDecimal getScholarshipAmount() { return scholarshipAmount; }
    public void setScholarshipAmount(BigDecimal scholarshipAmount) { this.scholarshipAmount = scholarshipAmount; }

    public BigDecimal getWaiverAmount() { return waiverAmount; }
    public void setWaiverAmount(BigDecimal waiverAmount) { this.waiverAmount = waiverAmount; }

    // Inner class for invoice items
    public static class InvoiceItemDto {
        private UUID studentFeeId;
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;

        public UUID getStudentFeeId() { return studentFeeId; }
        public void setStudentFeeId(UUID studentFeeId) { this.studentFeeId = studentFeeId; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    }
}
