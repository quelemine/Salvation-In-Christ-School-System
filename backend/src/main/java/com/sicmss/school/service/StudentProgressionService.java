package com.sicmss.school.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.school.dto.StudentProgressionCreateDto;
import com.sicmss.school.dto.StudentProgressionResponseDto;
import com.sicmss.school.dto.StudentProgressionUpdateDto;
import com.sicmss.school.entity.*;
import com.sicmss.school.mapper.SchoolMapper;
import com.sicmss.school.repository.*;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.students.service.StudentIdGeneratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for StudentProgression operations.
 * Handles student placement, promotion, and historical tracking.
 * Updated to work with Student entity and department tracking.
 */
@Service
public class StudentProgressionService {

    private static final Logger log = LoggerFactory.getLogger(StudentProgressionService.class);

    private final StudentProgressionRepository studentProgressionRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final AcademicYearRepository academicYearRepository;
    private final DepartmentRepository departmentRepository;
    private final SchoolMapper schoolMapper;
    private final com.sicmss.school.service.StudentIdGeneratorService oldStudentIdGeneratorService;
    private final StudentIdGeneratorService studentIdGeneratorService;

    public StudentProgressionService(StudentProgressionRepository studentProgressionRepository,
                                     StudentRepository studentRepository,
                                     ClassRepository classRepository,
                                     AcademicYearRepository academicYearRepository,
                                     DepartmentRepository departmentRepository,
                                     SchoolMapper schoolMapper,
                                     @org.springframework.beans.factory.annotation.Qualifier("oldStudentIdGeneratorService") com.sicmss.school.service.StudentIdGeneratorService oldStudentIdGeneratorService,
                                     StudentIdGeneratorService studentIdGeneratorService) {
        this.studentProgressionRepository = studentProgressionRepository;
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
        this.academicYearRepository = academicYearRepository;
        this.departmentRepository = departmentRepository;
        this.schoolMapper = schoolMapper;
        this.oldStudentIdGeneratorService = oldStudentIdGeneratorService;
        this.studentIdGeneratorService = studentIdGeneratorService;
    }

    public StudentProgressionResponseDto createStudentProgression(StudentProgressionCreateDto dto) {
        log.info("Creating student progression for student: {}", dto.getStudentId());

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + dto.getClassId()));

        AcademicYear academicYear = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + dto.getAcademicYearId()));

        Department department = schoolClass.getDepartment();

        if (studentProgressionRepository.existsByEnrollmentNumber(dto.getStudentNumber())) {
            throw new ConflictException("Enrollment number already exists: " + dto.getStudentNumber());
        }

        if (!oldStudentIdGeneratorService.isValidStudentId(dto.getStudentNumber())) {
            throw new IllegalArgumentException("Invalid enrollment number format: " + dto.getStudentNumber());
        }

        StudentProgression progression = schoolMapper.toEntity(dto);
        progression.setStudent(student);
        progression.setDepartment(department);
        progression.setSchoolClass(schoolClass);
        progression.setAcademicYear(academicYear);
        progression.setEnrollmentNumber(dto.getStudentNumber());
        progression.setStartDate(LocalDate.now());
        
        if (dto.getPromotionDate() == null) {
            progression.setPromotionDate(LocalDate.now());
        }

        StudentProgression savedProgression = studentProgressionRepository.save(progression);
        log.info("Student progression created successfully with ID: {}", savedProgression.getId());

        return schoolMapper.toResponseDto(savedProgression);
    }

    public StudentProgressionResponseDto getStudentProgressionById(UUID id) {
        log.info("Fetching student progression with ID: {}", id);
        StudentProgression progression = studentProgressionRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student progression not found with ID: " + id));
        return schoolMapper.toResponseDto(progression);
    }

    public List<StudentProgressionResponseDto> getProgressionsByStudent(UUID studentId) {
        log.info("Fetching progressions for student ID: {}", studentId);
        List<StudentProgression> progressions = studentProgressionRepository.findByStudentIdWithRelations(studentId);
        return progressions.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public StudentProgressionResponseDto getCurrentProgression(UUID studentId) {
        log.info("Fetching current progression for student ID: {}", studentId);
        try {
            List<StudentProgression> allProgressions = studentProgressionRepository.findByStudentIdWithRelations(studentId);
            log.info("Found {} progressions for student ID: {}", allProgressions.size(), studentId);
            
            StudentProgression progression = allProgressions.stream()
                    .filter(p -> Boolean.TRUE.equals(p.getCurrent()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("No current progression found for student ID: " + studentId));
            
            log.info("Found current progression with ID: {}, current value: {}", progression.getId(), progression.getCurrent());
            
            StudentProgressionResponseDto dto = schoolMapper.toResponseDto(progression);
            log.info("Successfully mapped progression to DTO");
            return dto;
        } catch (Exception e) {
            log.error("Error in getCurrentProgression for student ID: {}", studentId, e);
            throw e;
        }
    }

    public List<StudentProgressionResponseDto> getProgressionsByClass(UUID classId) {
        log.info("Fetching progressions for class ID: {}", classId);
        List<StudentProgression> progressions = studentProgressionRepository.findBySchoolClassIdWithRelations(classId);
        return progressions.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public List<StudentProgressionResponseDto> getProgressionsByAcademicYear(UUID academicYearId) {
        log.info("Fetching progressions for academic year ID: {}", academicYearId);
        List<StudentProgression> progressions = studentProgressionRepository.findByAcademicYearIdWithRelations(academicYearId);
        return progressions.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public Page<StudentProgressionResponseDto> getProgressions(Pageable pageable) {
        log.info("Fetching progressions with pagination");
        List<StudentProgression> allProgressions = studentProgressionRepository.findAllWithRelations();
        // Convert to page for pagination support
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), allProgressions.size());
        List<StudentProgression> pageContent = allProgressions.subList(start, Math.max(start, end));
        return new org.springframework.data.domain.PageImpl<>(
                pageContent.stream().map(schoolMapper::toResponseDto).toList(),
                pageable,
                allProgressions.size()
        );
    }

    @Transactional
    public StudentProgressionResponseDto updateStudentProgression(UUID id, StudentProgressionUpdateDto dto) {
        log.info("Updating student progression with ID: {}", id);

        StudentProgression progression = studentProgressionRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student progression not found with ID: " + id));

        if (dto.getStudentNumber() != null && !dto.getStudentNumber().equals(progression.getEnrollmentNumber())) {
            if (studentProgressionRepository.existsByEnrollmentNumber(dto.getStudentNumber())) {
                throw new ConflictException("Enrollment number already exists: " + dto.getStudentNumber());
            }
            if (!oldStudentIdGeneratorService.isValidStudentId(dto.getStudentNumber())) {
                throw new IllegalArgumentException("Invalid enrollment number format: " + dto.getStudentNumber());
            }
            progression.setEnrollmentNumber(dto.getStudentNumber());
        }

        if (dto.getClassId() != null) {
            SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + dto.getClassId()));
            progression.setSchoolClass(schoolClass);
            progression.setDepartment(schoolClass.getDepartment());
        }

        if (dto.getAcademicYearId() != null) {
            AcademicYear academicYear = academicYearRepository.findById(dto.getAcademicYearId())
                    .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + dto.getAcademicYearId()));
            progression.setAcademicYear(academicYear);
        }

        schoolMapper.updateEntityFromDto(dto, progression);
        StudentProgression updatedProgression = studentProgressionRepository.save(progression);
        log.info("Student progression updated successfully with ID: {}", updatedProgression.getId());

        return schoolMapper.toResponseDto(updatedProgression);
    }

    @Transactional
    public StudentProgressionResponseDto promoteStudent(UUID studentId, UUID newClassId, UUID newAcademicYearId) {
        log.info("Promoting student {} to class {} in academic year {}", studentId, newClassId, newAcademicYearId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        SchoolClass newSchoolClass = classRepository.findById(newClassId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + newClassId));

        AcademicYear newAcademicYear = academicYearRepository.findById(newAcademicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with ID: " + newAcademicYearId));

        Department newDepartment = newSchoolClass.getDepartment();

        // Get current progression
        StudentProgression currentProgression = studentProgressionRepository.findByStudentId(studentId).stream()
                .filter(p -> Boolean.TRUE.equals(p.getCurrent()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No current progression found for student ID: " + studentId));

        // Mark current progression as not current and set end date
        currentProgression.setCurrent(false);
        currentProgression.setEndDate(LocalDate.now());
        studentProgressionRepository.save(currentProgression);

        // Create new progression with new enrollment number
        StudentProgression newProgression = new StudentProgression();
        newProgression.setStudent(student);
        newProgression.setDepartment(newDepartment);
        newProgression.setSchoolClass(newSchoolClass);
        newProgression.setAcademicYear(newAcademicYear);
        newProgression.setStartDate(LocalDate.now());
        newProgression.setPromotionDate(LocalDate.now());
        newProgression.setCurrent(true);
        // Enrollment number will be generated separately

        StudentProgression savedProgression = studentProgressionRepository.save(newProgression);
        log.info("Student promoted successfully with new progression ID: {}", savedProgression.getId());

        return schoolMapper.toResponseDto(savedProgression);
    }

    @Transactional
    public void deleteStudentProgression(UUID id) {
        log.info("Deleting student progression with ID: {}", id);

        StudentProgression progression = studentProgressionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student progression not found with ID: " + id));

        studentProgressionRepository.delete(progression);
        log.info("Student progression deleted successfully with ID: {}", id);
    }
}
