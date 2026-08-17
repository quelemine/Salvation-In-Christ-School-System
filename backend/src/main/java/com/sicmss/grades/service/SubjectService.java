package com.sicmss.grades.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.grades.dto.SubjectCreateDto;
import com.sicmss.grades.dto.SubjectResponseDto;
import com.sicmss.grades.entity.Subject;
import com.sicmss.grades.repository.SubjectRepository;
import com.sicmss.school.entity.Department;
import com.sicmss.school.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for subject operations.
 */
@Service
@Transactional
public class SubjectService {

    private static final Logger log = LoggerFactory.getLogger(SubjectService.class);

    private final SubjectRepository subjectRepository;
    private final DepartmentRepository departmentRepository;

    public SubjectService(SubjectRepository subjectRepository, DepartmentRepository departmentRepository) {
        this.subjectRepository = subjectRepository;
        this.departmentRepository = departmentRepository;
    }

    /**
     * Create subject.
     */
    public SubjectResponseDto createSubject(SubjectCreateDto dto) {
        log.info("Creating subject: {}", dto.getName());

        if (subjectRepository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Subject code already exists");
        }

        Subject subject = new Subject();
        subject.setName(dto.getName());
        subject.setCode(dto.getCode());
        subject.setDescription(dto.getDescription());
        subject.setIsActive(dto.getIsActive());

        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(UUID.fromString(dto.getDepartmentId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            subject.setDepartment(department);
        }

        Subject saved = subjectRepository.save(subject);
        log.info("Subject created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get subject by ID.
     */
    public SubjectResponseDto getSubjectById(UUID id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        return toResponseDto(subject);
    }

    /**
     * Get all subjects.
     */
    public List<SubjectResponseDto> getAllSubjects() {
        List<Subject> subjects = subjectRepository.findAll();
        return subjects.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get active subjects.
     */
    public List<SubjectResponseDto> getActiveSubjects() {
        List<Subject> subjects = subjectRepository.findByIsActiveTrue();
        return subjects.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get subjects by department.
     */
    public List<SubjectResponseDto> getSubjectsByDepartment(UUID departmentId) {
        List<Subject> subjects = subjectRepository.findByDepartmentId(departmentId);
        return subjects.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Delete subject.
     */
    public void deleteSubject(UUID id) {
        log.info("Deleting subject: {}", id);
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        subjectRepository.delete(subject);
        log.info("Subject deleted successfully: {}", id);
    }

    /**
     * Convert entity to DTO.
     */
    private SubjectResponseDto toResponseDto(Subject subject) {
        SubjectResponseDto dto = new SubjectResponseDto();
        dto.setId(subject.getId().toString());
        dto.setName(subject.getName());
        dto.setCode(subject.getCode());
        dto.setDescription(subject.getDescription());
        dto.setIsActive(subject.getIsActive());
        if (subject.getDepartment() != null) {
            dto.setDepartmentId(subject.getDepartment().getId().toString());
            dto.setDepartmentName(subject.getDepartment().getName());
        }
        dto.setCreatedAt(subject.getCreatedAt().toString());
        dto.setUpdatedAt(subject.getUpdatedAt().toString());
        return dto;
    }
}
