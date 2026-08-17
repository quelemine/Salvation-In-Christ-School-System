package com.sicmss.finance.dto;

import java.util.List;

/**
 * DTO for Finance Dashboard statistics.
 */
public class FinanceDashboardDto {

    private Double totalExpectedFees;
    private Double totalCollected;
    private Double outstandingBalance;
    private Integer totalStudentsWithFees;
    private Integer paidStudents;
    private Integer partialStudents;
    private Integer unpaidStudents;
    private List<RecentPaymentDto> recentPayments;

    // Getters and Setters
    public Double getTotalExpectedFees() { return totalExpectedFees; }
    public void setTotalExpectedFees(Double totalExpectedFees) { this.totalExpectedFees = totalExpectedFees; }

    public Double getTotalCollected() { return totalCollected; }
    public void setTotalCollected(Double totalCollected) { this.totalCollected = totalCollected; }

    public Double getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(Double outstandingBalance) { this.outstandingBalance = outstandingBalance; }

    public Integer getTotalStudentsWithFees() { return totalStudentsWithFees; }
    public void setTotalStudentsWithFees(Integer totalStudentsWithFees) { this.totalStudentsWithFees = totalStudentsWithFees; }

    public Integer getPaidStudents() { return paidStudents; }
    public void setPaidStudents(Integer paidStudents) { this.paidStudents = paidStudents; }

    public Integer getPartialStudents() { return partialStudents; }
    public void setPartialStudents(Integer partialStudents) { this.partialStudents = partialStudents; }

    public Integer getUnpaidStudents() { return unpaidStudents; }
    public void setUnpaidStudents(Integer unpaidStudents) { this.unpaidStudents = unpaidStudents; }

    public List<RecentPaymentDto> getRecentPayments() { return recentPayments; }
    public void setRecentPayments(List<RecentPaymentDto> recentPayments) { this.recentPayments = recentPayments; }

    public static class RecentPaymentDto {
        private String studentName;
        private String studentIdNumber;
        private Double amount;
        private String paymentDate;
        private String paymentMethod;

        public RecentPaymentDto(String studentName, String studentIdNumber, Double amount, String paymentDate, String paymentMethod) {
            this.studentName = studentName;
            this.studentIdNumber = studentIdNumber;
            this.amount = amount;
            this.paymentDate = paymentDate;
            this.paymentMethod = paymentMethod;
        }

        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }

        public String getStudentIdNumber() { return studentIdNumber; }
        public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }

        public String getPaymentDate() { return paymentDate; }
        public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    }
}
