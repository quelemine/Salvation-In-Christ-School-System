package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.PaymentReversalCreateDto;
import com.sicmss.finance.dto.PaymentReversalResponseDto;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.PaymentReversal;
import com.sicmss.finance.entity.ReversalStatus;
import com.sicmss.finance.repository.PaymentReversalRepository;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for payment reversal operations.
 */
@Service
@Transactional
public class PaymentReversalService {

    private static final Logger log = LoggerFactory.getLogger(PaymentReversalService.class);

    private final PaymentReversalRepository paymentReversalRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final StudentFeeRepository studentFeeRepository;

    public PaymentReversalService(PaymentReversalRepository paymentReversalRepository,
                                  PaymentRepository paymentRepository,
                                  UserRepository userRepository,
                                  StudentFeeRepository studentFeeRepository) {
        this.paymentReversalRepository = paymentReversalRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.studentFeeRepository = studentFeeRepository;
    }

    /**
     * Create payment reversal request.
     */
    public PaymentReversalResponseDto createReversalRequest(PaymentReversalCreateDto dto) {
        log.info("Creating reversal request for payment: {}", dto.getPaymentId());

        Payment payment = paymentRepository.findById(UUID.fromString(dto.getPaymentId()))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (paymentReversalRepository.existsByOriginalPaymentIdAndStatus(
                payment.getId(), ReversalStatus.PENDING)) {
            throw new BadRequestException("A pending reversal request already exists for this payment");
        }

        PaymentReversal reversal = new PaymentReversal();
        reversal.setOriginalPayment(payment);
        reversal.setReversalReason(dto.getReversalReason());
        reversal.setStatus(dto.getStatus());
        reversal.setRequestDate(LocalDate.now());

        if (dto.getRequestedById() != null) {
            User requestedBy = userRepository.findById(UUID.fromString(dto.getRequestedById()))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            reversal.setRequestedBy(requestedBy);
        }

        PaymentReversal saved = paymentReversalRepository.save(reversal);
        log.info("Reversal request created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get reversal by ID.
     */
    public PaymentReversalResponseDto getReversalById(UUID id) {
        PaymentReversal reversal = paymentReversalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment reversal not found"));
        return toResponseDto(reversal);
    }

    /**
     * Get reversals by payment.
     */
    public List<PaymentReversalResponseDto> getReversalsByPayment(UUID paymentId) {
        List<PaymentReversal> reversals = paymentReversalRepository.findByOriginalPaymentId(paymentId);
        return reversals.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Approve reversal.
     */
    @Transactional
    public PaymentReversalResponseDto approveReversal(UUID id, String approvedById, String approvalNotes) {
        log.info("Approving payment reversal: {}", id);
        
        PaymentReversal reversal = paymentReversalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment reversal not found"));

        if (reversal.getStatus() != ReversalStatus.PENDING) {
            throw new BadRequestException("Only pending reversals can be approved");
        }

        Payment payment = reversal.getOriginalPayment();

        // Update student fee balance
        if (payment.getStudentFee() != null) {
            com.sicmss.finance.entity.StudentFee studentFee = payment.getStudentFee();
            studentFee.setPaidAmount(studentFee.getPaidAmount().subtract(payment.getAmount()));
            studentFee.setBalanceAmount(studentFee.getBalanceAmount().add(payment.getAmount()));
            
            if (studentFee.getPaidAmount().compareTo(BigDecimal.ZERO) <= 0) {
                studentFee.setPaymentStatus(com.sicmss.finance.entity.PaymentStatus.UNPAID);
            } else if (studentFee.getPaidAmount().compareTo(studentFee.getTotalAmount()) < 0) {
                studentFee.setPaymentStatus(com.sicmss.finance.entity.PaymentStatus.PARTIAL);
            } else {
                studentFee.setPaymentStatus(com.sicmss.finance.entity.PaymentStatus.PAID);
            }
            
            studentFeeRepository.save(studentFee);
        }

        reversal.setStatus(ReversalStatus.APPROVED);
        reversal.setApprovalDate(LocalDate.now());
        reversal.setApprovalNotes(approvalNotes);

        if (approvedById != null) {
            User approvedBy = userRepository.findById(UUID.fromString(approvedById))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            reversal.setApprovedBy(approvedBy);
        }

        PaymentReversal saved = paymentReversalRepository.save(reversal);
        log.info("Payment reversal approved successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Reject reversal.
     */
    public PaymentReversalResponseDto rejectReversal(UUID id, String approvedById, String approvalNotes) {
        log.info("Rejecting payment reversal: {}", id);
        
        PaymentReversal reversal = paymentReversalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment reversal not found"));

        if (reversal.getStatus() != ReversalStatus.PENDING) {
            throw new BadRequestException("Only pending reversals can be rejected");
        }

        reversal.setStatus(ReversalStatus.REJECTED);
        reversal.setApprovalDate(LocalDate.now());
        reversal.setApprovalNotes(approvalNotes);

        if (approvedById != null) {
            User approvedBy = userRepository.findById(UUID.fromString(approvedById))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            reversal.setApprovedBy(approvedBy);
        }

        PaymentReversal saved = paymentReversalRepository.save(reversal);
        log.info("Payment reversal rejected successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Convert entity to DTO.
     */
    private PaymentReversalResponseDto toResponseDto(PaymentReversal reversal) {
        PaymentReversalResponseDto dto = new PaymentReversalResponseDto();
        dto.setId(reversal.getId().toString());
        dto.setReversalReason(reversal.getReversalReason());
        dto.setStatus(reversal.getStatus());
        dto.setRequestDate(reversal.getRequestDate());
        dto.setApprovalDate(reversal.getApprovalDate());
        dto.setApprovalNotes(reversal.getApprovalNotes());
        dto.setCreatedAt(reversal.getCreatedAt().toString());
        dto.setUpdatedAt(reversal.getUpdatedAt().toString());

        if (reversal.getOriginalPayment() != null) {
            dto.setPaymentId(reversal.getOriginalPayment().getId().toString());
            dto.setPaymentAmount(reversal.getOriginalPayment().getAmount().toString());
        }

        if (reversal.getRequestedBy() != null) {
            dto.setRequestedById(reversal.getRequestedBy().getId().toString());
            dto.setRequestedByName(reversal.getRequestedBy().getFirstName() + " " + reversal.getRequestedBy().getLastName());
        }

        if (reversal.getApprovedBy() != null) {
            dto.setApprovedById(reversal.getApprovedBy().getId().toString());
            dto.setApprovedByName(reversal.getApprovedBy().getFirstName() + " " + reversal.getApprovedBy().getLastName());
        }

        return dto;
    }
}
