package com.sicmss.finance.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.ExchangeRateCreateDto;
import com.sicmss.finance.dto.ExchangeRateResponseDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.ExchangeRate;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * Service for exchange rate operations.
 */
@Service
@Transactional
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;

    public ExchangeRateService(ExchangeRateRepository exchangeRateRepository, CurrencyRepository currencyRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
        this.currencyRepository = currencyRepository;
    }

    /**
     * Create exchange rate.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public ExchangeRateResponseDto createExchangeRate(ExchangeRateCreateDto dto) {
        log.info("Creating exchange rate: {} to {}", dto.getBaseCurrencyId(), dto.getTargetCurrencyId());

        if (dto.getBaseCurrencyId().equals(dto.getTargetCurrencyId())) {
            throw new BadRequestException("Base currency and target currency cannot be the same");
        }
        if (dto.getRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Exchange rate must be greater than zero");
        }

        Currency baseCurrency = currencyRepository.findById(dto.getBaseCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Base currency not found with ID: " + dto.getBaseCurrencyId()));
        Currency targetCurrency = currencyRepository.findById(dto.getTargetCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Target currency not found with ID: " + dto.getTargetCurrencyId()));

        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setBaseCurrency(baseCurrency);
        exchangeRate.setTargetCurrency(targetCurrency);
        exchangeRate.setRate(dto.getRate());
        exchangeRate.setEffectiveDate(dto.getEffectiveDate());
        exchangeRate.setIsActive(dto.getIsActive());

        ExchangeRate saved = exchangeRateRepository.save(exchangeRate);
        log.info("Exchange rate created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get exchange rate by ID.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public ExchangeRateResponseDto getExchangeRateById(UUID id) {
        ExchangeRate exchangeRate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange rate not found"));
        return toResponseDto(exchangeRate);
    }

    /**
     * Get latest exchange rate for currency pair.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public ExchangeRateResponseDto getLatestExchangeRate(UUID baseCurrencyId, UUID targetCurrencyId) {
        LocalDate today = LocalDate.now();
        Currency base = currencyRepository.findById(baseCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Base currency not found with ID: " + baseCurrencyId));
        Currency target = currencyRepository.findById(targetCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Target currency not found with ID: " + targetCurrencyId));
        List<ExchangeRate> rates = exchangeRateRepository.findLatestExchangeRate(base, target, today);
        
        if (rates.isEmpty()) {
            throw new ResourceNotFoundException("No exchange rate found for " + base.getCode() + " to " + target.getCode());
        }

        return toResponseDto(rates.get(0));
    }

    /**
     * Get all exchange rates for currency pair.
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<ExchangeRateResponseDto> getExchangeRatesByCurrencyPair(UUID baseCurrencyId, UUID targetCurrencyId) {
        Currency base = currencyRepository.findById(baseCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Base currency not found with ID: " + baseCurrencyId));
        Currency target = currencyRepository.findById(targetCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Target currency not found with ID: " + targetCurrencyId));
        List<ExchangeRate> rates = exchangeRateRepository.findByBaseCurrencyAndTargetCurrency(base, target);
        return rates.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Convert amount from one currency to another.
     */
    public BigDecimal convertAmount(BigDecimal amount, String fromCurrencyCode, String toCurrencyCode) {
        if (fromCurrencyCode.equals(toCurrencyCode)) {
            return amount;
        }

        Currency fromCurrency = currencyRepository.findByCode(fromCurrencyCode)
                .orElseThrow(() -> new ResourceNotFoundException("From currency not found with code: " + fromCurrencyCode));
        Currency toCurrency = currencyRepository.findByCode(toCurrencyCode)
                .orElseThrow(() -> new ResourceNotFoundException("To currency not found with code: " + toCurrencyCode));

        ExchangeRateResponseDto rate = getLatestExchangeRate(fromCurrency.getId(), toCurrency.getId());
        return amount.multiply(rate.getRate());
    }

    /**
     * Convert entity to DTO.
     */
    private ExchangeRateResponseDto toResponseDto(ExchangeRate exchangeRate) {
        ExchangeRateResponseDto dto = new ExchangeRateResponseDto();
        dto.setId(exchangeRate.getId());
        dto.setBaseCurrency(exchangeRate.getBaseCurrency().getCode());
        dto.setTargetCurrency(exchangeRate.getTargetCurrency().getCode());
        dto.setRate(exchangeRate.getRate());
        dto.setEffectiveDate(exchangeRate.getEffectiveDate());
        dto.setIsActive(exchangeRate.getIsActive());
        dto.setCreatedAt(exchangeRate.getCreatedAt() != null ? exchangeRate.getCreatedAt().toString() : null);
        dto.setUpdatedAt(exchangeRate.getUpdatedAt() != null ? exchangeRate.getUpdatedAt().toString() : null);
        return dto;
    }
}
