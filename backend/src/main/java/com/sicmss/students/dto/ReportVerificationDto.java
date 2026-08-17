package com.sicmss.students.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for report card verification response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportVerificationDto {
    
    private String reportId;
    private String studentName;
    private String studentId;
    private String academicYear;
    private String status;
    private String verificationDate;
    private String message;
}
