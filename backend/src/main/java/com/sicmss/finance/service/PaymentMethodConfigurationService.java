package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.PaymentMethodConfigurationCreateDto;
import com.sicmss.finance.dto.PaymentMethodConfigurationResponseDto;
import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.entity.PaymentMethodConfiguration;
import com.sicmss.finance.repository.PaymentMethodConfigurationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for payment method configuration operations.
 */
@Service
@Transactional
public class PaymentMethodConfigurationService {

    private static final Logger log = LoggerFactory.getLogger(PaymentMethodConfigurationService.class);

    private final PaymentMethodConfigurationRepository paymentMethodConfigurationRepository;

    public PaymentMethodConfigurationService(PaymentMethodConfigurationRepository paymentMethodConfigurationRepository) {
        this.paymentMethodConfigurationRepository = paymentMethodConfigurationRepository;
    }

    /**
     * Create or update payment method configuration.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public PaymentMethodConfigurationResponseDto createOrUpdateConfiguration(PaymentMethodConfigurationCreateDto dto) {
        log.info("Creating/updating payment method configuration for: {}", dto.getPaymentMethod());

        // Check if configuration already exists
        var existingConfig = paymentMethodConfigurationRepository.findByPaymentMethod(dto.getPaymentMethod());

        if (existingConfig.isPresent()) {
            // Update existing configuration
            PaymentMethodConfiguration config = existingConfig.get();
            updateConfigurationFromDto(config, dto);
            PaymentMethodConfiguration saved = paymentMethodConfigurationRepository.save(config);
            log.info("Payment method configuration updated successfully: {}", saved.getId());
            return toResponseDto(saved);
        } else {
            // Create new configuration
            PaymentMethodConfiguration config = new PaymentMethodConfiguration();
            config.setPaymentMethod(dto.getPaymentMethod());
            updateConfigurationFromDto(config, dto);
            PaymentMethodConfiguration saved = paymentMethodConfigurationRepository.save(config);
            log.info("Payment method configuration created successfully: {}", saved.getId());
            return toResponseDto(saved);
        }
    }

    /**
     * Get payment method configuration by payment method.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public PaymentMethodConfigurationResponseDto getConfigurationByPaymentMethod(PaymentMethod paymentMethod) {
        log.info("Fetching payment method configuration for: {}", paymentMethod);
        PaymentMethodConfiguration config = paymentMethodConfigurationRepository.findByPaymentMethod(paymentMethod)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method configuration not found for: " + paymentMethod));
        return toResponseDto(config);
    }

    /**
     * Get all payment method configurations.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<PaymentMethodConfigurationResponseDto> getAllConfigurations() {
        log.info("Fetching all payment method configurations");
        List<PaymentMethodConfiguration> configs = paymentMethodConfigurationRepository.findAllByOrderByPaymentMethodAsc();
        return configs.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get enabled payment method configurations.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<PaymentMethodConfigurationResponseDto> getEnabledConfigurations() {
        log.info("Fetching enabled payment method configurations");
        List<PaymentMethodConfiguration> configs = paymentMethodConfigurationRepository.findByIsEnabled(true);
        return configs.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Enable payment method.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public PaymentMethodConfigurationResponseDto enablePaymentMethod(PaymentMethod paymentMethod) {
        log.info("Enabling payment method: {}", paymentMethod);
        PaymentMethodConfiguration config = paymentMethodConfigurationRepository.findByPaymentMethod(paymentMethod)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method configuration not found for: " + paymentMethod));
        config.setIsEnabled(true);
        PaymentMethodConfiguration saved = paymentMethodConfigurationRepository.save(config);
        log.info("Payment method enabled successfully: {}", paymentMethod);
        return toResponseDto(saved);
    }

    /**
     * Disable payment method.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public PaymentMethodConfigurationResponseDto disablePaymentMethod(PaymentMethod paymentMethod) {
        log.info("Disabling payment method: {}", paymentMethod);
        PaymentMethodConfiguration config = paymentMethodConfigurationRepository.findByPaymentMethod(paymentMethod)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method configuration not found for: " + paymentMethod));
        config.setIsEnabled(false);
        PaymentMethodConfiguration saved = paymentMethodConfigurationRepository.save(config);
        log.info("Payment method disabled successfully: {}", paymentMethod);
        return toResponseDto(saved);
    }

    /**
     * Delete payment method configuration.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public void deleteConfiguration(UUID id) {
        log.info("Deleting payment method configuration: {}", id);
        PaymentMethodConfiguration config = paymentMethodConfigurationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method configuration not found with ID: " + id));
        paymentMethodConfigurationRepository.delete(config);
        log.info("Payment method configuration deleted successfully: {}", id);
    }

    /**
     * Update configuration from DTO.
     */
    private void updateConfigurationFromDto(PaymentMethodConfiguration config, PaymentMethodConfigurationCreateDto dto) {
        config.setIsEnabled(dto.getIsEnabled());
        config.setDisplayName(dto.getDisplayName());
        config.setDescription(dto.getDescription());
        config.setRequiresReference(dto.getRequiresReference());
        config.setMinimumAmount(dto.getMinimumAmount());
        config.setMaximumAmount(dto.getMaximumAmount());
        config.setProcessingFeePercentage(dto.getProcessingFeePercentage());
        config.setFixedProcessingFee(dto.getFixedProcessingFee());
        config.setConfigurationData(dto.getConfigurationData());

        // Validate amounts
        if (config.getMinimumAmount() != null && config.getMaximumAmount() != null) {
            if (config.getMinimumAmount().compareTo(config.getMaximumAmount()) > 0) {
                throw new BadRequestException("Minimum amount cannot be greater than maximum amount");
            }
        }
    }

    /**
     * Convert entity to DTO.
     */
    private PaymentMethodConfigurationResponseDto toResponseDto(PaymentMethodConfiguration config) {
        PaymentMethodConfigurationResponseDto dto = new PaymentMethodConfigurationResponseDto();
        dto.setId(config.getId());
        dto.setPaymentMethod(config.getPaymentMethod());
        dto.setIsEnabled(config.getIsEnabled());
        dto.setDisplayName(config.getDisplayName());
        dto.setDescription(config.getDescription());
        dto.setRequiresReference(config.getRequiresReference());
        dto.setMinimumAmount(config.getMinimumAmount());
        dto.setMaximumAmount(config.getMaximumAmount());
        dto.setProcessingFeePercentage(config.getProcessingFeePercentage());
        dto.setFixedProcessingFee(config.getFixedProcessingFee());
        dto.setConfigurationData(config.getConfigurationData());
        dto.setCreatedAt(config.getCreatedAt());
        dto.setUpdatedAt(config.getUpdatedAt());
        return dto;
    }
}
