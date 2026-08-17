package com.sicmss.grades.service;

import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.grades.dto.AssessmentCreateDto;
import com.sicmss.grades.dto.AssessmentResponseDto;
import com.sicmss.grades.entity.Assessment;
import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.entity.AssessmentType;
import com.sicmss.grades.repository.AssessmentRepository;
import com.sicmss.grades.repository.SubjectRepository;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for assessment operations.
 */
@Service
@Transactional
public class AssessmentService {

    private static final Logger log = LoggerFactory.getLogger(AssessmentService.class);

    private final AssessmentRepository assessmentRepository;
    private final SubjectRepository subjectRepository;
    private final ClassRepository classRepository;
    private final AcademicYearRepository academicYearRepository;
    private final UserRepository userRepository;

    public AssessmentService(AssessmentRepository assessmentRepository,
                            SubjectRepository subjectRepository,
                            ClassRepository classRepository,
                            AcademicYearRepository academicYearRepository,
                            UserRepository userRepository) {
        this.assessmentRepository = assessmentRepository;
        this.subjectRepository = subjectRepository;
        this.classRepository = classRepository;
        this.academicYearRepository = academicYearRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create assessment.
     */
    public AssessmentResponseDto createAssessment(AssessmentCreateDto dto) {
        log.info("Creating assessment: {}", dto.getTitle());

        com.sicmss.grades.entity.Subject subject = subjectRepository.findById(UUID.fromString(dto.getSubjectId()))
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        com.sicmss.school.entity.SchoolClass schoolClass = classRepository.findById(UUID.fromString(dto.getClassId()))
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        AcademicYear academicYear = academicYearRepository.findById(UUID.fromString(dto.getAcademicYearId()))
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found"));

        if (dto.getMaximumScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Maximum score must be greater than zero");
        }

        if (dto.getWeight().compareTo(BigDecimal.ZERO) < 0 || dto.getWeight().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BadRequestException("Weight must be between 0 and 100");
        }

        Assessment assessment = new Assessment();
        assessment.setSubject(subject);
        assessment.setSchoolClass(schoolClass);
        assessment.setAcademicYear(academicYear);
        assessment.setAssessmentType(dto.getAssessmentType());
        assessment.setTitle(dto.getTitle());
        assessment.setDescription(dto.getDescription());
        assessment.setMaximumScore(dto.getMaximumScore());
        assessment.setWeight(dto.getWeight());
        assessment.setAssessmentDate(dto.getAssessmentDate());
        assessment.setStatus(dto.getStatus());

        if (dto.getCreatedById() != null) {
            User createdBy = userRepository.findById(UUID.fromString(dto.getCreatedById()))
                    .orElse(null);
            assessment.setCreatedBy(createdBy);
        }

        Assessment saved = assessmentRepository.save(assessment);
        log.info("Assessment created successfully: {}", saved.getId());

        return toResponseDto(saved);
    }

    /**
     * Get assessment by ID.
     */
    public AssessmentResponseDto getAssessmentById(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));
        return toResponseDto(assessment);
    }

    /**
     * Get all assessments with pagination.
     */
    public Page<AssessmentResponseDto> getAllAssessments(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Assessment> assessmentPage = assessmentRepository.findAll(pageable);
        return assessmentPage.map(this::toResponseDto);
    }

    /**
     * Get assessments by subject.
     */
    public List<AssessmentResponseDto> getAssessmentsBySubject(UUID subjectId) {
        List<Assessment> assessments = assessmentRepository.findBySubjectId(subjectId);
        return assessments.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get assessments by class.
     */
    public List<AssessmentResponseDto> getAssessmentsByClass(UUID classId) {
        List<Assessment> assessments = assessmentRepository.findByClassId(classId);
        return assessments.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get assessments by class and academic year.
     */
    public List<AssessmentResponseDto> getAssessmentsByClassAndAcademicYear(UUID classId, UUID academicYearId) {
        List<Assessment> assessments = assessmentRepository.findByClassIdAndAcademicYearId(classId, academicYearId);
        return assessments.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get assessments by status.
     */
    public List<AssessmentResponseDto> getAssessmentsByStatus(AssessmentStatus status) {
        List<Assessment> assessments = assessmentRepository.findByStatus(status);
        return assessments.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Update assessment status.
     */
    public AssessmentResponseDto updateAssessmentStatus(UUID id, AssessmentStatus status) {
        log.info("Updating assessment status: {} to {}", id, status);
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));
        assessment.setStatus(status);
        Assessment updated = assessmentRepository.save(assessment);
        log.info("Assessment status updated successfully: {}", updated.getId());
        return toResponseDto(updated);
    }

    /**
     * Delete assessment.
     */
    public void deleteAssessment(UUID id) {
        log.info("Deleting assessment: {}", id);
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));
        assessmentRepository.delete(assessment);
        log.info("Assessment deleted successfully: {}", id);
    }

    /**
     * Convert entity to DTO.
     */
    private AssessmentResponseDto toResponseDto(Assessment assessment) {
        AssessmentResponseDto dto = new AssessmentResponseDto();
        dto.setId(assessment.getId().toString());
        dto.setSubjectId(assessment.getSubject().getId().toString());
        dto.setSubjectName(assessment.getSubject().getName());
        dto.setSubjectCode(assessment.getSubject().getCode());
        dto.setClassId(assessment.getSchoolClass().getId().toString());
        dto.setClassName(assessment.getSchoolClass().getName());
        dto.setAcademicYearId(assessment.getAcademicYear().getId().toString());
        dto.setAcademicYearName(assessment.getAcademicYear().getName());
        dto.setAssessmentType(assessment.getAssessmentType());
        dto.setTitle(assessment.getTitle());
        dto.setDescription(assessment.getDescription());
        dto.setMaximumScore(assessment.getMaximumScore());
        dto.setWeight(assessment.getWeight());
        dto.setAssessmentDate(assessment.getAssessmentDate());
        dto.setStatus(assessment.getStatus());
        if (assessment.getCreatedBy() != null) {
            dto.setCreatedById(assessment.getCreatedBy().getId().toString());
            dto.setCreatedByFirstName(assessment.getCreatedBy().getFirstName());
            dto.setCreatedByLastName(assessment.getCreatedBy().getLastName());
        }
        dto.setCreatedAt(assessment.getCreatedAt().toString());
        dto.setUpdatedAt(assessment.getUpdatedAt().toString());
        return dto;
    }
}
