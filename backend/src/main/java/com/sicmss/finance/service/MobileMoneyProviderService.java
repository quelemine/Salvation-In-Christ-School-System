package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.MobileMoneyProviderCreateDto;
import com.sicmss.finance.dto.MobileMoneyProviderResponseDto;
import com.sicmss.finance.entity.MobileMoneyProvider;
import com.sicmss.finance.repository.MobileMoneyProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for Mobile Money provider operations.
 */
@Service
@Transactional
public class MobileMoneyProviderService {

    private static final Logger log = LoggerFactory.getLogger(MobileMoneyProviderService.class);

    private final MobileMoneyProviderRepository mobileMoneyProviderRepository;

    public MobileMoneyProviderService(MobileMoneyProviderRepository mobileMoneyProviderRepository) {
        this.mobileMoneyProviderRepository = mobileMoneyProviderRepository;
    }

    /**
     * Create Mobile Money provider.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public MobileMoneyProviderResponseDto createProvider(MobileMoneyProviderCreateDto dto) {
        log.info("Creating Mobile Money provider: {}", dto.getName());

        if (mobileMoneyProviderRepository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Mobile Money provider code already exists");
        }

        MobileMoneyProvider provider = new MobileMoneyProvider();
        provider.setName(dto.getName());
        provider.setCode(dto.getCode());
        provider.setIsActive(dto.getIsActive());
        provider.setDescription(dto.getDescription());

        MobileMoneyProvider saved = mobileMoneyProviderRepository.save(provider);
        log.info("Mobile Money provider created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get provider by ID.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public MobileMoneyProviderResponseDto getProviderById(UUID id) {
        MobileMoneyProvider provider = mobileMoneyProviderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mobile Money provider not found"));
        return toResponseDto(provider);
    }

    /**
     * Get all active providers.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<MobileMoneyProviderResponseDto> getActiveProviders() {
        List<MobileMoneyProvider> providers = mobileMoneyProviderRepository.findByIsActiveTrue();
        return providers.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Convert entity to DTO.
     */
    private MobileMoneyProviderResponseDto toResponseDto(MobileMoneyProvider provider) {
        MobileMoneyProviderResponseDto dto = new MobileMoneyProviderResponseDto();
        dto.setId(provider.getId());
        dto.setName(provider.getName());
        dto.setCode(provider.getCode());
        dto.setIsActive(provider.getIsActive());
        dto.setDescription(provider.getDescription());
        dto.setCreatedAt(provider.getCreatedAt() != null ? provider.getCreatedAt().toString() : null);
        dto.setUpdatedAt(provider.getUpdatedAt() != null ? provider.getUpdatedAt().toString() : null);
        return dto;
    }
}
