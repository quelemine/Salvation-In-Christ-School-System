package com.sicmss.school.mapper;

import com.sicmss.school.dto.*;
import com.sicmss.school.entity.*;
import com.sicmss.students.entity.Student;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * Mapper for school entity-DTO conversions.
 * Updated to work with Student entity and enrollment numbers.
 */
@Component
public class SchoolMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Department Mappers
    public Department toEntity(DepartmentCreateDto dto) {
        Department department = new Department();
        department.setName(dto.getName());
        department.setCode(dto.getCode());
        department.setDescription(dto.getDescription());
        department.setStatus(dto.getStatus());
        return department;
    }

    public DepartmentResponseDto toResponseDto(Department entity) {
        DepartmentResponseDto dto = new DepartmentResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setCode(entity.getCode());
        dto.setDescription(entity.getDescription());
        dto.setStatus(entity.getStatus());
        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().format(DATE_FORMATTER));
        }
        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().format(DATE_FORMATTER));
        }
        return dto;
    }

    public void updateEntityFromDto(DepartmentUpdateDto dto, Department entity) {
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getCode() != null) {
            entity.setCode(dto.getCode());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }

    // SchoolClass Mappers
    public SchoolClass toEntity(ClassCreateDto dto) {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName(dto.getName());
        schoolClass.setCode(dto.getCode());
        schoolClass.setDescription(dto.getDescription());
        schoolClass.setStatus(dto.getStatus());
        schoolClass.setCapacity(dto.getCapacity());
        return schoolClass;
    }

    public ClassResponseDto toResponseDto(SchoolClass entity) {
        ClassResponseDto dto = new ClassResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setCode(entity.getCode());
        dto.setDescription(entity.getDescription());
        dto.setStatus(entity.getStatus());
        dto.setCapacity(entity.getCapacity());
        if (entity.getDepartment() != null) {
            dto.setDepartmentId(entity.getDepartment().getId());
            dto.setDepartmentName(entity.getDepartment().getName());
        }
        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().format(DATE_FORMATTER));
        }
        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().format(DATE_FORMATTER));
        }
        return dto;
    }

    public void updateEntityFromDto(ClassUpdateDto dto, SchoolClass entity) {
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getCode() != null) {
            entity.setCode(dto.getCode());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        if (dto.getCapacity() != null) {
            entity.setCapacity(dto.getCapacity());
        }
    }

    // AcademicYear Mappers
    public AcademicYear toEntity(AcademicYearCreateDto dto) {
        AcademicYear academicYear = new AcademicYear();
        academicYear.setName(dto.getName());
        academicYear.setStartDate(dto.getStartDate());
        academicYear.setEndDate(dto.getEndDate());
        academicYear.setStatus(dto.getStatus());
        academicYear.setDescription(dto.getDescription());
        return academicYear;
    }

    public AcademicYearResponseDto toResponseDto(AcademicYear entity) {
        AcademicYearResponseDto dto = new AcademicYearResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setStatus(entity.getStatus());
        dto.setDescription(entity.getDescription());
        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().format(DATE_FORMATTER));
        }
        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().format(DATE_FORMATTER));
        }
        return dto;
    }

    public void updateEntityFromDto(AcademicYearUpdateDto dto, AcademicYear entity) {
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getStartDate() != null) {
            entity.setStartDate(dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            entity.setEndDate(dto.getEndDate());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
    }

    // StudentProgression Mappers
    public StudentProgression toEntity(StudentProgressionCreateDto dto) {
        StudentProgression progression = new StudentProgression();
        progression.setEnrollmentNumber(dto.getStudentNumber());
        progression.setPromotionDate(dto.getPromotionDate());
        progression.setNotes(dto.getNotes());
        progression.setCurrent(dto.getIsCurrent());
        return progression;
    }

    public StudentProgressionResponseDto toResponseDto(StudentProgression entity) {
        try {
            StudentProgressionResponseDto dto = new StudentProgressionResponseDto();
            dto.setId(entity.getId());
            if (entity.getStudent() != null) {
                dto.setStudentId(entity.getStudent().getId());
                dto.setStudentName(entity.getStudent().getFirstName() + " " + entity.getStudent().getLastName());
            }
            if (entity.getDepartment() != null) {
                dto.setDepartmentId(entity.getDepartment().getId());
                dto.setDepartmentName(entity.getDepartment().getName());
                dto.setDepartmentCode(entity.getDepartment().getCode());
            }
            if (entity.getSchoolClass() != null) {
                dto.setClassId(entity.getSchoolClass().getId());
                dto.setClassName(entity.getSchoolClass().getName());
                dto.setClassCode(entity.getSchoolClass().getCode());
            }
            if (entity.getAcademicYear() != null) {
                dto.setAcademicYearId(entity.getAcademicYear().getId());
                dto.setAcademicYearName(entity.getAcademicYear().getName());
            }
            dto.setStudentNumber(entity.getEnrollmentNumber());
            dto.setPromotionDate(entity.getPromotionDate());
            dto.setNotes(entity.getNotes());
            dto.setIsCurrent(entity.getCurrent());
            if (entity.getStartDate() != null) {
                dto.setStartDate(entity.getStartDate());
            }
            if (entity.getEndDate() != null) {
                dto.setEndDate(entity.getEndDate());
            }
            if (entity.getCreatedAt() != null) {
                dto.setCreatedAt(entity.getCreatedAt().format(DATE_FORMATTER));
            }
            if (entity.getUpdatedAt() != null) {
                dto.setUpdatedAt(entity.getUpdatedAt().format(DATE_FORMATTER));
            }
            return dto;
        } catch (Exception e) {
            throw new RuntimeException("Error mapping StudentProgression to DTO: " + e.getMessage(), e);
        }
    }

    public void updateEntityFromDto(StudentProgressionUpdateDto dto, StudentProgression entity) {
        if (dto.getClassId() != null) {
            // This will be handled in the service layer
        }
        if (dto.getAcademicYearId() != null) {
            // This will be handled in the service layer
        }
        if (dto.getStudentNumber() != null) {
            entity.setEnrollmentNumber(dto.getStudentNumber());
        }
        if (dto.getPromotionDate() != null) {
            entity.setPromotionDate(dto.getPromotionDate());
        }
        if (dto.getNotes() != null) {
            entity.setNotes(dto.getNotes());
        }
        if (dto.getIsCurrent() != null) {
            entity.setCurrent(dto.getIsCurrent());
        }
    }
}
