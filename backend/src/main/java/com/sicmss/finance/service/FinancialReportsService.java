package com.sicmss.finance.service;

import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for financial reports.
 */
@Service
public class FinancialReportsService {

    private static final Logger log = LoggerFactory.getLogger(FinancialReportsService.class);

    private final PaymentRepository paymentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;

    public FinancialReportsService(PaymentRepository paymentRepository,
                                  StudentFeeRepository studentFeeRepository,
                                  StudentRepository studentRepository) {
        this.paymentRepository = paymentRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.studentRepository = studentRepository;
    }

    /**
     * Daily collection report with currency breakdown.
     */
    public DailyCollectionReport getDailyCollectionReport(LocalDate date) {
        log.info("Generating daily collection report for date: {}", date);

        List<Payment> payments = paymentRepository.findPaymentsByDateRange(date, date);
        
        // Separate by currency
        double usdCollected = payments.stream()
                .filter(p -> "USD".equals(p.getCurrency().getCode()))
                .map(Payment::getAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        
        double lrdCollected = payments.stream()
                .filter(p -> "LRD".equals(p.getCurrency().getCode()))
                .map(Payment::getAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        
        long transactionCount = payments.size();

        Map<PaymentMethod, Double> methodBreakdown = payments.stream()
                .collect(Collectors.groupingBy(Payment::getPaymentMethod,
                        Collectors.summingDouble(p -> p.getAmount().doubleValue())));

        return new DailyCollectionReport(date, transactionCount, usdCollected, lrdCollected, methodBreakdown);
    }

    /**
     * Student balance report.
     */
    public List<StudentBalanceReport> getStudentBalanceReport() {
        log.info("Generating student balance report");

        List<com.sicmss.finance.entity.StudentFee> allStudentFees = studentFeeRepository.findAll();

        return allStudentFees.stream()
                .collect(Collectors.groupingBy(sf -> sf.getStudent()))
                .entrySet().stream()
                .map(entry -> {
                    Student student = entry.getKey();
                    List<com.sicmss.finance.entity.StudentFee> studentFees = entry.getValue();

                    double totalFeesUSD = studentFees.stream()
                            .filter(sf -> "USD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalFeesLRD = studentFees.stream()
                            .filter(sf -> "LRD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalPaidUSD = studentFees.stream()
                            .filter(sf -> "USD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalPaidLRD = studentFees.stream()
                            .filter(sf -> "LRD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double balanceUSD = totalFeesUSD - totalPaidUSD;
                    double balanceLRD = totalFeesLRD - totalPaidLRD;

                    return new StudentBalanceReport(
                            student.getId().toString(),
                            student.getFirstName() + " " + student.getLastName(),
                            student.getStudentId(),
                            "N/A",
                            totalFeesUSD,
                            totalFeesLRD,
                            totalPaidUSD,
                            totalPaidLRD,
                            balanceUSD,
                            balanceLRD
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Outstanding fees report.
     */
    public List<StudentBalanceReport> getOutstandingFeesReport() {
        log.info("Generating outstanding fees report");

        List<com.sicmss.finance.entity.StudentFee> unpaidFees = studentFeeRepository.getTotalOutstandingByStatus(PaymentStatus.UNPAID) != null ?
                studentFeeRepository.findAll().stream()
                        .filter(sf -> sf.getPaymentStatus() == PaymentStatus.UNPAID || sf.getPaymentStatus() == PaymentStatus.PARTIAL)
                        .collect(Collectors.toList()) :
                studentFeeRepository.findAll().stream()
                        .filter(sf -> sf.getPaymentStatus() == PaymentStatus.UNPAID || sf.getPaymentStatus() == PaymentStatus.PARTIAL)
                        .collect(Collectors.toList());

        return unpaidFees.stream()
                .collect(Collectors.groupingBy(sf -> sf.getStudent()))
                .entrySet().stream()
                .map(entry -> {
                    Student student = entry.getKey();
                    List<com.sicmss.finance.entity.StudentFee> studentFees = entry.getValue();

                    double totalFeesUSD = studentFees.stream()
                            .filter(sf -> "USD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalFeesLRD = studentFees.stream()
                            .filter(sf -> "LRD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalPaidUSD = studentFees.stream()
                            .filter(sf -> "USD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double totalPaidLRD = studentFees.stream()
                            .filter(sf -> "LRD".equals(sf.getCurrency().getCode()))
                            .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                            .mapToDouble(BigDecimal::doubleValue)
                            .sum();
                    double balanceUSD = totalFeesUSD - totalPaidUSD;
                    double balanceLRD = totalFeesLRD - totalPaidLRD;

                    return new StudentBalanceReport(
                            student.getId().toString(),
                            student.getFirstName() + " " + student.getLastName(),
                            student.getStudentId(),
                            "N/A",
                            totalFeesUSD,
                            totalFeesLRD,
                            totalPaidUSD,
                            totalPaidLRD,
                            balanceUSD,
                            balanceLRD
                    );
                })
                .filter(report -> report.balanceUSD > 0 || report.balanceLRD > 0)
                .collect(Collectors.toList());
    }

    /**
     * Payment report with filters.
     */
    public PaymentReport getPaymentReport(LocalDate startDate, LocalDate endDate, String studentId, String classId, PaymentMethod paymentMethod) {
        log.info("Generating payment report with filters");

        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);

        if (studentId != null) {
            payments = payments.stream()
                    .filter(p -> p.getStudent().getId().toString().equals(studentId))
                    .collect(Collectors.toList());
        }

        if (paymentMethod != null) {
            payments = payments.stream()
                    .filter(p -> p.getPaymentMethod() == paymentMethod)
                    .collect(Collectors.toList());
        }

        double totalCollected = payments.stream().map(Payment::getAmount).mapToDouble(BigDecimal::doubleValue).sum();
        long transactionCount = payments.size();

        return new PaymentReport(startDate, endDate, transactionCount, totalCollected, payments);
    }

    /**
     * Revenue summary with currency breakdown.
     */
    public RevenueSummary getRevenueSummary() {
        log.info("Generating revenue summary");

        List<com.sicmss.finance.entity.StudentFee> allStudentFees = studentFeeRepository.findAll();

        double totalBilledUSD = allStudentFees.stream()
                .filter(sf -> "USD".equals(sf.getCurrency()))
                .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        double totalBilledLRD = allStudentFees.stream()
                .filter(sf -> "LRD".equals(sf.getCurrency()))
                .map(com.sicmss.finance.entity.StudentFee::getTotalAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        double totalCollectedUSD = allStudentFees.stream()
                .filter(sf -> "USD".equals(sf.getCurrency()))
                .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        double totalCollectedLRD = allStudentFees.stream()
                .filter(sf -> "LRD".equals(sf.getCurrency()))
                .map(com.sicmss.finance.entity.StudentFee::getPaidAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        double totalOutstandingUSD = totalBilledUSD - totalCollectedUSD;
        double totalOutstandingLRD = totalBilledLRD - totalCollectedLRD;

        // Discounts, scholarships, waivers would be calculated here
        double totalDiscountsUSD = 0.0;
        double totalDiscountsLRD = 0.0;
        double totalScholarshipsUSD = 0.0;
        double totalScholarshipsLRD = 0.0;
        double totalWaiversUSD = 0.0;
        double totalWaiversLRD = 0.0;

        return new RevenueSummary(
                totalBilledUSD, totalBilledLRD,
                totalCollectedUSD, totalCollectedLRD,
                totalOutstandingUSD, totalOutstandingLRD,
                totalDiscountsUSD, totalDiscountsLRD,
                totalScholarshipsUSD, totalScholarshipsLRD,
                totalWaiversUSD, totalWaiversLRD
        );
    }

    /**
     * Class financial summary.
     */
    public List<ClassFinancialSummary> getClassFinancialSummary() {
        log.info("Generating class financial summary");

        List<com.sicmss.finance.entity.StudentFee> allStudentFees = studentFeeRepository.findAll();

        // Group by fee structure class instead
        return allStudentFees.stream()
                .filter(sf -> sf.getFeeStructure().getSchoolClass() != null)
                .collect(Collectors.groupingBy(sf -> sf.getFeeStructure().getSchoolClass()))
                .entrySet().stream()
                .map(entry -> {
                    com.sicmss.school.entity.SchoolClass schoolClass = entry.getKey();
                    List<com.sicmss.finance.entity.StudentFee> classFees = entry.getValue();

                    long totalStudents = classFees.stream().map(sf -> sf.getStudent()).distinct().count();
                    double totalFees = classFees.stream().map(com.sicmss.finance.entity.StudentFee::getTotalAmount).mapToDouble(BigDecimal::doubleValue).sum();
                    double totalPaid = classFees.stream().map(com.sicmss.finance.entity.StudentFee::getPaidAmount).mapToDouble(BigDecimal::doubleValue).sum();
                    double totalOutstanding = totalFees - totalPaid;

                    long paidStudents = classFees.stream()
                            .filter(sf -> sf.getPaymentStatus() == PaymentStatus.PAID)
                            .map(sf -> sf.getStudent())
                            .distinct()
                            .count();

                    long unpaidStudents = classFees.stream()
                            .filter(sf -> sf.getPaymentStatus() == PaymentStatus.UNPAID)
                            .map(sf -> sf.getStudent())
                            .distinct()
                            .count();

                    return new ClassFinancialSummary(
                            schoolClass.getId().toString(),
                            schoolClass.getName(),
                            totalStudents,
                            totalFees,
                            totalPaid,
                            totalOutstanding,
                            paidStudents,
                            unpaidStudents
                    );
                })
                .collect(Collectors.toList());
    }

    // Inner classes for report DTOs
    public static class DailyCollectionReport {
        public final LocalDate date;
        public final long transactionCount;
        public final double usdCollected;
        public final double lrdCollected;
        public final Map<PaymentMethod, Double> methodBreakdown;

        public DailyCollectionReport(LocalDate date, long transactionCount, double usdCollected, double lrdCollected, Map<PaymentMethod, Double> methodBreakdown) {
            this.date = date;
            this.transactionCount = transactionCount;
            this.usdCollected = usdCollected;
            this.lrdCollected = lrdCollected;
            this.methodBreakdown = methodBreakdown;
        }
    }

    public static class StudentBalanceReport {
        public final String studentId;
        public final String studentName;
        public final String studentIdNumber;
        public final String className;
        public final double totalFeesUSD;
        public final double totalFeesLRD;
        public final double totalPaidUSD;
        public final double totalPaidLRD;
        public final double balanceUSD;
        public final double balanceLRD;

        public StudentBalanceReport(String studentId, String studentName, String studentIdNumber, String className, double totalFeesUSD, double totalFeesLRD, double totalPaidUSD, double totalPaidLRD, double balanceUSD, double balanceLRD) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.studentIdNumber = studentIdNumber;
            this.className = className;
            this.totalFeesUSD = totalFeesUSD;
            this.totalFeesLRD = totalFeesLRD;
            this.totalPaidUSD = totalPaidUSD;
            this.totalPaidLRD = totalPaidLRD;
            this.balanceUSD = balanceUSD;
            this.balanceLRD = balanceLRD;
        }
    }

    public static class PaymentReport {
        public final LocalDate startDate;
        public final LocalDate endDate;
        public final long transactionCount;
        public final double totalCollected;
        public final List<Payment> payments;

        public PaymentReport(LocalDate startDate, LocalDate endDate, long transactionCount, double totalCollected, List<Payment> payments) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.transactionCount = transactionCount;
            this.totalCollected = totalCollected;
            this.payments = payments;
        }
    }

    public static class RevenueSummary {
        public final double totalBilledUSD;
        public final double totalBilledLRD;
        public final double totalCollectedUSD;
        public final double totalCollectedLRD;
        public final double totalOutstandingUSD;
        public final double totalOutstandingLRD;
        public final double totalDiscountsUSD;
        public final double totalDiscountsLRD;
        public final double totalScholarshipsUSD;
        public final double totalScholarshipsLRD;
        public final double totalWaiversUSD;
        public final double totalWaiversLRD;

        public RevenueSummary(double totalBilledUSD, double totalBilledLRD, double totalCollectedUSD, double totalCollectedLRD, 
                             double totalOutstandingUSD, double totalOutstandingLRD, 
                             double totalDiscountsUSD, double totalDiscountsLRD,
                             double totalScholarshipsUSD, double totalScholarshipsLRD,
                             double totalWaiversUSD, double totalWaiversLRD) {
            this.totalBilledUSD = totalBilledUSD;
            this.totalBilledLRD = totalBilledLRD;
            this.totalCollectedUSD = totalCollectedUSD;
            this.totalCollectedLRD = totalCollectedLRD;
            this.totalOutstandingUSD = totalOutstandingUSD;
            this.totalOutstandingLRD = totalOutstandingLRD;
            this.totalDiscountsUSD = totalDiscountsUSD;
            this.totalDiscountsLRD = totalDiscountsLRD;
            this.totalScholarshipsUSD = totalScholarshipsUSD;
            this.totalScholarshipsLRD = totalScholarshipsLRD;
            this.totalWaiversUSD = totalWaiversUSD;
            this.totalWaiversLRD = totalWaiversLRD;
        }
    }

    public static class ClassFinancialSummary {
        public final String classId;
        public final String className;
        public final long totalStudents;
        public final double totalFees;
        public final double totalPaid;
        public final double totalOutstanding;
        public final long paidStudents;
        public final long unpaidStudents;

        public ClassFinancialSummary(String classId, String className, long totalStudents, double totalFees, double totalPaid, double totalOutstanding, long paidStudents, long unpaidStudents) {
            this.classId = classId;
            this.className = className;
            this.totalStudents = totalStudents;
            this.totalFees = totalFees;
            this.totalPaid = totalPaid;
            this.totalOutstanding = totalOutstanding;
            this.paidStudents = paidStudents;
            this.unpaidStudents = unpaidStudents;
        }
    }
}
