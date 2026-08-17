package com.sicmss.school.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.school.dto.DepartmentCreateDto;
import com.sicmss.school.dto.DepartmentResponseDto;
import com.sicmss.school.dto.DepartmentUpdateDto;
import com.sicmss.school.entity.Department;
import com.sicmss.school.entity.DepartmentStatus;
import com.sicmss.school.mapper.SchoolMapper;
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
 * Service for Department operations.
 */
@Service
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;
    private final SchoolMapper schoolMapper;

    public DepartmentService(DepartmentRepository departmentRepository, SchoolMapper schoolMapper) {
        this.departmentRepository = departmentRepository;
        this.schoolMapper = schoolMapper;
    }

    public DepartmentResponseDto createDepartment(DepartmentCreateDto dto) {
        log.info("Creating department with name: {}", dto.getName());

        if (departmentRepository.existsByName(dto.getName())) {
            throw new ConflictException("Department name already exists: " + dto.getName());
        }

        if (departmentRepository.existsByCode(dto.getCode())) {
            throw new ConflictException("Department code already exists: " + dto.getCode());
        }

        Department department = schoolMapper.toEntity(dto);
        Department savedDepartment = departmentRepository.save(department);
        log.info("Department created successfully with ID: {}", savedDepartment.getId());

        return schoolMapper.toResponseDto(savedDepartment);
    }

    public DepartmentResponseDto getDepartmentById(UUID id) {
        log.info("Fetching department with ID: {}", id);
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
        return schoolMapper.toResponseDto(department);
    }

    public List<DepartmentResponseDto> getAllDepartments() {
        log.info("Fetching all departments");
        List<Department> departments = departmentRepository.findAll();
        return departments.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    public Page<DepartmentResponseDto> getDepartments(Pageable pageable) {
        log.info("Fetching departments with pagination");
        Page<Department> departments = departmentRepository.findAll(pageable);
        return departments.map(schoolMapper::toResponseDto);
    }

    public List<DepartmentResponseDto> getDepartmentsByStatus(DepartmentStatus status) {
        log.info("Fetching departments with status: {}", status);
        List<Department> departments = departmentRepository.findByStatus(status);
        return departments.stream()
                .map(schoolMapper::toResponseDto)
                .toList();
    }

    @Transactional
    public DepartmentResponseDto updateDepartment(UUID id, DepartmentUpdateDto dto) {
        log.info("Updating department with ID: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));

        if (dto.getName() != null && !dto.getName().equals(department.getName())) {
            if (departmentRepository.existsByName(dto.getName())) {
                throw new ConflictException("Department name already exists: " + dto.getName());
            }
        }

        if (dto.getCode() != null && !dto.getCode().equals(department.getCode())) {
            if (departmentRepository.existsByCode(dto.getCode())) {
                throw new ConflictException("Department code already exists: " + dto.getCode());
            }
        }

        schoolMapper.updateEntityFromDto(dto, department);
        Department updatedDepartment = departmentRepository.save(department);
        log.info("Department updated successfully with ID: {}", updatedDepartment.getId());

        return schoolMapper.toResponseDto(updatedDepartment);
    }

    @Transactional
    public void deleteDepartment(UUID id) {
        log.info("Deleting department with ID: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));

        departmentRepository.delete(department);
        log.info("Department deleted successfully with ID: {}", id);
    }

    @Transactional
    public DepartmentResponseDto activateDepartment(UUID id) {
        log.info("Activating department with ID: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));

        department.setStatus(DepartmentStatus.ACTIVE);
        Department updatedDepartment = departmentRepository.save(department);
        log.info("Department activated successfully with ID: {}", id);

        return schoolMapper.toResponseDto(updatedDepartment);
    }

    @Transactional
    public DepartmentResponseDto deactivateDepartment(UUID id) {
        log.info("Deactivating department with ID: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));

        department.setStatus(DepartmentStatus.INACTIVE);
        Department updatedDepartment = departmentRepository.save(department);
        log.info("Department deactivated successfully with ID: {}", id);

        return schoolMapper.toResponseDto(updatedDepartment);
    }
}
