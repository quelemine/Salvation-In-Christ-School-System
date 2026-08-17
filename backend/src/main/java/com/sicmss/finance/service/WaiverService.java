package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.WaiverCreateDto;
import com.sicmss.finance.dto.WaiverResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.Waiver;
import com.sicmss.finance.entity.WaiverStatus;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.WaiverRepository;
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
 * Service for waiver operations.
 */
@Service
@PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
@Transactional
public class WaiverService {

    private static final Logger log = LoggerFactory.getLogger(WaiverService.class);

    private final WaiverRepository waiverRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final CurrencyRepository currencyRepository;

    public WaiverService(WaiverRepository waiverRepository,
                        StudentRepository studentRepository,
                        UserRepository userRepository,
                        StudentFeeRepository studentFeeRepository,
                        CurrencyRepository currencyRepository) {
        this.waiverRepository = waiverRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Create waiver.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public WaiverResponseDto createWaiver(WaiverCreateDto dto) {
        log.info("Creating waiver for student: {}", dto.getStudentId());

        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Waiver amount must be greater than zero");
        }

        Waiver waiver = new Waiver();
        waiver.setAmount(dto.getAmount());
        waiver.setReason(dto.getReason());
        waiver.setStatus(dto.getStatus());

        // Set currency if provided
        if (dto.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(dto.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));
            waiver.setCurrency(currency);
        }

        if (dto.getStudentId() != null) {
            Student student = studentRepository.findById(dto.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            waiver.setStudent(student);
        }

        if (dto.getStudentFeeId() != null) {
            com.sicmss.finance.entity.StudentFee studentFee = studentFeeRepository.findById(dto.getStudentFeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student fee not found"));
            waiver.setStudentFee(studentFee);
        }

        if (dto.getCreatedById() != null) {
            User createdBy = userRepository.findById(dto.getCreatedById())
                    .orElse(null);
            waiver.setCreatedBy(createdBy);
        }

        Waiver saved = waiverRepository.save(waiver);
        log.info("Waiver created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get waiver by ID.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public WaiverResponseDto getWaiverById(UUID id) {
        Waiver waiver = waiverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Waiver not found"));
        return toResponseDto(waiver);
    }

    /**
     * Get waivers by student.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<WaiverResponseDto> getWaiversByStudent(UUID studentId) {
        List<Waiver> waivers = waiverRepository.findByStudentId(studentId);
        return waivers.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Approve waiver.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public WaiverResponseDto approveWaiver(UUID id, UUID approvedBy) {
        log.info("Approving waiver: {}", id);
        Waiver waiver = waiverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Waiver not found"));
        
        waiver.setStatus(WaiverStatus.APPROVED);
        waiver.setApprovedDate(LocalDate.now());
        
        if (approvedBy != null) {
            User approvedByUser = userRepository.findById(approvedBy)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            waiver.setApprovedBy(approvedByUser);
        }

        Waiver saved = waiverRepository.save(waiver);
        log.info("Waiver approved successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Convert entity to DTO.
     */
    private WaiverResponseDto toResponseDto(Waiver waiver) {
        WaiverResponseDto dto = new WaiverResponseDto();
        dto.setId(waiver.getId().toString());
        dto.setAmount(waiver.getAmount());
        if (waiver.getCurrency() != null) {
            dto.setCurrencyId(waiver.getCurrency().getId().toString());
            dto.setCurrencyCode(waiver.getCurrency().getCode());
            dto.setCurrencySymbol(waiver.getCurrency().getSymbol());
        }
        dto.setReason(waiver.getReason());
        dto.setStatus(waiver.getStatus());
        dto.setApprovedDate(waiver.getApprovedDate());
        dto.setCreatedAt(waiver.getCreatedAt().toString());
        dto.setUpdatedAt(waiver.getUpdatedAt().toString());

        if (waiver.getStudent() != null) {
            dto.setStudentId(waiver.getStudent().getId().toString());
            dto.setStudentName(waiver.getStudent().getFirstName() + " " + waiver.getStudent().getLastName());
        }

        if (waiver.getStudentFee() != null) {
            dto.setStudentFeeId(waiver.getStudentFee().getId().toString());
        }

        if (waiver.getApprovedBy() != null) {
            dto.setApprovedById(waiver.getApprovedBy().getId().toString());
            dto.setApprovedByName(waiver.getApprovedBy().getFirstName() + " " + waiver.getApprovedBy().getLastName());
        }

        if (waiver.getCreatedBy() != null) {
            dto.setCreatedById(waiver.getCreatedBy().getId().toString());
            dto.setCreatedByName(waiver.getCreatedBy().getFirstName() + " " + waiver.getCreatedBy().getLastName());
        }

        return dto;
    }
}
