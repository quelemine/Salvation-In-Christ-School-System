package com.sicmss.finance.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Discount;
import com.sicmss.finance.entity.Invoice;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.Scholarship;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.finance.entity.Waiver;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.DiscountRepository;
import com.sicmss.finance.repository.InvoiceRepository;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.ScholarshipRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.finance.repository.WaiverRepository;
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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for student financial statements.
 */
@Service
public class StudentFinancialStatementService {

    private static final Logger log = LoggerFactory.getLogger(StudentFinancialStatementService.class);

    private final StudentFeeRepository studentFeeRepository;
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final InvoiceRepository invoiceRepository;
    private final DiscountRepository discountRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final WaiverRepository waiverRepository;
    private final CurrencyRepository currencyRepository;

    public StudentFinancialStatementService(StudentFeeRepository studentFeeRepository,
                                           PaymentRepository paymentRepository,
                                           StudentRepository studentRepository,
                                           InvoiceRepository invoiceRepository,
                                           DiscountRepository discountRepository,
                                           ScholarshipRepository scholarshipRepository,
                                           WaiverRepository waiverRepository,
                                           CurrencyRepository currencyRepository) {
        this.studentFeeRepository = studentFeeRepository;
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.invoiceRepository = invoiceRepository;
        this.discountRepository = discountRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.waiverRepository = waiverRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Get student financial statement.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public StudentFinancialStatement getStudentFinancialStatement(UUID studentId, LocalDate startDate, LocalDate endDate) {
        log.info("Generating financial statement for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        // Get student fees
        List<StudentFee> studentFees = studentFeeRepository.findByStudentId(studentId);

        // Get invoices
        List<Invoice> invoices = invoiceRepository.findAll().stream()
                .filter(i -> i.getStudent().getId().equals(studentId))
                .collect(Collectors.toList());

        // Get payments
        List<Payment> payments = paymentRepository.findByStudent(student);

        // Get discounts
        List<Discount> discounts = discountRepository.findByStudentId(studentId);

        // Get scholarships
        List<Scholarship> scholarships = scholarshipRepository.findByStudentId(studentId);

        // Get waivers
        List<Waiver> waivers = waiverRepository.findByStudentId(studentId);

        // Filter by date range if provided
        if (startDate != null && endDate != null) {
            studentFees = studentFees.stream()
                    .filter(sf -> sf.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1)) && 
                                  sf.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
            invoices = invoices.stream()
                    .filter(i -> i.getInvoiceDate().isAfter(startDate.minusDays(1)) && 
                              i.getInvoiceDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
            payments = payments.stream()
                    .filter(p -> p.getDate().isAfter(startDate.minusDays(1)) && 
                              p.getDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
            discounts = discounts.stream()
                    .filter(d -> d.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1)) && 
                              d.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
            scholarships = scholarships.stream()
                    .filter(s -> s.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1)) && 
                              s.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
            waivers = waivers.stream()
                    .filter(w -> w.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1)) && 
                              w.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        }

        // Build statement entries
        List<StatementEntry> entries = new ArrayList<>();

        // Add fee entries (debits)
        studentFees.forEach(sf -> {
            entries.add(new StatementEntry(
                    sf.getCreatedAt().toLocalDate(),
                    "Fee: " + sf.getFeeStructure().getFeeName(),
                    sf.getTotalAmount(),
                    BigDecimal.ZERO,
                    sf.getCurrency() != null ? sf.getCurrency().getCode() : "USD",
                    sf.getId().toString(),
                    "FEE"
            ));
        });

        // Add invoice entries (debits)
        invoices.forEach(inv -> {
            entries.add(new StatementEntry(
                    inv.getInvoiceDate(),
                    "Invoice: " + inv.getInvoiceNumber(),
                    inv.getNetAmount(),
                    BigDecimal.ZERO,
                    inv.getCurrency() != null ? inv.getCurrency().getCode() : "USD",
                    inv.getId().toString(),
                    "INVOICE"
            ));
        });

        // Add payment entries (credits)
        payments.forEach(p -> {
            entries.add(new StatementEntry(
                    p.getDate(),
                    "Payment: " + p.getPaymentMethod() + (p.getReferenceNumber() != null ? " (" + p.getReferenceNumber() + ")" : ""),
                    BigDecimal.ZERO,
                    p.getAmount(),
                    p.getCurrency() != null ? p.getCurrency().getCode() : "USD",
                    p.getId().toString(),
                    "PAYMENT"
            ));
        });

        // Add discount entries (credits)
        discounts.forEach(d -> {
            if (d.getStatus() == com.sicmss.finance.entity.DiscountStatus.APPROVED) {
                BigDecimal discountAmount = d.getDiscountType() == com.sicmss.finance.entity.DiscountType.FIXED_AMOUNT 
                        ? d.getAmount() 
                        : BigDecimal.ZERO;
                entries.add(new StatementEntry(
                        d.getApprovedDate()!= null ? d.getApprovedDate() : d.getCreatedAt().toLocalDate(),
                        "Discount: " + d.getReason(),
                        BigDecimal.ZERO,
                        discountAmount,
                        d.getCurrency() != null ? d.getCurrency().getCode() : "USD",
                        d.getId().toString(),
                        "DISCOUNT"
                ));
            }
        });

        // Add scholarship entries (credits)
        scholarships.forEach(s -> {
            if (s.getStatus() == com.sicmss.finance.entity.ScholarshipStatus.APPROVED || s.getStatus() == com.sicmss.finance.entity.ScholarshipStatus.ACTIVE) {
                BigDecimal scholarshipAmount = s.getValueType() == com.sicmss.finance.entity.DiscountType.FIXED_AMOUNT 
                        ? s.getAmount() 
                        : BigDecimal.ZERO;
                entries.add(new StatementEntry(
                        s.getStartDate(),
                        "Scholarship: " + s.getName(),
                        BigDecimal.ZERO,
                        scholarshipAmount,
                        s.getCurrency() != null ? s.getCurrency().getCode() : "USD",
                        s.getId().toString(),
                        "SCHOLARSHIP"
                ));
            }
        });

        // Add waiver entries (credits)
        waivers.forEach(w -> {
            if (w.getStatus() == com.sicmss.finance.entity.WaiverStatus.APPROVED) {
                entries.add(new StatementEntry(
                        w.getApprovedDate() != null ? w.getApprovedDate() : w.getCreatedAt().toLocalDate(),
                        "Waiver: " + w.getReason(),
                        BigDecimal.ZERO,
                        w.getAmount(),
                        w.getCurrency() != null ? w.getCurrency().getCode() : "USD",
                        w.getId().toString(),
                        "WAIVER"
                ));
            }
        });

        // Sort by date
        entries.sort(Comparator.comparing(StatementEntry::getDate));

        // Calculate running balance per currency
        BigDecimal usdBalance = BigDecimal.ZERO;
        BigDecimal lrdBalance = BigDecimal.ZERO;
        for (StatementEntry entry : entries) {
            BigDecimal entryBalance = entry.getDebit().subtract(entry.getCredit());
            if ("USD".equals(entry.getCurrency())) {
                usdBalance = usdBalance.add(entryBalance);
                entry.setBalance(usdBalance);
            } else if ("LRD".equals(entry.getCurrency())) {
                lrdBalance = lrdBalance.add(entryBalance);
                entry.setBalance(lrdBalance);
            } else {
                entry.setBalance(entryBalance);
            }
        }

        // Get class name
        String className = "";
        if (student.getFirstName() != null && student.getLastName() != null) {
            className = student.getFirstName() + " " + student.getLastName();
        }

        return new StudentFinancialStatement(
                student.getId().toString(),
                student.getFirstName() + " " + student.getLastName(),
                student.getStudentId(),
                className,
                entries,
                usdBalance,
                lrdBalance
        );
    }

    /**
     * Get student balance summary.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public StudentBalanceSummary getStudentBalanceSummary(UUID studentId) {
        log.info("Getting balance summary for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        List<StudentFee> studentFees = studentFeeRepository.findByStudentId(studentId);
        List<Payment> payments = paymentRepository.findByStudent(student);
        List<Discount> discounts = discountRepository.findByStudentId(studentId);
        List<Scholarship> scholarships = scholarshipRepository.findByStudentId(studentId);
        List<Waiver> waivers = waiverRepository.findByStudentId(studentId);

        // Calculate totals by currency
        BigDecimal usdTotalFees = BigDecimal.ZERO;
        BigDecimal lrdTotalFees = BigDecimal.ZERO;
        BigDecimal usdTotalPaid = BigDecimal.ZERO;
        BigDecimal lrdTotalPaid = BigDecimal.ZERO;
        BigDecimal usdTotalDiscounts = BigDecimal.ZERO;
        BigDecimal lrdTotalDiscounts = BigDecimal.ZERO;
        BigDecimal usdTotalScholarships = BigDecimal.ZERO;
        BigDecimal lrdTotalScholarships = BigDecimal.ZERO;
        BigDecimal usdTotalWaivers = BigDecimal.ZERO;
        BigDecimal lrdTotalWaivers = BigDecimal.ZERO;

        for (StudentFee sf : studentFees) {
            String currencyCode = sf.getCurrency() != null ? sf.getCurrency().getCode() : "USD";
            if ("USD".equals(currencyCode)) {
                usdTotalFees = usdTotalFees.add(sf.getTotalAmount());
                usdTotalPaid = usdTotalPaid.add(sf.getPaidAmount());
            } else if ("LRD".equals(currencyCode)) {
                lrdTotalFees = lrdTotalFees.add(sf.getTotalAmount());
                lrdTotalPaid = lrdTotalPaid.add(sf.getPaidAmount());
            }
        }

        for (Discount d : discounts) {
            if (d.getStatus() == com.sicmss.finance.entity.DiscountStatus.APPROVED && d.getCurrency() != null) {
                BigDecimal amount = d.getDiscountType() == com.sicmss.finance.entity.DiscountType.FIXED_AMOUNT 
                        ? d.getAmount() : BigDecimal.ZERO;
                if ("USD".equals(d.getCurrency().getCode())) {
                    usdTotalDiscounts = usdTotalDiscounts.add(amount);
                } else if ("LRD".equals(d.getCurrency().getCode())) {
                    lrdTotalDiscounts = lrdTotalDiscounts.add(amount);
                }
            }
        }

        for (Scholarship s : scholarships) {
            if ((s.getStatus() == com.sicmss.finance.entity.ScholarshipStatus.APPROVED || s.getStatus() == com.sicmss.finance.entity.ScholarshipStatus.ACTIVE) && s.getCurrency() != null) {
                BigDecimal amount = s.getValueType() == com.sicmss.finance.entity.DiscountType.FIXED_AMOUNT 
                        ? s.getAmount() : BigDecimal.ZERO;
                if ("USD".equals(s.getCurrency().getCode())) {
                    usdTotalScholarships = usdTotalScholarships.add(amount);
                } else if ("LRD".equals(s.getCurrency().getCode())) {
                    lrdTotalScholarships = lrdTotalScholarships.add(amount);
                }
            }
        }

        for (Waiver w : waivers) {
            if (w.getStatus() == com.sicmss.finance.entity.WaiverStatus.APPROVED && w.getCurrency() != null) {
                if ("USD".equals(w.getCurrency().getCode())) {
                    usdTotalWaivers = usdTotalWaivers.add(w.getAmount());
                } else if ("LRD".equals(w.getCurrency().getCode())) {
                    lrdTotalWaivers = lrdTotalWaivers.add(w.getAmount());
                }
            }
        }

        BigDecimal usdNetFees = usdTotalFees.subtract(usdTotalDiscounts).subtract(usdTotalScholarships).subtract(usdTotalWaivers);
        BigDecimal lrdNetFees = lrdTotalFees.subtract(lrdTotalDiscounts).subtract(lrdTotalScholarships).subtract(lrdTotalWaivers);
        BigDecimal usdOutstandingBalance = usdNetFees.subtract(usdTotalPaid);
        BigDecimal lrdOutstandingBalance = lrdNetFees.subtract(lrdTotalPaid);

        return new StudentBalanceSummary(
                usdTotalFees, lrdTotalFees,
                usdTotalDiscounts, lrdTotalDiscounts,
                usdTotalScholarships, lrdTotalScholarships,
                usdTotalWaivers, lrdTotalWaivers,
                usdNetFees, lrdNetFees,
                usdTotalPaid, lrdTotalPaid,
                usdOutstandingBalance, lrdOutstandingBalance
        );
    }

    // Inner classes for DTOs
    public static class StudentFinancialStatement {
        public final String studentId;
        public final String studentName;
        public final String studentIdNumber;
        public final String className;
        public final List<StatementEntry> entries;
        public final BigDecimal usdBalance;
        public final BigDecimal lrdBalance;

        public StudentFinancialStatement(String studentId, String studentName, String studentIdNumber, String className, List<StatementEntry> entries, BigDecimal usdBalance, BigDecimal lrdBalance) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.studentIdNumber = studentIdNumber;
            this.className = className;
            this.entries = entries;
            this.usdBalance = usdBalance;
            this.lrdBalance = lrdBalance;
        }
    }

    public static class StatementEntry {
        public final LocalDate date;
        public final String description;
        public final BigDecimal debit;
        public final BigDecimal credit;
        public final String currency;
        public final String referenceNumber;
        public final String entryType;
        private BigDecimal balance;

        public StatementEntry(LocalDate date, String description, BigDecimal debit, BigDecimal credit, String currency, String referenceNumber, String entryType) {
            this.date = date;
            this.description = description;
            this.debit = debit;
            this.credit = credit;
            this.currency = currency;
            this.referenceNumber = referenceNumber;
            this.entryType = entryType;
        }

        public LocalDate getDate() {
            return date;
        }

        public BigDecimal getDebit() {
            return debit;
        }

        public BigDecimal getCredit() {
            return credit;
        }

        public String getCurrency() {
            return currency;
        }

        public BigDecimal getBalance() {
            return balance;
        }

        public void setBalance(BigDecimal balance) {
            this.balance = balance;
        }
    }

    public static class StudentBalanceSummary {
        public final BigDecimal usdTotalFees;
        public final BigDecimal lrdTotalFees;
        public final BigDecimal usdTotalDiscounts;
        public final BigDecimal lrdTotalDiscounts;
        public final BigDecimal usdTotalScholarships;
        public final BigDecimal lrdTotalScholarships;
        public final BigDecimal usdTotalWaivers;
        public final BigDecimal lrdTotalWaivers;
        public final BigDecimal usdNetFees;
        public final BigDecimal lrdNetFees;
        public final BigDecimal usdTotalPaid;
        public final BigDecimal lrdTotalPaid;
        public final BigDecimal usdOutstandingBalance;
        public final BigDecimal lrdOutstandingBalance;

        public StudentBalanceSummary(BigDecimal usdTotalFees, BigDecimal lrdTotalFees,
                                   BigDecimal usdTotalDiscounts, BigDecimal lrdTotalDiscounts,
                                   BigDecimal usdTotalScholarships, BigDecimal lrdTotalScholarships,
                                   BigDecimal usdTotalWaivers, BigDecimal lrdTotalWaivers,
                                   BigDecimal usdNetFees, BigDecimal lrdNetFees,
                                   BigDecimal usdTotalPaid, BigDecimal lrdTotalPaid,
                                   BigDecimal usdOutstandingBalance, BigDecimal lrdOutstandingBalance) {
            this.usdTotalFees = usdTotalFees;
            this.lrdTotalFees = lrdTotalFees;
            this.usdTotalDiscounts = usdTotalDiscounts;
            this.lrdTotalDiscounts = lrdTotalDiscounts;
            this.usdTotalScholarships = usdTotalScholarships;
            this.lrdTotalScholarships = lrdTotalScholarships;
            this.usdTotalWaivers = usdTotalWaivers;
            this.lrdTotalWaivers = lrdTotalWaivers;
            this.usdNetFees = usdNetFees;
            this.lrdNetFees = lrdNetFees;
            this.usdTotalPaid = usdTotalPaid;
            this.lrdTotalPaid = lrdTotalPaid;
            this.usdOutstandingBalance = usdOutstandingBalance;
            this.lrdOutstandingBalance = lrdOutstandingBalance;
        }
    }
}
