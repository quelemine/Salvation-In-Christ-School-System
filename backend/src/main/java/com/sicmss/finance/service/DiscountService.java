package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.DiscountCreateDto;
import com.sicmss.finance.dto.DiscountResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Discount;
import com.sicmss.finance.entity.DiscountStatus;
import com.sicmss.finance.entity.DiscountType;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.DiscountRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for discount operations.
 */
@Service
@PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
@Transactional
public class DiscountService {

    private static final Logger log = LoggerFactory.getLogger(DiscountService.class);

    private final DiscountRepository discountRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final CurrencyRepository currencyRepository;

    public DiscountService(DiscountRepository discountRepository,
                          StudentRepository studentRepository,
                          UserRepository userRepository,
                          StudentFeeRepository studentFeeRepository,
                          CurrencyRepository currencyRepository) {
        this.discountRepository = discountRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Create discount.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public DiscountResponseDto createDiscount(DiscountCreateDto dto) {
        log.info("Creating discount for student: {}", dto.getStudentId());

        if (dto.getDiscountType() == DiscountType.FIXED_AMOUNT && (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new BadRequestException("Fixed amount discount must be greater than zero");
        }
        if (dto.getDiscountType() == DiscountType.PERCENTAGE && (dto.getPercentage() == null || dto.getPercentage().compareTo(BigDecimal.ZERO) <= 0 || dto.getPercentage().compareTo(new BigDecimal("100")) > 0)) {
            throw new BadRequestException("Percentage discount must be between 0 and 100");
        }

        Discount discount = new Discount();
        discount.setDiscountType(dto.getDiscountType());
        discount.setAmount(dto.getAmount());
        discount.setPercentage(dto.getPercentage());
        discount.setReason(dto.getReason());
        discount.setStatus(dto.getStatus());

        // Set currency if provided
        if (dto.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(dto.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));
            discount.setCurrency(currency);
        }

        if (dto.getStudentId() != null) {
            Student student = studentRepository.findById(dto.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            discount.setStudent(student);
        }

        if (dto.getStudentFeeId() != null) {
            com.sicmss.finance.entity.StudentFee studentFee = studentFeeRepository.findById(dto.getStudentFeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student fee not found"));
            discount.setStudentFee(studentFee);
        }

        if (dto.getCreatedById() != null) {
            UUID createdByUuid = dto.getCreatedById() != null ? UUID.fromString(dto.getCreatedById()) : null;
            User createdBy = userRepository.findById(createdByUuid)
                    .orElse(null);
            discount.setCreatedBy(createdBy);
        }

        Discount saved = discountRepository.save(discount);
        log.info("Discount created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get discount by ID.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public DiscountResponseDto getDiscountById(UUID id) {
        Discount discount = discountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discount not found"));
        return toResponseDto(discount);
    }

    /**
     * Get discounts by student.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<DiscountResponseDto> getDiscountsByStudent(UUID studentId) {
        List<Discount> discounts = discountRepository.findByStudentId(studentId);
        return discounts.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Approve discount.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public DiscountResponseDto approveDiscount(UUID id, UUID approvedBy) {
        log.info("Approving discount: {}", id);
        Discount discount = discountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discount not found"));
        
        discount.setStatus(DiscountStatus.APPROVED);
        discount.setApprovedDate(LocalDate.now());
        
        if (approvedBy != null) {
            User approvedByUser = userRepository.findById(approvedBy)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            discount.setApprovedBy(approvedByUser);
        }

        Discount saved = discountRepository.save(discount);
        log.info("Discount approved successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Convert entity to DTO.
     */
    private DiscountResponseDto toResponseDto(Discount discount) {
        DiscountResponseDto dto = new DiscountResponseDto();
        dto.setId(discount.getId().toString());
        dto.setDiscountType(discount.getDiscountType());
        dto.setAmount(discount.getAmount());
        dto.setPercentage(discount.getPercentage());
        if (discount.getCurrency() != null) {
            dto.setCurrencyId(discount.getCurrency().getId().toString());
            dto.setCurrencyCode(discount.getCurrency().getCode());
            dto.setCurrencySymbol(discount.getCurrency().getSymbol());
        }
        dto.setReason(discount.getReason());
        dto.setStatus(discount.getStatus());
        dto.setApprovedDate(discount.getApprovedDate());
        dto.setCreatedAt(discount.getCreatedAt().toString());
        dto.setUpdatedAt(discount.getUpdatedAt().toString());

        if (discount.getStudent() != null) {
            dto.setStudentId(discount.getStudent().getId().toString());
            dto.setStudentName(discount.getStudent().getFirstName() + " " + discount.getStudent().getLastName());
        }

        if (discount.getStudentFee() != null) {
            dto.setStudentFeeId(discount.getStudentFee().getId().toString());
        }

        if (discount.getApprovedBy() != null) {
            dto.setApprovedById(discount.getApprovedBy().getId().toString());
            dto.setApprovedByName(discount.getApprovedBy().getFirstName() + " " + discount.getApprovedBy().getLastName());
        }

        if (discount.getCreatedBy() != null) {
            dto.setCreatedById(discount.getCreatedBy().getId().toString());
            dto.setCreatedByName(discount.getCreatedBy().getFirstName() + " " + discount.getCreatedBy().getLastName());
        }

        return dto;
    }
}
