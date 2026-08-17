package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.ReceiptResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.Receipt;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.ReceiptRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for receipt operations.
 */
@Service
@Transactional
public class ReceiptService {

    private static final Logger log = LoggerFactory.getLogger(ReceiptService.class);

    private final ReceiptRepository receiptRepository;
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;

    public ReceiptService(ReceiptRepository receiptRepository,
                         PaymentRepository paymentRepository,
                         StudentRepository studentRepository,
                         UserRepository userRepository,
                         CurrencyRepository currencyRepository) {
        this.receiptRepository = receiptRepository;
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Generate receipt for a payment.
     */
    public ReceiptResponseDto generateReceipt(UUID paymentId, String generatedById) {
        log.info("Generating receipt for payment: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (receiptRepository.findByPaymentId(paymentId).stream().anyMatch(r -> !r.getDeletedAt().isAfter(java.time.LocalDateTime.now()))) {
            throw new BadRequestException("Receipt already exists for this payment");
        }

        Student student = payment.getStudent();
        
        // Calculate previous balance
        BigDecimal previousBalance = calculateStudentBalance(student.getId()).subtract(payment.getAmount());
        
        // Calculate remaining balance
        BigDecimal remainingBalance = calculateStudentBalance(student.getId());

        Receipt receipt = new Receipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setStudent(student);
        receipt.setPayment(payment);
        receipt.setAmount(payment.getAmount());
        receipt.setCurrency(payment.getCurrency());
        receipt.setPreviousBalance(previousBalance);
        receipt.setRemainingBalance(remainingBalance);
        receipt.setReceiptDate(LocalDate.now());
        receipt.setPayerName(student.getFirstName() + " " + student.getLastName());

        if (generatedById != null) {
            User generatedBy = userRepository.findById(UUID.fromString(generatedById))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            receipt.setGeneratedBy(generatedBy);
        }

        Receipt saved = receiptRepository.save(receipt);
        log.info("Receipt generated successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get receipt by ID.
     */
    public ReceiptResponseDto getReceiptById(UUID id) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found"));
        return toResponseDto(receipt);
    }

    /**
     * Get receipts by student.
     */
    public List<ReceiptResponseDto> getReceiptsByStudent(UUID studentId) {
        List<Receipt> receipts = receiptRepository.findByStudentId(studentId);
        return receipts.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Generate unique receipt number.
     */
    private String generateReceiptNumber() {
        String prefix = "RCP-" + Year.now().getValue();
        int sequence = (int) (receiptRepository.count() + 1);
        return String.format("%s-%06d", prefix, sequence);
    }

    /**
     * Calculate student balance.
     */
    private BigDecimal calculateStudentBalance(UUID studentId) {
        // This would typically query student fees and payments
        // For now, return a placeholder
        return BigDecimal.ZERO;
    }

    /**
     * Convert entity to DTO.
     */
    private ReceiptResponseDto toResponseDto(Receipt receipt) {
        ReceiptResponseDto dto = new ReceiptResponseDto();
        dto.setId(receipt.getId().toString());
        dto.setReceiptNumber(receipt.getReceiptNumber());
        dto.setAmount(receipt.getAmount());
        if (receipt.getCurrency() != null) {
            dto.setCurrencyId(receipt.getCurrency().getId());
            dto.setCurrencyCode(receipt.getCurrency().getCode());
            dto.setCurrencySymbol(receipt.getCurrency().getSymbol());
        }
        dto.setPreviousBalance(receipt.getPreviousBalance());
        dto.setRemainingBalance(receipt.getRemainingBalance());
        dto.setReceiptDate(receipt.getReceiptDate());
        dto.setPayerName(receipt.getPayerName());
        dto.setNotes(receipt.getNotes());
        dto.setCreatedAt(receipt.getCreatedAt().toString());

        if (receipt.getStudent() != null) {
            dto.setStudentId(receipt.getStudent().getId().toString());
            dto.setStudentName(receipt.getStudent().getFirstName() + " " + receipt.getStudent().getLastName());
            dto.setStudentIdNumber(receipt.getStudent().getStudentId());
        }

        if (receipt.getPayment() != null) {
            dto.setPaymentId(receipt.getPayment().getId().toString());
        }

        if (receipt.getGeneratedBy() != null) {
            dto.setGeneratedById(receipt.getGeneratedBy().getId().toString());
            dto.setGeneratedByName(receipt.getGeneratedBy().getFirstName() + " " + receipt.getGeneratedBy().getLastName());
        }

        return dto;
    }
}
