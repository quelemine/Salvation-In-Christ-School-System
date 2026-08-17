package com.sicmss.finance.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.InvoiceCreateDto;
import com.sicmss.finance.dto.InvoiceResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Invoice;
import com.sicmss.finance.entity.InvoiceItem;
import com.sicmss.finance.entity.InvoiceStatus;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.InvoiceRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for Invoice operations.
 */
@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    private final InvoiceRepository invoiceRepository;
    private final StudentRepository studentRepository;
    private final CurrencyRepository currencyRepository;
    private final AcademicYearRepository academicYearRepository;
    private final StudentFeeRepository studentFeeRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            StudentRepository studentRepository,
            CurrencyRepository currencyRepository,
            AcademicYearRepository academicYearRepository,
            StudentFeeRepository studentFeeRepository) {
        this.invoiceRepository = invoiceRepository;
        this.studentRepository = studentRepository;
        this.currencyRepository = currencyRepository;
        this.academicYearRepository = academicYearRepository;
        this.studentFeeRepository = studentFeeRepository;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public InvoiceResponseDto createInvoice(InvoiceCreateDto dto) {
        log.info("Creating invoice with number: {}", dto.getInvoiceNumber());

        if (invoiceRepository.findByInvoiceNumber(dto.getInvoiceNumber()).isPresent()) {
            throw new ConflictException("Invoice number already exists: " + dto.getInvoiceNumber());
        }

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        Currency currency = currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId()));

        AcademicYear academicYear = null;
        if (dto.getAcademicYearId() != null) {
            academicYear = academicYearRepository.findById(dto.getAcademicYearId())
                    .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + dto.getAcademicYearId()));
        }

        Invoice invoice = new Invoice();
        invoice.setStudent(student);
        invoice.setAcademicYear(academicYear);
        invoice.setTerm(dto.getTerm());
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setCurrency(currency);
        invoice.setInvoiceDate(dto.getInvoiceDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setNotes(dto.getNotes());

        // Calculate subtotal from items
        BigDecimal subtotal = BigDecimal.ZERO;
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (InvoiceCreateDto.InvoiceItemDto itemDto : dto.getItems()) {
                InvoiceItem item = new InvoiceItem();
                item.setDescription(itemDto.getDescription());
                item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1);
                item.setUnitPrice(itemDto.getUnitPrice());
                
                // Calculate line total
                BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                item.setLineTotal(lineTotal);
                
                // Link to student fee if provided
                if (itemDto.getStudentFeeId() != null) {
                    StudentFee studentFee = studentFeeRepository.findById(itemDto.getStudentFeeId())
                            .orElseThrow(() -> new ResourceNotFoundException("Student fee not found with ID: " + itemDto.getStudentFeeId()));
                    item.setStudentFee(studentFee);
                }
                
                invoice.addItem(item);
                subtotal = subtotal.add(lineTotal);
            }
        }
        invoice.setSubtotal(subtotal);

        // Apply discounts, scholarships, waivers
        BigDecimal discountAmount = dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal scholarshipAmount = dto.getScholarshipAmount() != null ? dto.getScholarshipAmount() : BigDecimal.ZERO;
        BigDecimal waiverAmount = dto.getWaiverAmount() != null ? dto.getWaiverAmount() : BigDecimal.ZERO;

        invoice.setDiscountAmount(discountAmount);
        invoice.setScholarshipAmount(scholarshipAmount);
        invoice.setWaiverAmount(waiverAmount);

        // Calculate net amount: subtotal - discounts - scholarships - waivers
        BigDecimal netAmount = subtotal.subtract(discountAmount).subtract(scholarshipAmount).subtract(waiverAmount);
        invoice.setNetAmount(netAmount);
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalanceAmount(netAmount);

        Invoice savedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice created successfully with ID: {}", savedInvoice.getId());

        return toResponseDto(savedInvoice);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public InvoiceResponseDto getInvoiceById(UUID id) {
        log.info("Fetching invoice with ID: {}", id);
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + id));
        return toResponseDto(invoice);
    }

    public InvoiceResponseDto getInvoiceByNumber(String invoiceNumber) {
        log.info("Fetching invoice with number: {}", invoiceNumber);
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with number: " + invoiceNumber));
        return toResponseDto(invoice);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<InvoiceResponseDto> getInvoicesByStudent(UUID studentId) {
        log.info("Fetching invoices for student: {}", studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        List<Invoice> invoices = invoiceRepository.findByStudent(student);
        return invoices.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public Page<InvoiceResponseDto> getAllInvoices(Pageable pageable) {
        log.info("Fetching all invoices with pagination");
        Page<Invoice> invoices = invoiceRepository.findAll(pageable);
        return invoices.map(this::toResponseDto);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<InvoiceResponseDto> getInvoicesByStatus(InvoiceStatus status) {
        log.info("Fetching invoices with status: {}", status);
        List<Invoice> invoices = invoiceRepository.findByStatus(status);
        return invoices.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<InvoiceResponseDto> getOverdueInvoices() {
        log.info("Fetching overdue invoices");
        List<Invoice> invoices = invoiceRepository.findOverdueInvoices(LocalDate.now(), InvoiceStatus.ISSUED);
        return invoices.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public InvoiceResponseDto issueInvoice(UUID id) {
        log.info("Issuing invoice with ID: {}", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + id));

        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new ConflictException("Only draft invoices can be issued");
        }

        invoice.setStatus(InvoiceStatus.ISSUED);
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice issued successfully with ID: {}", updatedInvoice.getId());

        return toResponseDto(updatedInvoice);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public InvoiceResponseDto markInvoiceAsPaid(UUID id) {
        log.info("Marking invoice as paid with ID: {}", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + id));

        if (invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice marked as paid successfully with ID: {}", updatedInvoice.getId());

        return toResponseDto(updatedInvoice);
    }

    @Transactional
    public InvoiceResponseDto cancelInvoice(UUID id) {
        log.info("Cancelling invoice with ID: {}", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + id));

        invoice.setStatus(InvoiceStatus.CANCELLED);
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice cancelled successfully with ID: {}", updatedInvoice.getId());

        return toResponseDto(updatedInvoice);
    }

    private InvoiceResponseDto toResponseDto(Invoice invoice) {
        InvoiceResponseDto dto = new InvoiceResponseDto();
        dto.setId(invoice.getId());
        dto.setStudentId(invoice.getStudent().getId());
        dto.setStudentName(invoice.getStudent().getFirstName() + " " + invoice.getStudent().getLastName());
        dto.setStudentIdNumber(invoice.getStudent().getStudentId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setDiscountAmount(invoice.getDiscountAmount());
        dto.setScholarshipAmount(invoice.getScholarshipAmount());
        dto.setWaiverAmount(invoice.getWaiverAmount());
        dto.setNetAmount(invoice.getNetAmount());
        dto.setAmountPaid(invoice.getAmountPaid());
        dto.setBalanceAmount(invoice.getBalanceAmount());
        if (invoice.getCurrency() != null) {
            dto.setCurrencyId(invoice.getCurrency().getId());
            dto.setCurrencyCode(invoice.getCurrency().getCode());
            dto.setCurrencySymbol(invoice.getCurrency().getSymbol());
        }
        dto.setInvoiceDate(invoice.getInvoiceDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setStatus(invoice.getStatus());
        dto.setNotes(invoice.getNotes());
        
        // Map invoice items
        List<InvoiceResponseDto.InvoiceItemResponseDto> itemDtos = new ArrayList<>();
        for (InvoiceItem item : invoice.getItems()) {
            InvoiceResponseDto.InvoiceItemResponseDto itemDto = new InvoiceResponseDto.InvoiceItemResponseDto();
            itemDto.setId(item.getId());
            itemDto.setStudentFeeId(item.getStudentFee() != null ? item.getStudentFee().getId() : null);
            itemDto.setDescription(item.getDescription());
            itemDto.setQuantity(item.getQuantity());
            itemDto.setUnitPrice(item.getUnitPrice());
            itemDto.setLineTotal(item.getLineTotal());
            itemDtos.add(itemDto);
        }
        dto.setItems(itemDtos);
        
        dto.setCreatedAt(invoice.getCreatedAt());
        dto.setUpdatedAt(invoice.getUpdatedAt());
        return dto;
    }
}
