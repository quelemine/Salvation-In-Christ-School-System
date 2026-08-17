package com.sicmss.finance.service;

import com.sicmss.finance.dto.FinanceDashboardDto;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for Finance Dashboard statistics.
 */
@Service
public class FinanceDashboardService {

    private static final Logger log = LoggerFactory.getLogger(FinanceDashboardService.class);

    private final StudentFeeRepository studentFeeRepository;
    private final PaymentRepository paymentRepository;

    public FinanceDashboardService(
            StudentFeeRepository studentFeeRepository,
            PaymentRepository paymentRepository) {
        this.studentFeeRepository = studentFeeRepository;
        this.paymentRepository = paymentRepository;
    }

    public FinanceDashboardDto getFinanceDashboard() {
        log.info("Fetching finance dashboard statistics");

        FinanceDashboardDto dashboard = new FinanceDashboardDto();

        // Calculate total expected fees
        Double totalExpected = studentFeeRepository.findAll().stream()
                .mapToDouble(studentFee -> studentFee.getTotalAmount() != null ? studentFee.getTotalAmount().doubleValue() : 0.0)
                .sum();
        dashboard.setTotalExpectedFees(totalExpected);

        // Calculate total collected
        Double totalCollected = studentFeeRepository.findAll().stream()
                .mapToDouble(studentFee -> studentFee.getPaidAmount() != null ? studentFee.getPaidAmount().doubleValue() : 0.0)
                .sum();
        dashboard.setTotalCollected(totalCollected);

        // Calculate outstanding balance
        Double outstanding = studentFeeRepository.getTotalOutstandingByStatus(PaymentStatus.UNPAID);
        if (outstanding == null) outstanding = 0.0;
        dashboard.setOutstandingBalance(outstanding);

        // Count students by payment status
        List<com.sicmss.finance.entity.StudentFee> allStudentFees = studentFeeRepository.findAll();
        dashboard.setTotalStudentsWithFees(allStudentFees.size());
        dashboard.setPaidStudents((int) allStudentFees.stream().filter(sf -> sf.getPaymentStatus() == PaymentStatus.PAID).count());
        dashboard.setPartialStudents((int) allStudentFees.stream().filter(sf -> sf.getPaymentStatus() == PaymentStatus.PARTIAL).count());
        dashboard.setUnpaidStudents((int) allStudentFees.stream().filter(sf -> sf.getPaymentStatus() == PaymentStatus.UNPAID).count());

        // Get recent payments (last 10)
        List<com.sicmss.finance.entity.Payment> recentPayments = paymentRepository.findPaymentsByDateRange(
                LocalDate.now().minusDays(7),
                LocalDate.now()
        );
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<FinanceDashboardDto.RecentPaymentDto> recentPaymentDtos = recentPayments.stream()
                .limit(10)
                .map(payment -> new FinanceDashboardDto.RecentPaymentDto(
                        payment.getStudent().getFirstName() + " " + payment.getStudent().getLastName(),
                        payment.getStudent().getStudentId(),
                        payment.getAmount().doubleValue(),
                        payment.getDate().format(formatter),
                        payment.getPaymentMethod().toString()
                ))
                .toList();
        dashboard.setRecentPayments(recentPaymentDtos);

        log.info("Finance dashboard statistics retrieved successfully");
        return dashboard;
    }
}
