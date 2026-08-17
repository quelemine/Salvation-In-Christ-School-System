package com.sicmss.school.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.school.dto.AcademicYearCreateDto;
import com.sicmss.school.dto.AcademicYearResponseDto;
import com.sicmss.school.dto.AcademicYearUpdateDto;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.AcademicYearStatus;
import com.sicmss.school.mapper.SchoolMapper;
import com.sicmss.school.repository.AcademicYearRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for AcademicYear operations.
 */
@Service
public class AcademicYearService {

    private static final Logger log = LoggerFactory.getLogger(AcademicYearService.class);

    private final AcademicYearRepository academicYearRepository;
    private final SchoolMapper schoolMapper;

    public AcademicYearService(AcademicYearRepository academicYearRepository, SchoolMapper schoolMapper) {
        this.academicYearRepository = academicYearRepository;
        this.schoolMapper = schoolMapper;
    }

    public AcademicYearResponseDto createAcademicYear(AcademicYearCreateDto dto) {
        log.info("Creating academic year with name: {}", dto.getName());

        if (academicYearRepository.existsByName(dto.getName())) {
            throw new ConflictException("Academic year name already exists: " + dto.getName());
        }

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        if (dto.getStatus() == AcademicYearStatus.ACTIVE && academicYearRepository.existsByStatus(AcademicYearStatus.ACTIVE)) {
            throw new ConflictException("Only one academic year can be active at a time");
        }

        AcademicYear academicYear = schoolMapper.toEntity(dto);
        AcademicYear savedAcademicYear = academicYearRepository.save(academicYear);
        log.info("Academic year created successfully with ID: {}", savedAcademicYear.getId());

        return schoolMapper.toResponseDto(savedAcademicYear);
    }

    public AcademicYearResponseDto getAcademicYearById(UUID id) {
        log.info("Fetching academic year with ID: {}", id);
        AcademicYear academicYear = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + id));
        return schoolMapper.toResponseDto(academicYear);
    }

    public List<AcademicYearResponseDto> getAllAcademicYears() {
        log.info("Fetching all academic years");
        List<AcademicYear> academicYears = academicYearRepository.findAll();
        return academicYears.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public Page<AcademicYearResponseDto> getAcademicYears(Pageable pageable) {
        log.info("Fetching academic years with pagination");
        Page<AcademicYear> academicYears = academicYearRepository.findAll(pageable);
        return academicYears.map(schoolMapper::toResponseDto);
    }

    public AcademicYearResponseDto getActiveAcademicYear() {
        log.info("Fetching active academic year");
        AcademicYear academicYear = academicYearRepository.findByStatus(AcademicYearStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active academic year found"));
        return schoolMapper.toResponseDto(academicYear);
    }

    @Transactional
    public AcademicYearResponseDto updateAcademicYear(UUID id, AcademicYearUpdateDto dto) {
        log.info("Updating academic year with ID: {}", id);

        AcademicYear academicYear = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + id));

        if (dto.getName() != null && !dto.getName().equals(academicYear.getName())) {
            if (academicYearRepository.existsByName(dto.getName())) {
                throw new ConflictException("Academic year name already exists: " + dto.getName());
            }
        }

        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            if (dto.getStartDate().isAfter(dto.getEndDate())) {
                throw new IllegalArgumentException("Start date must be before end date");
            }
        }

        if (dto.getStatus() == AcademicYearStatus.ACTIVE && 
            !AcademicYearStatus.ACTIVE.equals(academicYear.getStatus()) &&
            academicYearRepository.existsByStatus(AcademicYearStatus.ACTIVE)) {
            throw new ConflictException("Only one academic year can be active at a time");
        }

        schoolMapper.updateEntityFromDto(dto, academicYear);
        AcademicYear updatedAcademicYear = academicYearRepository.save(academicYear);
        log.info("Academic year updated successfully with ID: {}", updatedAcademicYear.getId());

        return schoolMapper.toResponseDto(updatedAcademicYear);
    }

    @Transactional
    public void deleteAcademicYear(UUID id) {
        log.info("Deleting academic year with ID: {}", id);

        AcademicYear academicYear = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + id));

        if (academicYear.getStatus() == AcademicYearStatus.ACTIVE) {
            throw new ConflictException("Cannot delete active academic year");
        }

        academicYearRepository.delete(academicYear);
        log.info("Academic year deleted successfully with ID: {}", id);
    }

    @Transactional
    public AcademicYearResponseDto setActiveAcademicYear(UUID id) {
        log.info("Setting academic year as active with ID: {}", id);

        AcademicYear newActiveYear = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + id));

        // Deactivate currently active year
        academicYearRepository.findByStatus(AcademicYearStatus.ACTIVE).ifPresent(currentActive -> {
            currentActive.setStatus(AcademicYearStatus.INACTIVE);
            academicYearRepository.save(currentActive);
        });

        newActiveYear.setStatus(AcademicYearStatus.ACTIVE);
        AcademicYear updatedAcademicYear = academicYearRepository.save(newActiveYear);
        log.info("Academic year set as active successfully with ID: {}", id);

        return schoolMapper.toResponseDto(updatedAcademicYear);
    }
}
