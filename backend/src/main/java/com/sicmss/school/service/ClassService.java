package com.sicmss.school.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.school.dto.ClassCreateDto;
import com.sicmss.school.dto.ClassResponseDto;
import com.sicmss.school.dto.ClassUpdateDto;
import com.sicmss.school.entity.ClassStatus;
import com.sicmss.school.entity.Department;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.mapper.SchoolMapper;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.school.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for SchoolClass operations.
 */
@Service
public class ClassService {

    private static final Logger log = LoggerFactory.getLogger(ClassService.class);

    private final ClassRepository classRepository;
    private final DepartmentRepository departmentRepository;
    private final SchoolMapper schoolMapper;

    public ClassService(ClassRepository classRepository, DepartmentRepository departmentRepository, SchoolMapper schoolMapper) {
        this.classRepository = classRepository;
        this.departmentRepository = departmentRepository;
        this.schoolMapper = schoolMapper;
    }

    public ClassResponseDto createClass(ClassCreateDto dto) {
        log.info("Creating class with name: {} in department: {}", dto.getName(), dto.getDepartmentId());

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + dto.getDepartmentId()));

        if (classRepository.existsByNameAndDepartmentId(dto.getName(), dto.getDepartmentId())) {
            throw new ConflictException("Class name already exists in this department: " + dto.getName());
        }

        if (classRepository.existsByCode(dto.getCode())) {
            throw new ConflictException("Class code already exists: " + dto.getCode());
        }

        SchoolClass schoolClass = schoolMapper.toEntity(dto);
        schoolClass.setDepartment(department);
        SchoolClass savedClass = classRepository.save(schoolClass);
        log.info("Class created successfully with ID: {}", savedClass.getId());

        return schoolMapper.toResponseDto(savedClass);
    }

    public ClassResponseDto getClassById(UUID id) {
        log.info("Fetching class with ID: {}", id);
        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + id));
        return schoolMapper.toResponseDto(schoolClass);
    }

    public List<ClassResponseDto> getAllClasses() {
        log.info("Fetching all classes");
        List<SchoolClass> classes = classRepository.findAll();
        return classes.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public Page<ClassResponseDto> getClasses(Pageable pageable) {
        log.info("Fetching classes with pagination");
        Page<SchoolClass> classes = classRepository.findAll(pageable);
        return classes.map(schoolMapper::toResponseDto);
    }

    public List<ClassResponseDto> getClassesByDepartment(UUID departmentId) {
        log.info("Fetching classes for department ID: {}", departmentId);
        List<SchoolClass> classes = classRepository.findByDepartmentId(departmentId);
        return classes.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public List<ClassResponseDto> getClassesByStatus(ClassStatus status) {
        log.info("Fetching classes with status: {}", status);
        List<SchoolClass> classes = classRepository.findByStatus(status);
        return classes.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    @Transactional
    public ClassResponseDto updateClass(UUID id, ClassUpdateDto dto) {
        log.info("Updating class with ID: {}", id);

        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + id));

        if (dto.getName() != null && !dto.getName().equals(schoolClass.getName())) {
            UUID departmentId = schoolClass.getDepartment() != null ? schoolClass.getDepartment().getId() : null;
            if (departmentId != null && classRepository.existsByNameAndDepartmentId(dto.getName(), departmentId)) {
                throw new ConflictException("Class name already exists in this department: " + dto.getName());
            }
        }

        if (dto.getCode() != null && !dto.getCode().equals(schoolClass.getCode())) {
            if (classRepository.existsByCode(dto.getCode())) {
                throw new ConflictException("Class code already exists: " + dto.getCode());
            }
        }

        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + dto.getDepartmentId()));
            schoolClass.setDepartment(department);
        }

        schoolMapper.updateEntityFromDto(dto, schoolClass);
        SchoolClass updatedClass = classRepository.save(schoolClass);
        log.info("Class updated successfully with ID: {}", updatedClass.getId());

        return schoolMapper.toResponseDto(updatedClass);
    }

    @Transactional
    public void deleteClass(UUID id) {
        log.info("Deleting class with ID: {}", id);

        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + id));

        classRepository.delete(schoolClass);
        log.info("Class deleted successfully with ID: {}", id);
    }

    @Transactional
    public ClassResponseDto activateClass(UUID id) {
        log.info("Activating class with ID: {}", id);

        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + id));

        schoolClass.setStatus(ClassStatus.ACTIVE);
        SchoolClass updatedClass = classRepository.save(schoolClass);
        log.info("Class activated successfully with ID: {}", id);

        return schoolMapper.toResponseDto(updatedClass);
    }

    @Transactional
    public ClassResponseDto deactivateClass(UUID id) {
        log.info("Deactivating class with ID: {}", id);

        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + id));

        schoolClass.setStatus(ClassStatus.INACTIVE);
        SchoolClass updatedClass = classRepository.save(schoolClass);
        log.info("Class deactivated successfully with ID: {}", id);

        return schoolMapper.toResponseDto(updatedClass);
    }
}
