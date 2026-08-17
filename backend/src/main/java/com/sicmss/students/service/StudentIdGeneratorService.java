package com.sicmss.students.service;

import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.Department;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.school.repository.DepartmentRepository;
import com.sicmss.students.entity.EnrollmentSequence;
import com.sicmss.students.repository.EnrollmentSequenceRepository;
import com.sicmss.students.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;

/**
 * Service for generating student IDs and enrollment numbers.
 * Handles permanent student ID generation (STU-XXXXXX) and
 * enrollment number generation (DEPT-YEAR-XXXX) with concurrency safety.
 */
@Service("newStudentIdGeneratorService")
public class StudentIdGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(StudentIdGeneratorService.class);
    private static final int MAX_RETRIES = 3;

    private final StudentRepository studentRepository;
    private final EnrollmentSequenceRepository enrollmentSequenceRepository;
    private final DepartmentRepository departmentRepository;
    private final AcademicYearRepository academicYearRepository;

    public StudentIdGeneratorService(StudentRepository studentRepository,
                                    EnrollmentSequenceRepository enrollmentSequenceRepository,
                                    DepartmentRepository departmentRepository,
                                    AcademicYearRepository academicYearRepository) {
        this.studentRepository = studentRepository;
        this.enrollmentSequenceRepository = enrollmentSequenceRepository;
        this.departmentRepository = departmentRepository;
        this.academicYearRepository = academicYearRepository;
    }

    /**
     * Generate permanent student ID (STU-XXXXXX)
     * This ID never changes throughout the student's education.
     */
    @Transactional
    public String generatePermanentStudentId() {
        log.info("Generating permanent student ID");

        String maxId = studentRepository.findMaxStudentId();
        int nextSequence = 1;

        if (maxId != null && maxId.startsWith("STU-")) {
            try {
                String sequencePart = maxId.substring(4); // Remove "STU-"
                int currentSequence = Integer.parseInt(sequencePart);
                nextSequence = currentSequence + 1;
            } catch (NumberFormatException e) {
                log.warn("Corrupted student ID format found: {}. Starting from sequence 1.", maxId);
                nextSequence = 1;
            }
        }

        String studentId = String.format("STU-%06d", nextSequence);
        log.info("Generated permanent student ID: {}", studentId);

        return studentId;
    }

    /**
     * Generate admission number (ADM-YYYY-XXXX)
     * Used for admission tracking.
     */
    public String generateAdmissionNumber(LocalDate admissionDate) {
        int year = admissionDate != null ? admissionDate.getYear() : Year.now().getValue();
        String maxAdmissionNumber = studentRepository.findMaxStudentId();
        
        int nextSequence = 1;
        if (maxAdmissionNumber != null && maxAdmissionNumber.startsWith("ADM-")) {
            try {
                String[] parts = maxAdmissionNumber.split("-");
                if (parts.length == 3) {
                    int sequence = Integer.parseInt(parts[2]);
                    nextSequence = sequence + 1;
                }
            } catch (NumberFormatException e) {
                log.warn("Corrupted admission number format. Starting from sequence 1.");
                nextSequence = 1;
            }
        }

        return String.format("ADM-%d-%04d", year, nextSequence);
    }

    /**
     * Generate enrollment number (DEPT-YEAR-XXXX) with concurrency safety.
     * Uses optimistic locking to prevent duplicate enrollment numbers.
     * 
     * @param departmentId Department ID
     * @param academicYearId Academic Year ID
     * @return Generated enrollment number
     */
    @Transactional
    public String generateEnrollmentNumber(UUID departmentId, UUID academicYearId) {
        log.info("Generating enrollment number for department {} and academic year {}", departmentId, academicYearId);

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + departmentId));

        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new IllegalArgumentException("Academic year not found with ID: " + academicYearId));

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                // Get or create sequence record
                EnrollmentSequence sequence = enrollmentSequenceRepository
                        .findByDepartmentIdAndAcademicYearId(departmentId, academicYearId)
                        .orElseGet(() -> createNewSequence(department, academicYear));

                // Increment sequence with optimistic locking
                int oldVersion = sequence.getVersion();
                int newSequence = sequence.getCurrentSequence() + 1;

                // Attempt atomic update
                int updated = enrollmentSequenceRepository.incrementSequence(
                        sequence.getId(),
                        newSequence,
                        oldVersion
                );

                if (updated > 0) {
                    // Success - generate enrollment number
                    String enrollmentNumber = String.format("%s-%s-%04d",
                            department.getCode(),
                            academicYear.getName(),
                            newSequence);
                    log.info("Generated enrollment number: {}", enrollmentNumber);
                    return enrollmentNumber;
                }

                // Version conflict - retry after brief pause
                log.warn("Optimistic lock conflict on enrollment sequence, retrying... Attempt: {}", attempt + 1);
                Thread.sleep(50);

            } catch (ObjectOptimisticLockingFailureException e) {
                if (attempt == MAX_RETRIES - 1) {
                    throw new RuntimeException("Failed to generate enrollment number after " + MAX_RETRIES + " retries due to concurrent modifications", e);
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted during enrollment number generation", ie);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted during enrollment number generation", e);
            }
        }

        throw new RuntimeException("Failed to generate enrollment number after " + MAX_RETRIES + " retries");
    }

    /**
     * Validate student ID format
     */
    public boolean isValidStudentId(String studentId) {
        if (studentId == null) {
            return false;
        }
        return studentId.matches("^STU-\\d{6}$");
    }

    /**
     * Validate enrollment number format
     */
    public boolean isValidEnrollmentNumber(String enrollmentNumber) {
        if (enrollmentNumber == null) {
            return false;
        }
        return enrollmentNumber.matches("^[A-Z]{3}-\\d{4}-\\d{4}$");
    }

    /**
     * Create new enrollment sequence record
     */
    private EnrollmentSequence createNewSequence(Department department, AcademicYear academicYear) {
        log.info("Creating new enrollment sequence for department {} and academic year {}",
                department.getCode(), academicYear.getName());

        EnrollmentSequence sequence = new EnrollmentSequence();
        sequence.setDepartment(department);
        sequence.setAcademicYear(academicYear);
        sequence.setCurrentSequence(0);
        sequence.setLastUpdated(java.time.LocalDateTime.now());
        sequence.setVersion(0);

        return enrollmentSequenceRepository.save(sequence);
    }
}
