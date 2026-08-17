package com.sicmss.finance.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.FeeStructureCreateDto;
import com.sicmss.finance.dto.FeeStructureResponseDto;
import com.sicmss.finance.dto.FeeStructureUpdateDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.FeeCategory;
import com.sicmss.finance.entity.FeeStructure;
import com.sicmss.finance.entity.FeeStructureStatus;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.FeeCategoryRepository;
import com.sicmss.finance.repository.FeeStructureRepository;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.school.repository.ClassRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for FeeStructure operations.
 */
@Service
public class FeeStructureService {

    private static final Logger log = LoggerFactory.getLogger(FeeStructureService.class);

    private final FeeStructureRepository feeStructureRepository;
    private final AcademicYearRepository academicYearRepository;
    private final ClassRepository classRepository;
    private final CurrencyRepository currencyRepository;
    private final FeeCategoryRepository feeCategoryRepository;

    public FeeStructureService(
            FeeStructureRepository feeStructureRepository,
            AcademicYearRepository academicYearRepository,
            ClassRepository classRepository,
            CurrencyRepository currencyRepository,
            FeeCategoryRepository feeCategoryRepository) {
        this.feeStructureRepository = feeStructureRepository;
        this.academicYearRepository = academicYearRepository;
        this.classRepository = classRepository;
        this.currencyRepository = currencyRepository;
        this.feeCategoryRepository = feeCategoryRepository;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public FeeStructureResponseDto createFeeStructure(FeeStructureCreateDto dto) {
        log.info("Creating fee structure: {} for class: {}", dto.getFeeName(), dto.getClassId());

        AcademicYear academicYear = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + dto.getAcademicYearId()));

        SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + dto.getClassId()));

        Currency currency = currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId()));

        FeeCategory feeCategory = null;
        if (dto.getFeeCategoryId() != null) {
            feeCategory = feeCategoryRepository.findById(dto.getFeeCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + dto.getFeeCategoryId()));
        }

        FeeStructure feeStructure = new FeeStructure();
        feeStructure.setAcademicYear(academicYear);
        feeStructure.setSchoolClass(schoolClass);
        feeStructure.setFeeCategory(feeCategory);
        feeStructure.setFeeName(dto.getFeeName());
        feeStructure.setDescription(dto.getDescription());
        feeStructure.setTerm(dto.getTerm());
        feeStructure.setDepartment(dto.getDepartment());
        feeStructure.setDueDate(dto.getDueDate());
        feeStructure.setAmount(dto.getAmount());
        feeStructure.setCurrency(currency);
        feeStructure.setStatus(dto.getStatus());

        FeeStructure savedFeeStructure = feeStructureRepository.save(feeStructure);
        log.info("Fee structure created successfully with ID: {}", savedFeeStructure.getId());

        return toResponseDto(savedFeeStructure);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public FeeStructureResponseDto getFeeStructureById(UUID id) {
        log.info("Fetching fee structure with ID: {}", id);
        FeeStructure feeStructure = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + id));
        return toResponseDto(feeStructure);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<FeeStructureResponseDto> getAllFeeStructures() {
        log.info("Fetching all fee structures");
        List<FeeStructure> feeStructures = feeStructureRepository.findAll();
        return feeStructures.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public Page<FeeStructureResponseDto> getFeeStructures(Pageable pageable) {
        log.info("Fetching fee structures with pagination");
        Page<FeeStructure> feeStructures = feeStructureRepository.findAll(pageable);
        return feeStructures.map(this::toResponseDto);
    }

    public List<FeeStructureResponseDto> getFeeStructuresByAcademicYear(UUID academicYearId) {
        log.info("Fetching fee structures for academic year: {}", academicYearId);
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + academicYearId));
        List<FeeStructure> feeStructures = feeStructureRepository.findByAcademicYear(academicYear);
        return feeStructures.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<FeeStructureResponseDto> getFeeStructuresByClass(UUID classId) {
        log.info("Fetching fee structures for class: {}", classId);
        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + classId));
        List<FeeStructure> feeStructures = feeStructureRepository.findBySchoolClass(schoolClass);
        return feeStructures.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<FeeStructureResponseDto> getFeeStructuresByStatus(FeeStructureStatus status) {
        log.info("Fetching fee structures with status: {}", status);
        List<FeeStructure> feeStructures = feeStructureRepository.findByStatus(status);
        return feeStructures.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public FeeStructureResponseDto updateFeeStructure(UUID id, FeeStructureUpdateDto dto) {
        log.info("Updating fee structure with ID: {}", id);

        FeeStructure feeStructure = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + id));

        if (dto.getFeeName() != null) {
            feeStructure.setFeeName(dto.getFeeName());
        }
        if (dto.getDescription() != null) {
            feeStructure.setDescription(dto.getDescription());
        }
        if (dto.getFeeCategoryId() != null) {
            FeeCategory feeCategory = feeCategoryRepository.findById(dto.getFeeCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + dto.getFeeCategoryId()));
            feeStructure.setFeeCategory(feeCategory);
        }
        if (dto.getTerm() != null) {
            feeStructure.setTerm(dto.getTerm());
        }
        if (dto.getDepartment() != null) {
            feeStructure.setDepartment(dto.getDepartment());
        }
        if (dto.getDueDate() != null) {
            feeStructure.setDueDate(dto.getDueDate());
        }
        if (dto.getAmount() != null) {
            feeStructure.setAmount(dto.getAmount());
        }
        if (dto.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(dto.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId()));
            feeStructure.setCurrency(currency);
        }
        if (dto.getStatus() != null) {
            feeStructure.setStatus(dto.getStatus());
        }

        FeeStructure updatedFeeStructure = feeStructureRepository.save(feeStructure);
        log.info("Fee structure updated successfully with ID: {}", updatedFeeStructure.getId());

        return toResponseDto(updatedFeeStructure);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public void deleteFeeStructure(UUID id) {
        log.info("Deleting fee structure with ID: {}", id);

        FeeStructure feeStructure = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + id));

        feeStructureRepository.delete(feeStructure);
        log.info("Fee structure deleted successfully with ID: {}", id);
    }

    private FeeStructureResponseDto toResponseDto(FeeStructure feeStructure) {
        FeeStructureResponseDto dto = new FeeStructureResponseDto();
        dto.setId(feeStructure.getId());
        dto.setAcademicYearId(feeStructure.getAcademicYear().getId());
        dto.setAcademicYearName(feeStructure.getAcademicYear().getName());
        dto.setClassId(feeStructure.getSchoolClass().getId());
        dto.setClassName(feeStructure.getSchoolClass().getName());
        if (feeStructure.getFeeCategory() != null) {
            dto.setFeeCategoryId(feeStructure.getFeeCategory().getId());
            dto.setFeeCategoryName(feeStructure.getFeeCategory().getName());
        }
        dto.setFeeName(feeStructure.getFeeName());
        dto.setDescription(feeStructure.getDescription());
        dto.setTerm(feeStructure.getTerm());
        dto.setDepartment(feeStructure.getDepartment());
        dto.setDueDate(feeStructure.getDueDate());
        dto.setAmount(feeStructure.getAmount());
        if (feeStructure.getCurrency() != null) {
            dto.setCurrencyId(feeStructure.getCurrency().getId());
            dto.setCurrencyCode(feeStructure.getCurrency().getCode());
            dto.setCurrencySymbol(feeStructure.getCurrency().getSymbol());
        }
        dto.setStatus(feeStructure.getStatus());
        dto.setCreatedAt(feeStructure.getCreatedAt());
        dto.setUpdatedAt(feeStructure.getUpdatedAt());
        return dto;
    }
}
