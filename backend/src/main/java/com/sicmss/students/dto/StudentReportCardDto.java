package com.sicmss.students.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for complete student report card data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentReportCardDto {
    
    private StudentInfoDto studentInfo;
    private List<GradeDto> grades;
    private OverallPerformanceDto overallPerformance;
    private ReportMetadataDto metadata;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentInfoDto {
        private String name;
        private String studentId;
        private String className;
        private String grade;
        private String department;
        private String academicYear;
        private String profileImage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeDto {
        private String subject;
        private String assessment;
        private Integer score;
        private String grade;
        private String remarks;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverallPerformanceDto {
        private Double averageScore;
        private Integer totalSubjects;
        private String classPosition;
        private String teacherComment;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportMetadataDto {
        private String generatedDate;
        private String reportId;
    }
}
