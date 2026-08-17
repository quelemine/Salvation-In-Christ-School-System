package com.sicmss.finance.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.FeeCategoryCreateDto;
import com.sicmss.finance.dto.FeeCategoryResponseDto;
import com.sicmss.finance.dto.FeeCategoryUpdateDto;
import com.sicmss.finance.entity.FeeCategory;
import com.sicmss.finance.entity.FeeCategoryStatus;
import com.sicmss.finance.repository.FeeCategoryRepository;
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
 * Service for fee category operations
 */
@Service
public class FeeCategoryService {

    private static final Logger log = LoggerFactory.getLogger(FeeCategoryService.class);

    private final FeeCategoryRepository feeCategoryRepository;

    public FeeCategoryService(FeeCategoryRepository feeCategoryRepository) {
        this.feeCategoryRepository = feeCategoryRepository;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public FeeCategoryResponseDto createFeeCategory(FeeCategoryCreateDto dto) {
        log.info("Creating fee category: {}", dto.getCode());

        if (feeCategoryRepository.existsByCode(dto.getCode())) {
            throw new ConflictException("Fee category code already exists: " + dto.getCode());
        }

        FeeCategory feeCategory = new FeeCategory();
        feeCategory.setCode(dto.getCode());
        feeCategory.setName(dto.getName());
        feeCategory.setDescription(dto.getDescription());
        feeCategory.setStatus(dto.getStatus());

        FeeCategory saved = feeCategoryRepository.save(feeCategory);
        log.info("Fee category created successfully with ID: {}", saved.getId());

        return toResponseDto(saved);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public FeeCategoryResponseDto getFeeCategoryById(UUID id) {
        log.info("Fetching fee category with ID: {}", id);
        FeeCategory feeCategory = feeCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + id));
        return toResponseDto(feeCategory);
    }

    public FeeCategoryResponseDto getFeeCategoryByCode(String code) {
        log.info("Fetching fee category with code: {}", code);
        FeeCategory feeCategory = feeCategoryRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with code: " + code));
        return toResponseDto(feeCategory);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<FeeCategoryResponseDto> getAllFeeCategories() {
        log.info("Fetching all fee categories");
        List<FeeCategory> feeCategories = feeCategoryRepository.findAll();
        return feeCategories.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public Page<FeeCategoryResponseDto> getFeeCategories(Pageable pageable) {
        log.info("Fetching fee categories with pagination");
        Page<FeeCategory> feeCategories = feeCategoryRepository.findAll(pageable);
        return feeCategories.map(this::toResponseDto);
    }

    public List<FeeCategoryResponseDto> getFeeCategoriesByStatus(FeeCategoryStatus status) {
        log.info("Fetching fee categories with status: {}", status);
        List<FeeCategory> feeCategories = feeCategoryRepository.findByStatus(status);
        return feeCategories.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public Page<FeeCategoryResponseDto> searchFeeCategories(String name, FeeCategoryStatus status, Pageable pageable) {
        log.info("Searching fee categories with name: {}, status: {}", name, status);
        Page<FeeCategory> feeCategories = feeCategoryRepository.searchFeeCategories(name, status, pageable);
        return feeCategories.map(this::toResponseDto);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public FeeCategoryResponseDto updateFeeCategory(UUID id, FeeCategoryUpdateDto dto) {
        log.info("Updating fee category with ID: {}", id);

        FeeCategory feeCategory = feeCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + id));

        feeCategory.setName(dto.getName());
        if (dto.getDescription() != null) {
            feeCategory.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            feeCategory.setStatus(dto.getStatus());
        }

        FeeCategory updated = feeCategoryRepository.save(feeCategory);
        log.info("Fee category updated successfully with ID: {}", updated.getId());

        return toResponseDto(updated);
    }

    @Transactional
    public void activateFeeCategory(UUID id) {
        log.info("Activating fee category with ID: {}", id);
        FeeCategory feeCategory = feeCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + id));
        feeCategory.setStatus(FeeCategoryStatus.ACTIVE);
        feeCategoryRepository.save(feeCategory);
        log.info("Fee category activated successfully with ID: {}", id);
    }

    @Transactional
    public void deactivateFeeCategory(UUID id) {
        log.info("Deactivating fee category with ID: {}", id);
        FeeCategory feeCategory = feeCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + id));
        feeCategory.setStatus(FeeCategoryStatus.INACTIVE);
        feeCategoryRepository.save(feeCategory);
        log.info("Fee category deactivated successfully with ID: {}", id);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public void deleteFeeCategory(UUID id) {
        log.info("Deleting fee category with ID: {}", id);
        FeeCategory feeCategory = feeCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee category not found with ID: " + id));
        feeCategoryRepository.delete(feeCategory);
        log.info("Fee category deleted successfully with ID: {}", id);
    }

    private FeeCategoryResponseDto toResponseDto(FeeCategory feeCategory) {
        FeeCategoryResponseDto dto = new FeeCategoryResponseDto();
        dto.setId(feeCategory.getId());
        dto.setCode(feeCategory.getCode());
        dto.setName(feeCategory.getName());
        dto.setDescription(feeCategory.getDescription());
        dto.setStatus(feeCategory.getStatus());
        dto.setCreatedAt(feeCategory.getCreatedAt());
        dto.setUpdatedAt(feeCategory.getUpdatedAt());
        return dto;
    }
}
