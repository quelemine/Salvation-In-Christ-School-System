package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.ChequeCreateDto;
import com.sicmss.finance.dto.ChequeResponseDto;
import com.sicmss.finance.entity.Cheque;
import com.sicmss.finance.entity.ChequeStatus;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.repository.ChequeRepository;
import com.sicmss.finance.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for cheque operations.
 */
@Service
@Transactional
public class ChequeService {

    private static final Logger log = LoggerFactory.getLogger(ChequeService.class);

    private final ChequeRepository chequeRepository;
    private final PaymentRepository paymentRepository;

    public ChequeService(ChequeRepository chequeRepository, PaymentRepository paymentRepository) {
        this.chequeRepository = chequeRepository;
        this.paymentRepository = paymentRepository;
    }

    /**
     * Create cheque for payment.
     */
    public ChequeResponseDto createCheque(ChequeCreateDto dto) {
        log.info("Creating cheque for payment: {}", dto.getPaymentId());

        Payment payment = paymentRepository.findById(dto.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (chequeRepository.findByPaymentId(payment.getId()).isPresent()) {
            throw new BadRequestException("Cheque already exists for this payment");
        }

        if (dto.getChequeNumber() != null && chequeRepository.existsByChequeNumber(dto.getChequeNumber())) {
            throw new BadRequestException("Cheque number already exists");
        }

        Cheque cheque = new Cheque();
        cheque.setPayment(payment);
        cheque.setBankName(dto.getBankName());
        cheque.setChequeNumber(dto.getChequeNumber());
        cheque.setAccountHolder(dto.getAccountHolder());
        cheque.setChequeDate(dto.getChequeDate());
        cheque.setStatus(dto.getStatus());

        Cheque saved = chequeRepository.save(cheque);
        log.info("Cheque created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get cheque by ID.
     */
    public ChequeResponseDto getChequeById(UUID id) {
        Cheque cheque = chequeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cheque not found"));
        return toResponseDto(cheque);
    }

    /**
     * Get cheque by payment ID.
     */
    public ChequeResponseDto getChequeByPaymentId(UUID paymentId) {
        Cheque cheque = chequeRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Cheque not found for this payment"));
        return toResponseDto(cheque);
    }

    /**
     * Mark cheque as cleared.
     */
    @Transactional
    public ChequeResponseDto markChequeCleared(UUID id) {
        log.info("Marking cheque as cleared: {}", id);
        Cheque cheque = chequeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cheque not found"));

        if (cheque.getStatus() != ChequeStatus.PENDING) {
            throw new BadRequestException("Only pending cheques can be cleared");
        }

        cheque.setStatus(ChequeStatus.CLEARED);
        cheque.setClearedDate(LocalDate.now());

        Cheque saved = chequeRepository.save(cheque);
        log.info("Cheque cleared successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Mark cheque as bounced.
     */
    @Transactional
    public ChequeResponseDto markChequeBounced(UUID id, String bouncedReason) {
        log.info("Marking cheque as bounced: {}", id);
        Cheque cheque = chequeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cheque not found"));

        if (cheque.getStatus() != ChequeStatus.PENDING) {
            throw new BadRequestException("Only pending cheques can be bounced");
        }

        cheque.setStatus(ChequeStatus.BOUNCED);
        cheque.setBouncedReason(bouncedReason);

        // Update payment status to reflect bounced cheque
        Payment payment = cheque.getPayment();
        payment.setPaymentStatus(PaymentStatus.FAILED);
        paymentRepository.save(payment);

        Cheque saved = chequeRepository.save(cheque);
        log.info("Cheque bounced successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Cancel cheque.
     */
    public ChequeResponseDto cancelCheque(UUID id) {
        log.info("Cancelling cheque: {}", id);
        Cheque cheque = chequeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cheque not found"));

        cheque.setStatus(ChequeStatus.CANCELLED);

        Cheque saved = chequeRepository.save(cheque);
        log.info("Cheque cancelled successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get cheques by status.
     */
    public List<ChequeResponseDto> getChequesByStatus(ChequeStatus status) {
        List<Cheque> cheques = chequeRepository.findByStatus(status);
        return cheques.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Convert entity to DTO.
     */
    private ChequeResponseDto toResponseDto(Cheque cheque) {
        ChequeResponseDto dto = new ChequeResponseDto();
        dto.setId(cheque.getId());
        dto.setPaymentId(cheque.getPayment().getId());
        dto.setBankName(cheque.getBankName());
        dto.setChequeNumber(cheque.getChequeNumber());
        dto.setAccountHolder(cheque.getAccountHolder());
        dto.setChequeDate(cheque.getChequeDate());
        dto.setStatus(cheque.getStatus());
        dto.setClearedDate(cheque.getClearedDate());
        dto.setBouncedReason(cheque.getBouncedReason());
        dto.setCreatedAt(cheque.getCreatedAt() != null ? cheque.getCreatedAt().toString() : null);
        dto.setUpdatedAt(cheque.getUpdatedAt() != null ? cheque.getUpdatedAt().toString() : null);
        return dto;
    }
}
