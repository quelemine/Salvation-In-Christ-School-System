package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.ScholarshipCreateDto;
import com.sicmss.finance.dto.ScholarshipResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.DiscountType;
import com.sicmss.finance.entity.Scholarship;
import com.sicmss.finance.entity.ScholarshipStatus;
import com.sicmss.finance.entity.ScholarshipType;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.ScholarshipRepository;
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
 * Service for scholarship operations.
 */
@Service
@PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
@Transactional
public class ScholarshipService {

    private static final Logger log = LoggerFactory.getLogger(ScholarshipService.class);

    private final ScholarshipRepository scholarshipRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;

    public ScholarshipService(ScholarshipRepository scholarshipRepository,
                            StudentRepository studentRepository,
                            UserRepository userRepository,
                            CurrencyRepository currencyRepository) {
        this.scholarshipRepository = scholarshipRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Create scholarship.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public ScholarshipResponseDto createScholarship(ScholarshipCreateDto dto) {
        log.info("Creating scholarship: {} for student: {}", dto.getName(), dto.getStudentId());

        if (dto.getValueType() == DiscountType.FIXED_AMOUNT && dto.getAmount() == null) {
            throw new BadRequestException("Fixed amount scholarship requires amount");
        }
        if (dto.getValueType() == DiscountType.PERCENTAGE && (dto.getPercentage() == null || dto.getPercentage().compareTo(BigDecimal.ZERO) <= 0 || dto.getPercentage().compareTo(new BigDecimal("100")) > 0)) {
            throw new BadRequestException("Percentage scholarship must be between 0 and 100");
        }
        if (dto.getEndDate() != null && dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        Scholarship scholarship = new Scholarship();
        scholarship.setName(dto.getName());
        scholarship.setScholarshipType(dto.getScholarshipType());
        scholarship.setValueType(dto.getValueType());
        scholarship.setAmount(dto.getAmount());
        scholarship.setPercentage(dto.getPercentage());
        scholarship.setStartDate(dto.getStartDate());
        scholarship.setEndDate(dto.getEndDate());
        scholarship.setReason(dto.getReason());
        scholarship.setStatus(dto.getStatus());

        // Set currency if provided
        if (dto.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(dto.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));
            scholarship.setCurrency(currency);
        }

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        scholarship.setStudent(student);

        if (dto.getCreatedById() != null) {
            UUID createdByUuid = dto.getCreatedById() != null ? UUID.fromString(dto.getCreatedById()) : null;
            User createdBy = userRepository.findById(createdByUuid)
                    .orElse(null);
            scholarship.setCreatedBy(createdBy);
        }

        Scholarship saved = scholarshipRepository.save(scholarship);
        log.info("Scholarship created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get scholarship by ID.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public ScholarshipResponseDto getScholarshipById(UUID id) {
        Scholarship scholarship = scholarshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        return toResponseDto(scholarship);
    }

    /**
     * Get scholarships by student.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<ScholarshipResponseDto> getScholarshipsByStudent(UUID studentId) {
        List<Scholarship> scholarships = scholarshipRepository.findByStudentId(studentId);
        return scholarships.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get active scholarships.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public List<ScholarshipResponseDto> getActiveScholarships() {
        List<Scholarship> scholarships = scholarshipRepository.findActiveScholarships(ScholarshipStatus.ACTIVE, LocalDate.now());
        return scholarships.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Approve scholarship.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public ScholarshipResponseDto approveScholarship(UUID id, UUID approvedBy) {
        log.info("Approving scholarship: {}", id);
        Scholarship scholarship = scholarshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        
        scholarship.setStatus(ScholarshipStatus.APPROVED);
        scholarship.setApprovedDate(LocalDate.now());
        
        if (approvedBy != null) {
            User approvedByUser = userRepository.findById(approvedBy)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            scholarship.setApprovedBy(approvedByUser);
        }

        Scholarship saved = scholarshipRepository.save(scholarship);
        log.info("Scholarship approved successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Activate scholarship.
     */
    public ScholarshipResponseDto activateScholarship(UUID id) {
        log.info("Activating scholarship: {}", id);
        Scholarship scholarship = scholarshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        
        scholarship.setStatus(ScholarshipStatus.ACTIVE);
        Scholarship saved = scholarshipRepository.save(scholarship);
        log.info("Scholarship activated successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Convert entity to DTO.
     */
    private ScholarshipResponseDto toResponseDto(Scholarship scholarship) {
        ScholarshipResponseDto dto = new ScholarshipResponseDto();
        dto.setId(scholarship.getId().toString());
        dto.setName(scholarship.getName());
        dto.setScholarshipType(scholarship.getScholarshipType());
        dto.setValueType(scholarship.getValueType());
        dto.setAmount(scholarship.getAmount());
        dto.setPercentage(scholarship.getPercentage());
        if (scholarship.getCurrency() != null) {
            dto.setCurrencyId(scholarship.getCurrency().getId().toString());
            dto.setCurrencyCode(scholarship.getCurrency().getCode());
            dto.setCurrencySymbol(scholarship.getCurrency().getSymbol());
        }
        dto.setStartDate(scholarship.getStartDate());
        dto.setEndDate(scholarship.getEndDate());
        dto.setReason(scholarship.getReason());
        dto.setStatus(scholarship.getStatus());
        dto.setApprovedDate(scholarship.getApprovedDate());
        dto.setCreatedAt(scholarship.getCreatedAt().toString());
        dto.setUpdatedAt(scholarship.getUpdatedAt().toString());

        if (scholarship.getStudent() != null) {
            dto.setStudentId(scholarship.getStudent().getId().toString());
            dto.setStudentName(scholarship.getStudent().getFirstName() + " " + scholarship.getStudent().getLastName());
        }

        if (scholarship.getApprovedBy() != null) {
            dto.setApprovedById(scholarship.getApprovedBy().getId().toString());
            dto.setApprovedByName(scholarship.getApprovedBy().getFirstName() + " " + scholarship.getApprovedBy().getLastName());
        }

        if (scholarship.getCreatedBy() != null) {
            dto.setCreatedById(scholarship.getCreatedBy().getId().toString());
            dto.setCreatedByName(scholarship.getCreatedBy().getFirstName() + " " + scholarship.getCreatedBy().getLastName());
        }

        return dto;
    }
}
