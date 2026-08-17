package com.sicmss.finance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.PaymentCreateDto;
import com.sicmss.finance.dto.PaymentResponseDto;
import com.sicmss.finance.dto.ReceiptResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Invoice;
import com.sicmss.finance.entity.InvoiceStatus;
import com.sicmss.finance.entity.Payment;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.InvoiceRepository;
import com.sicmss.finance.repository.PaymentRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.sync.entity.SyncQueue;
import com.sicmss.sync.entity.enums.ActionType;
import com.sicmss.sync.entity.enums.SyncStatus;
import com.sicmss.sync.repository.SyncQueueRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for Payment operations.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final InvoiceRepository invoiceRepository;
    private final StudentFeeService studentFeeService;
    private final InvoiceService invoiceService;
    private final ReceiptService receiptService;
    private final SyncQueueRepository syncQueueRepository;
    private final ObjectMapper objectMapper;

    public PaymentService(
            PaymentRepository paymentRepository,
            StudentRepository studentRepository,
            StudentFeeRepository studentFeeRepository,
            UserRepository userRepository,
            CurrencyRepository currencyRepository,
            InvoiceRepository invoiceRepository,
            StudentFeeService studentFeeService,
            InvoiceService invoiceService,
            ReceiptService receiptService,
            SyncQueueRepository syncQueueRepository,
            ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
        this.invoiceRepository = invoiceRepository;
        this.studentFeeService = studentFeeService;
        this.invoiceService = invoiceService;
        this.receiptService = receiptService;
        this.syncQueueRepository = syncQueueRepository;
        this.objectMapper = objectMapper;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public PaymentResponseDto createPayment(PaymentCreateDto dto, SyncSource syncSource) {
        log.info("Creating payment for student: {}, syncSource: {}", dto.getStudentId(), syncSource);

        // Validate payment amount
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero");
        }

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        Invoice invoice = null;
        if (dto.getInvoiceId() != null) {
            invoice = invoiceRepository.findById(dto.getInvoiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + dto.getInvoiceId()));
            
            // Validate invoice is payable
            if (invoice.getStatus() != InvoiceStatus.ISSUED && invoice.getStatus() != InvoiceStatus.PARTIALLY_PAID) {
                throw new BadRequestException("Invoice is not payable. Current status: " + invoice.getStatus());
            }
            
            // Validate payment currency matches invoice currency
            if (!invoice.getCurrency().getId().equals(dto.getCurrencyId())) {
                throw new BadRequestException("Payment currency must match invoice currency. Invoice currency: " + 
                        invoice.getCurrency().getCode() + ", Payment currency: " + dto.getCurrencyId());
            }
            
            // Validate payment does not exceed balance
            if (dto.getAmount().compareTo(invoice.getBalanceAmount()) > 0) {
                throw new BadRequestException("Payment amount exceeds invoice balance. Balance: " + 
                        invoice.getBalanceAmount() + ", Payment amount: " + dto.getAmount());
            }
        }

        StudentFee studentFee = null;
        if (dto.getStudentFeeId() != null) {
            studentFee = studentFeeRepository.findById(dto.getStudentFeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student fee not found with ID: " + dto.getStudentFeeId()));
            
            // Validate payment currency matches student fee currency
            if (!studentFee.getCurrency().getId().equals(dto.getCurrencyId())) {
                throw new BadRequestException("Payment currency must match student fee currency");
            }
        }

        // Check for duplicate reference number
        if (dto.getReferenceNumber() != null && !dto.getReferenceNumber().isEmpty()) {
            if (paymentRepository.findByReferenceNumber(dto.getReferenceNumber()).isPresent()) {
                throw new ConflictException("Payment with reference number already exists: " + dto.getReferenceNumber());
            }
        }

        User receivedBy = null;
        if (dto.getReceivedBy() != null) {
            receivedBy = userRepository.findById(dto.getReceivedBy())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + dto.getReceivedBy()));
        }

        Currency currency = currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId()));

        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setInvoice(invoice);
        payment.setStudentFee(studentFee);
        payment.setAmount(dto.getAmount());
        payment.setCurrency(currency);
        payment.setDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setReferenceNumber(dto.getReferenceNumber());
        payment.setProvider(dto.getProvider());
        payment.setMobileNumber(dto.getMobileNumber());
        payment.setBankName(dto.getBankName());
        payment.setAccountName(dto.getAccountName());
        payment.setTerminalId(dto.getTerminalId());
        payment.setCardLastFour(dto.getCardLastFour());
        payment.setClientTransactionId(dto.getClientTransactionId());
        payment.setReceivedBy(receivedBy);
        payment.setNotes(dto.getNotes());
        payment.setPaymentStatus(PaymentStatus.PAID);
        
        // Set sync source
        if (syncSource != null) {
            payment.setSyncSource(syncSource);
        }

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created successfully with ID: {}", savedPayment.getId());

        // Update invoice balance if linked
        if (invoice != null) {
            invoice.setAmountPaid(invoice.getAmountPaid().add(dto.getAmount()));
            invoice.setBalanceAmount(invoice.getBalanceAmount().subtract(dto.getAmount()));
            
            // Update invoice status
            if (invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
                invoice.setStatus(InvoiceStatus.PAID);
                invoice.setBalanceAmount(BigDecimal.ZERO);
            } else {
                invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
            }
            invoiceRepository.save(invoice);
        }

        // Update student fee payment status if linked
        if (studentFee != null) {
            studentFeeService.updateStudentFeePayment(studentFee.getId(), dto.getAmount().doubleValue());
        }

        // Generate receipt for successful payment
        ReceiptResponseDto receipt = null;
        try {
            receipt = receiptService.generateReceipt(savedPayment.getId(), 
                    receivedBy != null ? receivedBy.getId().toString() : null);
            log.info("Receipt generated successfully for payment: {}", savedPayment.getId());
        } catch (Exception e) {
            log.error("Failed to generate receipt for payment {}: {}", savedPayment.getId(), e.getMessage());
            // Don't fail the payment if receipt generation fails
        }

        PaymentResponseDto response = toResponseDto(savedPayment);
        if (receipt != null) {
            response.setReceiptId(UUID.fromString(receipt.getId()));
            response.setReceiptNumber(receipt.getReceiptNumber());
        }
        
        // Queue for sync if created from client
        if (payment.getSyncSource() == SyncSource.CLIENT) {
            queuePaymentForSync(savedPayment, ActionType.CREATE);
        }
        
        return response;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public PaymentResponseDto getPaymentById(UUID id) {
        log.info("Fetching payment with ID: {}", id);
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + id));
        return toResponseDto(payment);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<PaymentResponseDto> getPaymentsByStudent(UUID studentId) {
        log.info("Fetching payments for student: {}", studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        List<Payment> payments = paymentRepository.findByStudent(student);
        return payments.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public Page<PaymentResponseDto> getAllPayments(Pageable pageable) {
        log.info("Fetching all payments with pagination");
        Page<Payment> payments = paymentRepository.findAll(pageable);
        return payments.map(this::toResponseDto);
    }

    public List<PaymentResponseDto> getPaymentsByDate(LocalDate paymentDate) {
        log.info("Fetching payments for date: {}", paymentDate);
        List<Payment> payments = paymentRepository.findByDate(paymentDate);
        return payments.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<PaymentResponseDto> getPaymentsByMethod(PaymentMethod paymentMethod) {
        log.info("Fetching payments with method: {}", paymentMethod);
        List<Payment> payments = paymentRepository.findByPaymentMethod(paymentMethod);
        return payments.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<PaymentResponseDto> getPaymentsBetweenDates(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching payments between {} and {}", startDate, endDate);
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        return payments.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public PaymentResponseDto reversePayment(UUID paymentId, String reason, UUID authorizedBy) {
        log.info("Reversing payment with ID: {} by user: {}", paymentId, authorizedBy);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        // Validate payment can be reversed
        if (payment.getPaymentStatus() != PaymentStatus.PAID) {
            throw new BadRequestException("Only paid payments can be reversed. Current status: " + payment.getPaymentStatus());
        }

        // Get the user reversing the payment
        User reversingUser = userRepository.findById(authorizedBy)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + authorizedBy));

        // Reverse invoice balance if linked
        if (payment.getInvoice() != null) {
            Invoice invoice = payment.getInvoice();
            invoice.setAmountPaid(invoice.getAmountPaid().subtract(payment.getAmount()));
            invoice.setBalanceAmount(invoice.getBalanceAmount().add(payment.getAmount()));
            
            // Update invoice status
            if (invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) > 0) {
                if (invoice.getAmountPaid().compareTo(BigDecimal.ZERO) == 0) {
                    invoice.setStatus(InvoiceStatus.ISSUED);
                } else {
                    invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
                }
            }
            invoiceRepository.save(invoice);
            log.info("Invoice balance updated for reversal: {}", invoice.getId());
        }

        // Reverse student fee payment status if linked
        if (payment.getStudentFee() != null) {
            StudentFee studentFee = payment.getStudentFee();
            studentFee.setPaidAmount(studentFee.getPaidAmount().subtract(payment.getAmount()));
            studentFee.setBalanceAmount(studentFee.getBalanceAmount().add(payment.getAmount()));
            
            // Update payment status
            if (studentFee.getBalanceAmount().compareTo(studentFee.getTotalAmount()) >= 0) {
                studentFee.setPaymentStatus(com.sicmss.finance.entity.PaymentStatus.UNPAID);
            } else {
                studentFee.setPaymentStatus(com.sicmss.finance.entity.PaymentStatus.PARTIAL);
            }
            studentFeeRepository.save(studentFee);
            log.info("Student fee balance updated for reversal: {}", studentFee.getId());
        }

        // Update payment status to reversed
        payment.setPaymentStatus(PaymentStatus.REVERSED);
        payment.setNotes((payment.getNotes() != null ? payment.getNotes() + "\n" : "") + 
                "[REVERSED on " + LocalDate.now() + " by " + reversingUser.getFirstName() + " " + reversingUser.getLastName() + 
                ". Reason: " + reason + "]");
        
        Payment reversedPayment = paymentRepository.save(payment);
        log.info("Payment reversed successfully with ID: {}", reversedPayment.getId());

        return toResponseDto(reversedPayment);
    }

    private PaymentResponseDto toResponseDto(Payment payment) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setId(payment.getId());
        dto.setStudentId(payment.getStudent().getId());
        dto.setStudentName(payment.getStudent().getFirstName() + " " + payment.getStudent().getLastName());
        dto.setStudentIdNumber(payment.getStudent().getStudentId());
        
        if (payment.getInvoice() != null) {
            dto.setInvoiceId(payment.getInvoice().getId());
            dto.setInvoiceNumber(payment.getInvoice().getInvoiceNumber());
        }
        
        if (payment.getStudentFee() != null) {
            dto.setStudentFeeId(payment.getStudentFee().getId());
        }
        
        dto.setAmount(payment.getAmount());
        if (payment.getCurrency() != null) {
            dto.setCurrencyId(payment.getCurrency().getId());
            dto.setCurrencyCode(payment.getCurrency().getCode());
            dto.setCurrencySymbol(payment.getCurrency().getSymbol());
        }
        dto.setPaymentDate(payment.getDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setReferenceNumber(payment.getReferenceNumber());
        
        if (payment.getReceivedBy() != null) {
            dto.setReceivedById(payment.getReceivedBy().getId());
            dto.setReceivedByName(payment.getReceivedBy().getFirstName() + " " + payment.getReceivedBy().getLastName());
        }
        
        dto.setNotes(payment.getNotes());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        
        // Add sync fields
        if (payment.getSyncVersion() != null) {
            dto.setSyncVersion(payment.getSyncVersion());
        }
        if (payment.getSyncSource() != null) {
            dto.setSyncSource(payment.getSyncSource());
        }
        if (payment.getLastSyncedAt() != null) {
            dto.setLastSyncedAt(payment.getLastSyncedAt().toString());
        }
        
        return dto;
    }

    /**
     * Queue payment for synchronization.
     */
    private void queuePaymentForSync(Payment payment, ActionType actionType) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("id", payment.getId().toString());
            payload.put("studentId", payment.getStudent().getId().toString());
            payload.put("amount", payment.getAmount().toString());
            payload.put("currencyId", payment.getCurrency().getId().toString());
            payload.put("paymentDate", payment.getDate().toString());
            payload.put("paymentMethod", payment.getPaymentMethod().toString());
            payload.put("referenceNumber", payment.getReferenceNumber());
            payload.put("notes", payment.getNotes());
            payload.put("paymentStatus", payment.getPaymentStatus().toString());
            if (payment.getInvoice() != null) {
                payload.put("invoiceId", payment.getInvoice().getId().toString());
            }
            if (payment.getStudentFee() != null) {
                payload.put("studentFeeId", payment.getStudentFee().getId().toString());
            }
            if (payment.getReceivedBy() != null) {
                payload.put("receivedBy", payment.getReceivedBy().getId().toString());
            }
            payload.put("syncVersion", payment.getSyncVersion());

            SyncQueue syncQueue = new SyncQueue(
                "PAYMENT",
                payment.getId().toString(),
                actionType,
                objectMapper.writeValueAsString(payload)
            );
            syncQueue.setSyncStatus(SyncStatus.COMPLETED); // Already saved to DB
            syncQueue.setProcessedAt(java.time.LocalDateTime.now());

            syncQueueRepository.save(syncQueue);
            log.info("Payment queued for sync: {} action: {}", payment.getId(), actionType);

        } catch (Exception e) {
            log.error("Failed to queue payment for sync: {}", payment.getId(), e);
        }
    }
}
