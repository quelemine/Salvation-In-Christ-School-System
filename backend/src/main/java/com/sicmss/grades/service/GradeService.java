package com.sicmss.grades.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.grades.dto.GradeCreateDto;
import com.sicmss.grades.dto.GradeResponseDto;
import com.sicmss.grades.entity.Assessment;
import com.sicmss.grades.entity.AssessmentStatus;
import com.sicmss.grades.entity.Grade;
import com.sicmss.grades.entity.GradingScale;
import com.sicmss.grades.repository.AssessmentRepository;
import com.sicmss.grades.repository.GradeRepository;
import com.sicmss.grades.repository.GradingScaleRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.sync.entity.SyncQueue;
import com.sicmss.sync.entity.enums.ActionType;
import com.sicmss.sync.entity.enums.SyncStatus;
import com.sicmss.sync.repository.SyncQueueRepository;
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
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for grade operations.
 */
@Service
@Transactional
public class GradeService {

    private static final Logger log = LoggerFactory.getLogger(GradeService.class);

    private final GradeRepository gradeRepository;
    private final AssessmentRepository assessmentRepository;
    private final StudentRepository studentRepository;
    private final GradingScaleRepository gradingScaleRepository;
    private final UserRepository userRepository;
    private final SyncQueueRepository syncQueueRepository;
    private final ObjectMapper objectMapper;

    public GradeService(GradeRepository gradeRepository,
                       AssessmentRepository assessmentRepository,
                       StudentRepository studentRepository,
                       GradingScaleRepository gradingScaleRepository,
                       UserRepository userRepository,
                       SyncQueueRepository syncQueueRepository,
                       ObjectMapper objectMapper) {
        this.gradeRepository = gradeRepository;
        this.assessmentRepository = assessmentRepository;
        this.studentRepository = studentRepository;
        this.gradingScaleRepository = gradingScaleRepository;
        this.userRepository = userRepository;
        this.syncQueueRepository = syncQueueRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Create grade.
     */
    public GradeResponseDto createGrade(GradeCreateDto dto) {
        log.info("Creating grade for student: {}, assessment: {}", dto.getStudentId(), dto.getAssessmentId());

        Assessment assessment = assessmentRepository.findById(UUID.fromString(dto.getAssessmentId()))
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));

        Student student = studentRepository.findById(UUID.fromString(dto.getStudentId()))
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        // Validate score
        if (dto.getScore().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Score cannot be negative");
        }
        if (dto.getScore().compareTo(assessment.getMaximumScore()) > 0) {
            throw new BadRequestException("Score cannot exceed maximum score");
        }

        // Check for duplicate grade
        if (gradeRepository.existsByAssessmentIdAndStudentId(assessment.getId(), student.getId())) {
            throw new BadRequestException("Grade already exists for this student and assessment");
        }

        // Calculate percentage
        BigDecimal percentage = dto.getScore()
                .divide(assessment.getMaximumScore(), 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        // Determine grade letter and point
        String gradeLetter = null;
        BigDecimal gradePoint = null;
        if (dto.getGradeLetter() != null) {
            gradeLetter = dto.getGradeLetter();
        } else {
            gradeLetter = calculateGradeLetter(percentage);
        }
        if (dto.getGradePoint() != null) {
            gradePoint = dto.getGradePoint();
        } else {
            gradePoint = calculateGradePoint(percentage);
        }

        Grade grade = new Grade();
        grade.setAssessment(assessment);
        grade.setStudent(student);
        grade.setScore(dto.getScore());
        grade.setPercentage(percentage);
        grade.setGradeLetter(gradeLetter);
        grade.setGradePoint(gradePoint);
        grade.setRemarks(dto.getRemarks());
        grade.setStatus(dto.getStatus());
        grade.setSyncSource(dto.getSyncSource() != null ? dto.getSyncSource() : SyncSource.SERVER);

        if (dto.getEnteredById() != null) {
            User enteredBy = userRepository.findById(UUID.fromString(dto.getEnteredById()))
                    .orElse(null);
            grade.setEnteredBy(enteredBy);
        }

        Grade saved = gradeRepository.save(grade);
        log.info("Grade created successfully: {}", saved.getId());

        // Queue for sync if created from client
        if (grade.getSyncSource() == SyncSource.CLIENT) {
            queueGradeForSync(saved, ActionType.CREATE);
        }

        return toResponseDto(saved);
    }

    /**
     * Get grade by ID.
     */
    public GradeResponseDto getGradeById(UUID id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
        return toResponseDto(grade);
    }

    /**
     * Get all grades with pagination.
     */
    public Page<GradeResponseDto> getAllGrades(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Grade> gradePage = gradeRepository.findAll(pageable);
        return gradePage.map(this::toResponseDto);
    }

    /**
     * Get grades by assessment.
     */
    public List<GradeResponseDto> getGradesByAssessment(UUID assessmentId) {
        List<Grade> grades = gradeRepository.findByAssessmentId(assessmentId);
        return grades.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get grades by student.
     */
    public List<GradeResponseDto> getGradesByStudent(UUID studentId) {
        List<Grade> grades = gradeRepository.findByStudentId(studentId);
        return grades.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get grades by student and subject.
     */
    public List<GradeResponseDto> getGradesByStudentAndSubject(UUID studentId, UUID subjectId) {
        List<Grade> grades = gradeRepository.findByStudentIdAndSubjectId(studentId, subjectId);
        return grades.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get grades by class and subject.
     */
    public List<GradeResponseDto> getGradesByClassAndSubject(UUID classId, UUID subjectId) {
        List<Grade> grades = gradeRepository.findByClassIdAndSubjectId(classId, subjectId);
        return grades.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Update grade status.
     */
    public GradeResponseDto updateGradeStatus(UUID id, AssessmentStatus status, Long clientSyncVersion, SyncSource syncSource) {
        log.info("Updating grade status: {} to {}", id, status);
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));

        // Conflict resolution: check sync version if provided
        if (clientSyncVersion != null &&
            grade.getSyncVersion() != null &&
            !clientSyncVersion.equals(grade.getSyncVersion())) {
            log.warn("Sync version mismatch for grade {}: client={}, server={}",
                id, clientSyncVersion, grade.getSyncVersion());
            // Server wins (latest update)
        }

        grade.setStatus(status);
        if (syncSource != null) {
            grade.setSyncSource(syncSource);
        }
        Grade updated = gradeRepository.save(grade);
        log.info("Grade status updated successfully: {}", updated.getId());

        // Queue for sync if updated from client
        if (grade.getSyncSource() == SyncSource.CLIENT) {
            queueGradeForSync(updated, ActionType.UPDATE);
        }

        return toResponseDto(updated);
    }

    /**
     * Delete grade.
     */
    public void deleteGrade(UUID id) {
        log.info("Deleting grade: {}", id);
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
        gradeRepository.delete(grade);
        log.info("Grade deleted successfully: {}", id);
    }

    /**
     * Get student statistics.
     */
    public StudentStatistics getStudentStatistics(UUID studentId) {
        Double average = gradeRepository.calculateStudentAverage(studentId);
        long passed = gradeRepository.countPassedByStudent(studentId);
        long failed = gradeRepository.countFailedByStudent(studentId);
        long total = passed + failed;
        double passRate = total > 0 ? (double) passed / total * 100 : 0;

        return new StudentStatistics(average, passed, failed, total, passRate);
    }

    /**
     * Get class statistics.
     */
    public ClassStatistics getClassStatistics(UUID classId) {
        Double average = gradeRepository.calculateClassAverage(classId);
        return new ClassStatistics(average);
    }

    /**
     * Inner class for student statistics.
     */
    public static class StudentStatistics {
        private final Double average;
        private final long passed;
        private final long failed;
        private final long total;
        private final double passRate;

        public StudentStatistics(Double average, long passed, long failed, long total, double passRate) {
            this.average = average;
            this.passed = passed;
            this.failed = failed;
            this.total = total;
            this.passRate = passRate;
        }

        public Double getAverage() { return average; }
        public long getPassed() { return passed; }
        public long getFailed() { return failed; }
        public long getTotal() { return total; }
        public double getPassRate() { return passRate; }
    }

    /**
     * Inner class for class statistics.
     */
    public static class ClassStatistics {
        private final Double average;

        public ClassStatistics(Double average) {
            this.average = average;
        }

        public Double getAverage() { return average; }
    }

    /**
     * Calculate grade letter based on percentage.
     */
    private String calculateGradeLetter(BigDecimal percentage) {
        return gradingScaleRepository.findByPercentage(percentage)
                .map(GradingScale::getGradeLetter)
                .orElse("F");
    }

    /**
     * Calculate grade point based on percentage.
     */
    private BigDecimal calculateGradePoint(BigDecimal percentage) {
        return gradingScaleRepository.findByPercentage(percentage)
                .map(GradingScale::getGradePoint)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Convert entity to DTO.
     */
    private GradeResponseDto toResponseDto(Grade grade) {
        GradeResponseDto dto = new GradeResponseDto();
        dto.setId(grade.getId().toString());
        dto.setAssessmentId(grade.getAssessment().getId().toString());
        dto.setAssessmentTitle(grade.getAssessment().getTitle());
        dto.setAssessmentType(grade.getAssessment().getAssessmentType().name());
        dto.setAssessmentMaximumScore(grade.getAssessment().getMaximumScore().toString());
        dto.setStudentId(grade.getStudent().getId().toString());
        dto.setStudentFirstName(grade.getStudent().getFirstName());
        dto.setStudentLastName(grade.getStudent().getLastName());
        dto.setStudentIdNumber(grade.getStudent().getStudentId());
        dto.setScore(grade.getScore());
        dto.setPercentage(grade.getPercentage());
        dto.setGradeLetter(grade.getGradeLetter());
        dto.setGradePoint(grade.getGradePoint());
        dto.setRemarks(grade.getRemarks());
        dto.setStatus(grade.getStatus());
        if (grade.getEnteredBy() != null) {
            dto.setEnteredById(grade.getEnteredBy().getId().toString());
            dto.setEnteredByFirstName(grade.getEnteredBy().getFirstName());
            dto.setEnteredByLastName(grade.getEnteredBy().getLastName());
        }
        dto.setCreatedAt(grade.getCreatedAt().toString());
        dto.setUpdatedAt(grade.getUpdatedAt().toString());
        dto.setSyncVersion(grade.getSyncVersion());
        dto.setSyncSource(grade.getSyncSource());
        dto.setLastSyncedAt(grade.getLastSyncedAt() != null ? grade.getLastSyncedAt().toString() : null);
        return dto;
    }

    /**
     * Queue grade for synchronization.
     */
    private void queueGradeForSync(Grade grade, ActionType actionType) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("id", grade.getId().toString());
            payload.put("assessmentId", grade.getAssessment().getId().toString());
            payload.put("studentId", grade.getStudent().getId().toString());
            payload.put("score", grade.getScore().toString());
            payload.put("percentage", grade.getPercentage().toString());
            payload.put("gradeLetter", grade.getGradeLetter());
            payload.put("gradePoint", grade.getGradePoint() != null ? grade.getGradePoint().toString() : null);
            payload.put("remarks", grade.getRemarks());
            payload.put("status", grade.getStatus().toString());
            payload.put("enteredById", grade.getEnteredBy() != null ? grade.getEnteredBy().getId().toString() : null);
            payload.put("syncVersion", grade.getSyncVersion());

            SyncQueue syncQueue = new SyncQueue(
                "GRADE",
                grade.getId().toString(),
                actionType,
                objectMapper.writeValueAsString(payload)
            );
            syncQueue.setSyncStatus(SyncStatus.COMPLETED); // Already saved to DB
            syncQueue.setProcessedAt(java.time.LocalDateTime.now());

            syncQueueRepository.save(syncQueue);
            log.info("Grade queued for sync: {} action: {}", grade.getId(), actionType);

        } catch (Exception e) {
            log.error("Failed to queue grade for sync: {}", grade.getId(), e);
        }
    }
}
