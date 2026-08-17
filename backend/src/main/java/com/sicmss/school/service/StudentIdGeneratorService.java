package com.sicmss.school.service;

import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.StudentProgressionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Year;

/**
 * Service for generating student IDs.
 * Format: PREFIX-YYYY-XXXX (e.g., NUR-2026-0001)
 * Deprecated: Use com.sicmss.students.service.StudentIdGeneratorService instead.
 */
@Deprecated
@Service("oldStudentIdGeneratorService")
public class StudentIdGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(StudentIdGeneratorService.class);

    private final StudentProgressionRepository studentProgressionRepository;

    public StudentIdGeneratorService(StudentProgressionRepository studentProgressionRepository) {
        this.studentProgressionRepository = studentProgressionRepository;
    }

    /**
     * Generate a student ID based on the class department prefix.
     * Format: PREFIX-YYYY-XXXX
     */
    public String generateStudentId(SchoolClass schoolClass) {
        String prefix = getPrefixForClass(schoolClass);
        int year = Year.now().getValue();
        
        // Find the highest sequence number for this prefix and year
        String pattern = prefix + "-" + year + "-";
        Long maxSequence = studentProgressionRepository.findAll().stream()
                .filter(p -> p.getEnrollmentNumber() != null && p.getEnrollmentNumber().startsWith(pattern))
                .mapToLong(p -> {
                    try {
                        String sequencePart = p.getEnrollmentNumber().substring(pattern.length());
                        return Long.parseLong(sequencePart);
                    } catch (NumberFormatException e) {
                        return 0L;
                    }
                })
                .max()
                .orElse(0L);

        long nextSequence = maxSequence + 1;
        String studentId = String.format("%s%d-%04d", prefix, year, nextSequence);
        
        log.info("Generated student ID: {} for class: {}", studentId, schoolClass.getName());
        return studentId;
    }

    /**
     * Get the prefix for a class based on its department.
     */
    private String getPrefixForClass(SchoolClass schoolClass) {
        if (schoolClass.getDepartment() == null) {
            throw new IllegalArgumentException("Class must have a department");
        }

        String departmentName = schoolClass.getDepartment().getName().toUpperCase();
        
        // Determine prefix based on department
        if (departmentName.contains("NURSERY")) {
            return "NUR";
        } else if (departmentName.contains("KINDERGARTEN")) {
            return "KG";
        } else if (departmentName.contains("PRIMARY")) {
            return "PRI";
        } else if (departmentName.contains("JUNIOR") || departmentName.contains("SECONDARY")) {
            return "JSS";
        } else {
            // Default to department code if available
            return schoolClass.getDepartment().getCode().toUpperCase();
        }
    }

    /**
     * Validate that a student ID follows the correct format.
     */
    public boolean isValidStudentId(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return false;
        }

        // Format: PREFIX-YYYY-XXXX
        String[] parts = studentId.split("-");
        if (parts.length != 3) {
            return false;
        }

        // Validate prefix (3 characters)
        if (parts[0].length() != 3) {
            return false;
        }

        // Validate year (4 digits)
        try {
            int year = Integer.parseInt(parts[1]);
            if (year < 2000 || year > 2100) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        // Validate sequence (4 digits)
        try {
            int sequence = Integer.parseInt(parts[2]);
            if (sequence < 1 || sequence > 9999) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        return true;
    }
}
