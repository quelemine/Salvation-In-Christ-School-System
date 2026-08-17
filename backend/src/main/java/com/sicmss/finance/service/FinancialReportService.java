package com.sicmss.finance.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Invoice;
import com.sicmss.finance.entity.InvoiceStatus;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.InvoiceRepository;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for financial reports.
 */
@Service
public class FinancialReportService {

    private static final Logger log = LoggerFactory.getLogger(FinancialReportService.class);

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;
    private final CurrencyRepository currencyRepository;

    public FinancialReportService(PaymentRepository paymentRepository,
                                 InvoiceRepository invoiceRepository,
                                 StudentFeeRepository studentFeeRepository,
                                 StudentRepository studentRepository,
                                 CurrencyRepository currencyRepository) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.studentRepository = studentRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Daily collection report.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public DailyCollectionReport getDailyCollectionReport(LocalDate date) {
        log.info("Generating daily collection report for date: {}", date);

        List<Payment> payments = paymentRepository.findByDate(date);
        
        BigDecimal usdTotal = BigDecimal.ZERO;
        BigDecimal lrdTotal = BigDecimal.ZERO;
        int transactionCount = payments.size();

        for (Payment payment : payments) {
            if (payment.getCurrency() != null) {
                if ("USD".equals(payment.getCurrency().getCode())) {
                    usdTotal = usdTotal.add(payment.getAmount());
                } else if ("LRD".equals(payment.getCurrency().getCode())) {
                    lrdTotal = lrdTotal.add(payment.getAmount());
                }
            }
        }

        return new DailyCollectionReport(date, usdTotal, lrdTotal, transactionCount);
    }

    /**
     * Outstanding fees report.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public OutstandingFeesReport getOutstandingFeesReport() {
        log.info("Generating outstanding fees report");

        List<StudentFee> allFees = studentFeeRepository.findAll();
        
        BigDecimal usdOutstanding = BigDecimal.ZERO;
        BigDecimal lrdOutstanding = BigDecimal.ZERO;
        int outstandingCount = 0;

        for (StudentFee fee : allFees) {
            if (fee.getBalanceAmount() != null && fee.getBalanceAmount().compareTo(BigDecimal.ZERO) > 0) {
                outstandingCount++;
                if (fee.getCurrency() != null) {
                    if ("USD".equals(fee.getCurrency().getCode())) {
                        usdOutstanding = usdOutstanding.add(fee.getBalanceAmount());
                    } else if ("LRD".equals(fee.getCurrency().getCode())) {
                        lrdOutstanding = lrdOutstanding.add(fee.getBalanceAmount());
                    }
                }
            }
        }

        return new OutstandingFeesReport(usdOutstanding, lrdOutstanding, outstandingCount);
    }

    /**
     * Payment report for date range.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public PaymentReport getPaymentReport(LocalDate startDate, LocalDate endDate) {
        log.info("Generating payment report from {} to {}", startDate, endDate);

        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        BigDecimal usdTotal = BigDecimal.ZERO;
        BigDecimal lrdTotal = BigDecimal.ZERO;
        List<PaymentMethodSummary> methodSummaries = new ArrayList<>();

        for (Payment payment : payments) {
            if (payment.getCurrency() != null) {
                if ("USD".equals(payment.getCurrency().getCode())) {
                    usdTotal = usdTotal.add(payment.getAmount());
                } else if ("LRD".equals(payment.getCurrency().getCode())) {
                    lrdTotal = lrdTotal.add(payment.getAmount());
                }
            }

            // Group by payment method
            PaymentMethodSummary existing = methodSummaries.stream()
                    .filter(m -> m.getPaymentMethod() == payment.getPaymentMethod())
                    .findFirst()
                    .orElse(null);
            
            if (existing == null) {
                existing = new PaymentMethodSummary(payment.getPaymentMethod(), payment.getAmount(), 1);
                methodSummaries.add(existing);
            } else {
                existing.setTotalAmount(existing.getTotalAmount().add(payment.getAmount()));
                existing.setTransactionCount(existing.getTransactionCount() + 1);
            }
        }

        return new PaymentReport(startDate, endDate, usdTotal, lrdTotal, payments.size(), methodSummaries);
    }

    /**
     * Revenue summary report.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public RevenueSummaryReport getRevenueSummaryReport(LocalDate startDate, LocalDate endDate) {
        log.info("Generating revenue summary report from {} to {}", startDate, endDate);

        // Get payments in date range
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        BigDecimal usdRevenue = BigDecimal.ZERO;
        BigDecimal lrdRevenue = BigDecimal.ZERO;

        for (Payment payment : payments) {
            if (payment.getCurrency() != null) {
                if ("USD".equals(payment.getCurrency().getCode())) {
                    usdRevenue = usdRevenue.add(payment.getAmount());
                } else if ("LRD".equals(payment.getCurrency().getCode())) {
                    lrdRevenue = lrdRevenue.add(payment.getAmount());
                }
            }
        }

        // Get invoices issued in date range
        List<Invoice> invoices = invoiceRepository.findAll().stream()
                .filter(i -> i.getInvoiceDate() != null && 
                          !i.getInvoiceDate().isBefore(startDate) && 
                          !i.getInvoiceDate().isAfter(endDate))
                .collect(Collectors.toList());

        BigDecimal usdInvoiced = BigDecimal.ZERO;
        BigDecimal lrdInvoiced = BigDecimal.ZERO;

        for (Invoice invoice : invoices) {
            if (invoice.getCurrency() != null) {
                if ("USD".equals(invoice.getCurrency().getCode())) {
                    usdInvoiced = usdInvoiced.add(invoice.getNetAmount());
                } else if ("LRD".equals(invoice.getCurrency().getCode())) {
                    lrdInvoiced = lrdInvoiced.add(invoice.getNetAmount());
                }
            }
        }

        return new RevenueSummaryReport(startDate, endDate, usdRevenue, lrdRevenue, usdInvoiced, lrdInvoiced);
    }

    // Inner classes for report DTOs
    public static class DailyCollectionReport {
        public final LocalDate date;
        public final BigDecimal usdTotal;
        public final BigDecimal lrdTotal;
        public final int transactionCount;

        public DailyCollectionReport(LocalDate date, BigDecimal usdTotal, BigDecimal lrdTotal, int transactionCount) {
            this.date = date;
            this.usdTotal = usdTotal;
            this.lrdTotal = lrdTotal;
            this.transactionCount = transactionCount;
        }
    }

    public static class OutstandingFeesReport {
        public final BigDecimal usdOutstanding;
        public final BigDecimal lrdOutstanding;
        public final int outstandingCount;

        public OutstandingFeesReport(BigDecimal usdOutstanding, BigDecimal lrdOutstanding, int outstandingCount) {
            this.usdOutstanding = usdOutstanding;
            this.lrdOutstanding = lrdOutstanding;
            this.outstandingCount = outstandingCount;
        }
    }

    public static class PaymentReport {
        public final LocalDate startDate;
        public final LocalDate endDate;
        public final BigDecimal usdTotal;
        public final BigDecimal lrdTotal;
        public final int totalTransactions;
        public final List<PaymentMethodSummary> methodSummaries;

        public PaymentReport(LocalDate startDate, LocalDate endDate, BigDecimal usdTotal, BigDecimal lrdTotal, 
                           int totalTransactions, List<PaymentMethodSummary> methodSummaries) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.usdTotal = usdTotal;
            this.lrdTotal = lrdTotal;
            this.totalTransactions = totalTransactions;
            this.methodSummaries = methodSummaries;
        }
    }

    public static class PaymentMethodSummary {
        private com.sicmss.finance.entity.PaymentMethod paymentMethod;
        private BigDecimal totalAmount;
        private int transactionCount;

        public PaymentMethodSummary(com.sicmss.finance.entity.PaymentMethod paymentMethod, BigDecimal totalAmount, int transactionCount) {
            this.paymentMethod = paymentMethod;
            this.totalAmount = totalAmount;
            this.transactionCount = transactionCount;
        }

        public com.sicmss.finance.entity.PaymentMethod getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(com.sicmss.finance.entity.PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        public int getTransactionCount() {
            return transactionCount;
        }

        public void setTransactionCount(int transactionCount) {
            this.transactionCount = transactionCount;
        }
    }

    public static class RevenueSummaryReport {
        public final LocalDate startDate;
        public final LocalDate endDate;
        public final BigDecimal usdRevenue;
        public final BigDecimal lrdRevenue;
        public final BigDecimal usdInvoiced;
        public final BigDecimal lrdInvoiced;

        public RevenueSummaryReport(LocalDate startDate, LocalDate endDate, BigDecimal usdRevenue, BigDecimal lrdRevenue,
                                  BigDecimal usdInvoiced, BigDecimal lrdInvoiced) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.usdRevenue = usdRevenue;
            this.lrdRevenue = lrdRevenue;
            this.usdInvoiced = usdInvoiced;
            this.lrdInvoiced = lrdInvoiced;
        }
    }
}
