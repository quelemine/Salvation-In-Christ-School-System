package com.sicmss.students.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.students.dto.ReportVerificationDto;
import com.sicmss.students.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * REST controller for Report card verification operations.
 */
@Tag(name = "Reports", description = "Report card verification endpoints")
@RestController
@RequestMapping("/reports")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final StudentService studentService;

    public ReportController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/verify/{reportId}")
    @Operation(summary = "Verify report card", description = "Verify report card authenticity by report ID")
    @PreAuthorize("permitAll()") // Public endpoint for QR code verification
    public ResponseEntity<ApiResponse<ReportVerificationDto>> verifyReport(@PathVariable String reportId) {
        // Parse report ID to extract student ID
        // Expected format: REPORT-STU2026001-2026
        String studentId = extractStudentIdFromReportId(reportId);
        
        // TODO: Implement actual verification logic when report storage is implemented
        // For now, return a placeholder response
        ReportVerificationDto verification = ReportVerificationDto.builder()
                .reportId(reportId)
                .studentName("Student Name") // TODO: Fetch from database
                .studentId(studentId)
                .academicYear("2026/2027") // TODO: Extract from report ID
                .status("VALID")
                .verificationDate(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .message("Report card verification successful. Full implementation pending report storage system.")
                .build();

        return ResponseEntity.ok(ApiResponse.success(verification));
    }

    private String extractStudentIdFromReportId(String reportId) {
        // Expected format: REPORT-STU2026001-2026
        if (reportId != null && reportId.startsWith("REPORT-")) {
            String[] parts = reportId.split("-");
            if (parts.length >= 2) {
                return parts[1]; // Extract student ID (e.g., STU2026001)
            }
        }
        return "UNKNOWN";
    }
}
