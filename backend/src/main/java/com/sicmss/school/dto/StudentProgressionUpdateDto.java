package com.sicmss.school.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for updating a student progression.
 */
public class StudentProgressionUpdateDto {

    private UUID classId;

    private UUID academicYearId;

    @Size(max = 20, message = "Student number must not exceed 20 characters")
    private String studentNumber;

    private LocalDate promotionDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    private Boolean isCurrent;

    // Getters and Setters
    public UUID getClassId() { return classId; }
    public void setClassId(UUID classId) { this.classId = classId; }

    public UUID getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(UUID academicYearId) { this.academicYearId = academicYearId; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public LocalDate getPromotionDate() { return promotionDate; }
    public void setPromotionDate(LocalDate promotionDate) { this.promotionDate = promotionDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Boolean isCurrent) { this.isCurrent = isCurrent; }
}
