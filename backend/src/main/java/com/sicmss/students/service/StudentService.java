package com.sicmss.students.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.students.dto.*;
import com.sicmss.students.entity.*;
import com.sicmss.students.repository.*;
import com.sicmss.school.repository.StudentProgressionRepository;
import com.sicmss.school.repository.DepartmentRepository;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.school.entity.StudentProgression;
import com.sicmss.school.entity.Department;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.users.entity.User;
import com.sicmss.users.entity.UserRole;
import com.sicmss.users.repository.UserRepository;
import com.sicmss.util.PasswordGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Service for Student operations.
 * Handles student lifecycle management, ID generation, and status tracking.
 */
@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final StudentRepository studentRepository;
    private final StudentParentRepository studentParentRepository;
    private final StudentStatusHistoryRepository studentStatusHistoryRepository;
    private final UserRepository userRepository;
    private final StudentIdGeneratorService studentIdGeneratorService;
    private final StudentProgressionRepository studentProgressionRepository;
    private final DepartmentRepository departmentRepository;
    private final ClassRepository classRepository;
    private final AcademicYearRepository academicYearRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                         StudentParentRepository studentParentRepository,
                         StudentStatusHistoryRepository studentStatusHistoryRepository,
                         UserRepository userRepository,
                         @org.springframework.beans.factory.annotation.Qualifier("newStudentIdGeneratorService") StudentIdGeneratorService studentIdGeneratorService,
                         StudentProgressionRepository studentProgressionRepository,
                         DepartmentRepository departmentRepository,
                         ClassRepository classRepository,
                         AcademicYearRepository academicYearRepository,
                         PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.studentParentRepository = studentParentRepository;
        this.studentStatusHistoryRepository = studentStatusHistoryRepository;
        this.userRepository = userRepository;
        this.studentIdGeneratorService = studentIdGeneratorService;
        this.studentProgressionRepository = studentProgressionRepository;
        this.departmentRepository = departmentRepository;
        this.classRepository = classRepository;
        this.academicYearRepository = academicYearRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentResponseDto createStudent(StudentCreateDto dto) {
        log.info("Creating new student: {} {}", dto.getFirstName(), dto.getLastName());

        // Generate permanent student ID
        String studentId = studentIdGeneratorService.generatePermanentStudentId();
        
        // Generate admission number
        String admissionNumber = studentIdGeneratorService.generateAdmissionNumber(dto.getAdmissionDate());

        if (studentRepository.existsByStudentId(studentId)) {
            throw new ConflictException("Student ID already exists: " + studentId);
        }

        if (studentRepository.existsByAdmissionNumber(admissionNumber)) {
            throw new ConflictException("Admission number already exists: " + admissionNumber);
        }

        Student student = new Student();
        student.setStudentId(studentId);
        student.setAdmissionNumber(admissionNumber);
        student.setFirstName(dto.getFirstName());
        student.setMiddleName(dto.getMiddleName());
        student.setLastName(dto.getLastName());
        student.setGender(dto.getGender());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setNationality(dto.getNationality() != null ? dto.getNationality() : "Nigeria");
        student.setProfileImage(dto.getProfileImage());
        student.setAddress(dto.getAddress());
        student.setMedicalSummary(dto.getMedicalSummary());
        student.setAdmissionDate(dto.getAdmissionDate());
        student.setPreviousSchool(dto.getPreviousSchool());
        student.setStudentStatus(StudentStatus.ACTIVE);

        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + dto.getUserId()));
            student.setUser(user);
        }

        Student savedStudent = studentRepository.save(student);
        log.info("Student created successfully with ID: {}, Student ID: {}", savedStudent.getId(), savedStudent.getStudentId());

        return toResponseDto(savedStudent);
    }

    public StudentResponseDto getStudentById(UUID id) {
        log.info("Fetching student with ID: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return toResponseDto(student);
    }

    public StudentResponseDto getStudentByStudentId(String studentId) {
        log.info("Fetching student with student ID: {}", studentId);
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with student ID: " + studentId));
        return toResponseDto(student);
    }

    public Page<StudentResponseDto> getAllStudents(Pageable pageable) {
        log.info("Fetching all students with pagination");
        return studentRepository.findAll(pageable)
                .map(this::toResponseDto);
    }

    /**
     * Get students for offline caching with permission-based filtering.
     * This endpoint is used for read-only offline student data caching.
     * Data is filtered based on user role and permissions.
     * 
     * Note: Full role-based filtering is partially implemented.
     * Future enhancement: Add custom repository queries for teacher class assignments
     * and parent-child relationship filtering.
     */
    public Page<StudentResponseDto> getStudentsForCache(Long sinceVersion, Pageable pageable) {
        log.info("Fetching students for offline cache, since version: {}", sinceVersion);
        
        // Permission-based filtering
        // For now, return all students with sync metadata
        // In a full implementation, this would filter based on:
        // - User role (TEACHER: assigned classes only, PARENT: own children only, etc.)
        // - Sync version for incremental updates
        
        // TODO: Implement role-specific filtering
        // - TEACHER: Filter by assigned classes (requires custom query)
        // - PARENT: Filter by children (requires StudentParent join)
        // - STUDENT: Filter by own profile (requires user context)
        
        if (sinceVersion != null) {
            // Incremental update - return only records changed since given version
            // This would require a custom query in StudentRepository
            log.info("Incremental sync requested since version: {}", sinceVersion);
            // For now, return all (full implementation would filter by sync_version > sinceVersion)
        }
        
        return studentRepository.findAll(pageable)
                .map(this::toResponseDto);
    }

    @Transactional
    public StudentResponseDto updateStudent(UUID id, StudentUpdateDto dto) {
        log.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        if (dto.getFirstName() != null) {
            student.setFirstName(dto.getFirstName());
        }
        if (dto.getMiddleName() != null) {
            student.setMiddleName(dto.getMiddleName());
        }
        if (dto.getLastName() != null) {
            student.setLastName(dto.getLastName());
        }
        if (dto.getGender() != null) {
            student.setGender(dto.getGender());
        }
        if (dto.getDateOfBirth() != null) {
            student.setDateOfBirth(dto.getDateOfBirth());
        }
        if (dto.getNationality() != null) {
            student.setNationality(dto.getNationality());
        }
        if (dto.getProfileImage() != null) {
            student.setProfileImage(dto.getProfileImage());
        }
        if (dto.getAddress() != null) {
            student.setAddress(dto.getAddress());
        }
        if (dto.getMedicalSummary() != null) {
            student.setMedicalSummary(dto.getMedicalSummary());
        }
        if (dto.getPreviousSchool() != null) {
            student.setPreviousSchool(dto.getPreviousSchool());
        }
        if (dto.getStudentStatus() != null && !dto.getStudentStatus().equals(student.getStudentStatus())) {
            changeStudentStatus(student, dto.getStudentStatus(), "Status updated via profile update");
        }
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + dto.getUserId()));
            student.setUser(user);
        }

        Student updatedStudent = studentRepository.save(student);
        log.info("Student updated successfully with ID: {}", updatedStudent.getId());

        return toResponseDto(updatedStudent);
    }

    @Transactional
    public void deleteStudent(UUID id) {
        log.info("Deleting student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        // Soft delete
        student.setDeletedAt(LocalDateTime.now());
        studentRepository.save(student);
        log.info("Student soft deleted successfully with ID: {}", id);
    }

    @Transactional
    public StudentParentResponseDto addParent(UUID studentId, StudentParentDto dto) {
        log.info("Adding parent for student ID: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        StudentParent parent = new StudentParent();
        parent.setStudent(student);
        parent.setParentName(dto.getParentName());
        parent.setRelationship(dto.getRelationship());
        parent.setPhoneNumber(dto.getPhoneNumber());
        parent.setEmail(dto.getEmail());
        parent.setAddress(dto.getAddress());
        parent.setIsEmergencyContact(dto.getIsEmergencyContact());
        parent.setIsPrimaryContact(dto.getIsPrimaryContact());
        parent.setOccupation(dto.getOccupation());

        StudentParent savedParent = studentParentRepository.save(parent);
        log.info("Parent added successfully with ID: {}", savedParent.getId());

        return toParentResponseDto(savedParent);
    }

    public List<StudentParentResponseDto> getStudentParents(UUID studentId) {
        log.info("Fetching parents for student ID: {}", studentId);
        List<StudentParent> parents = studentParentRepository.findByStudentId(studentId);
        return parents.stream().map(this::toParentResponseDto).toList();
    }

    @Transactional
    public StudentResponseDto changeStudentStatus(UUID studentId, StudentStatusChangeDto dto, UUID changedByUserId) {
        log.info("Changing status for student ID: {} to {}", studentId, dto.getNewStatus());

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        changeStudentStatus(student, dto.getNewStatus(), dto.getReason(), changedByUserId);

        Student updatedStudent = studentRepository.save(student);
        log.info("Student status changed successfully");

        return toResponseDto(updatedStudent);
    }

    public List<StudentStatusHistoryResponseDto> getStudentStatusHistory(UUID studentId) {
        log.info("Fetching status history for student ID: {}", studentId);
        List<StudentStatusHistory> history = studentStatusHistoryRepository
                .findByStudentIdOrderByStatusChangeDateDesc(studentId);
        return history.stream().map(this::toStatusHistoryResponseDto).toList();
    }

    private void changeStudentStatus(Student student, StudentStatus newStatus, String reason) {
        changeStudentStatus(student, newStatus, reason, null);
    }

    private void changeStudentStatus(Student student, StudentStatus newStatus, String reason, UUID changedByUserId) {
        StudentStatus previousStatus = student.getStudentStatus();

        // Create status history record
        StudentStatusHistory history = new StudentStatusHistory();
        history.setStudent(student);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setStatusChangeDate(LocalDateTime.now());
        history.setReason(reason);

        if (changedByUserId != null) {
            User changedByUser = userRepository.findById(changedByUserId).orElse(null);
            history.setChangedByUser(changedByUser);
        }

        studentStatusHistoryRepository.save(history);

        // Update student status
        student.setStudentStatus(newStatus);
    }

    private StudentResponseDto toResponseDto(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setStudentId(student.getStudentId());
        dto.setAdmissionNumber(student.getAdmissionNumber());
        dto.setFirstName(student.getFirstName());
        dto.setMiddleName(student.getMiddleName());
        dto.setLastName(student.getLastName());
        dto.setGender(student.getGender());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setNationality(student.getNationality());
        dto.setProfileImage(student.getProfileImage());
        dto.setAddress(student.getAddress());
        dto.setMedicalSummary(student.getMedicalSummary());
        dto.setAdmissionDate(student.getAdmissionDate());
        dto.setPreviousSchool(student.getPreviousSchool());
        dto.setStudentStatus(student.getStudentStatus());
        if (student.getUser() != null) {
            dto.setUserId(student.getUser().getId());
        }
        if (student.getCreatedAt() != null) {
            dto.setCreatedAt(student.getCreatedAt().format(DATE_FORMATTER));
        }
        if (student.getUpdatedAt() != null) {
            dto.setUpdatedAt(student.getUpdatedAt().format(DATE_FORMATTER));
        }
        
        // Add sync fields for offline caching
        if (student.getSyncVersion() != null) {
            dto.setSyncVersion(student.getSyncVersion());
        }
        if (student.getSyncSource() != null) {
            dto.setSyncSource(student.getSyncSource());
        }
        if (student.getLastSyncedAt() != null) {
            dto.setLastSyncedAt(student.getLastSyncedAt().toString());
        }
        
        // Populate current class information from StudentProgression
        try {
            List<StudentProgression> progressions = studentProgressionRepository.findByStudentId(student.getId());
            StudentProgression currentProgression = progressions.stream()
                    .filter(p -> Boolean.TRUE.equals(p.getCurrent()))
                    .findFirst()
                    .orElse(null);
            
            if (currentProgression != null) {
                dto.setCurrentClassId(currentProgression.getSchoolClass().getId());
                dto.setCurrentClassName(currentProgression.getSchoolClass().getName());
                dto.setCurrentClassCode(currentProgression.getSchoolClass().getCode());
                dto.setCurrentAcademicYearId(currentProgression.getAcademicYear().getId());
                dto.setCurrentAcademicYearName(currentProgression.getAcademicYear().getName());
                if (currentProgression.getDepartment() != null) {
                    dto.setCurrentDepartmentId(currentProgression.getDepartment().getId());
                    dto.setCurrentDepartmentName(currentProgression.getDepartment().getName());
                    dto.setCurrentDepartmentCode(currentProgression.getDepartment().getCode());
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch current progression for student {}: {}", student.getId(), e.getMessage());
        }
        
        return dto;
    }

    private StudentParentResponseDto toParentResponseDto(StudentParent parent) {
        StudentParentResponseDto dto = new StudentParentResponseDto();
        dto.setId(parent.getId());
        dto.setStudentId(parent.getStudent().getId());
        dto.setParentName(parent.getParentName());
        dto.setRelationship(parent.getRelationship());
        dto.setPhoneNumber(parent.getPhoneNumber());
        dto.setEmail(parent.getEmail());
        dto.setAddress(parent.getAddress());
        dto.setIsEmergencyContact(parent.getIsEmergencyContact());
        dto.setIsPrimaryContact(parent.getIsPrimaryContact());
        dto.setOccupation(parent.getOccupation());
        if (parent.getCreatedAt() != null) {
            dto.setCreatedAt(parent.getCreatedAt().format(DATE_FORMATTER));
        }
        if (parent.getUpdatedAt() != null) {
            dto.setUpdatedAt(parent.getUpdatedAt().format(DATE_FORMATTER));
        }
        return dto;
    }

    private StudentStatusHistoryResponseDto toStatusHistoryResponseDto(StudentStatusHistory history) {
        StudentStatusHistoryResponseDto dto = new StudentStatusHistoryResponseDto();
        dto.setId(history.getId());
        dto.setStudentId(history.getStudent().getId());
        dto.setPreviousStatus(history.getPreviousStatus());
        dto.setNewStatus(history.getNewStatus());
        dto.setStatusChangeDate(history.getStatusChangeDate());
        if (history.getChangedByUser() != null) {
            dto.setChangedByUserId(history.getChangedByUser().getId());
            dto.setChangedByUserName(history.getChangedByUser().getFirstName() + " " + history.getChangedByUser().getLastName());
        }
        dto.setReason(history.getReason());
        if (history.getCreatedAt() != null) {
            dto.setCreatedAt(history.getCreatedAt().format(DATE_FORMATTER));
        }
        return dto;
    }

    public List<StudentResponseDto> getChildrenByParent(UUID parentId) {
        List<StudentParent> parentRelations = studentParentRepository.findByParentId(parentId);
        return parentRelations.stream()
                .map(sp -> toResponseDto(sp.getStudent()))
                .toList();
    }

    /**
     * Register a new student with user account creation.
     * This creates both the User account and Student profile with proper relationship.
     */
    @Transactional
    public StudentResponseDto registerStudent(StudentRegistrationDto dto) {
        log.info("Registering new student with user account: {} {}", dto.getFirstName(), dto.getLastName());

        // Check if email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        // Generate default password
        String defaultPassword = PasswordGenerator.generateSICMSSPassword();
        log.info("Generated default password for student: {}", dto.getEmail());

        // Create User account
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getEmail()); // Use email as username
        user.setPasswordHash(passwordEncoder.encode(defaultPassword));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(UserRole.STUDENT);
        user.setPasswordChangeRequired(true); // Require password change on first login

        User savedUser = userRepository.save(user);
        log.info("User account created for student with ID: {}", savedUser.getId());

        // Generate permanent student ID
        String studentId = studentIdGeneratorService.generatePermanentStudentId();
        
        // Generate admission number
        String admissionNumber = studentIdGeneratorService.generateAdmissionNumber(dto.getAdmissionDate());

        // Create Student profile
        Student student = new Student();
        student.setStudentId(studentId);
        student.setAdmissionNumber(admissionNumber);
        student.setFirstName(dto.getFirstName());
        student.setMiddleName(dto.getMiddleName());
        student.setLastName(dto.getLastName());
        student.setGender(Gender.valueOf(dto.getGender()));
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setNationality(dto.getNationality());
        student.setProfileImage(dto.getProfileImage());
        student.setAddress(dto.getAddress());
        student.setMedicalSummary(dto.getMedicalSummary());
        student.setAdmissionDate(dto.getAdmissionDate());
        student.setPreviousSchool(dto.getPreviousSchool());
        student.setStudentStatus(StudentStatus.ACTIVE);
        student.setUser(savedUser); // Link User to Student

        Student savedStudent = studentRepository.save(student);
        log.info("Student profile created with ID: {}", savedStudent.getId());

        // Create student progression (current class assignment) if department, class, and academic year are provided
        if (dto.getDepartmentId() != null && dto.getClassId() != null && dto.getAcademicYearId() != null) {
            try {
                StudentProgression progression = new StudentProgression();
                progression.setStudent(savedStudent);
                
                // Fetch entities by UUID
                Department department = departmentRepository.findById(dto.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getDepartmentId()));
                SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                        .orElseThrow(() -> new ResourceNotFoundException("Class", "id", dto.getClassId()));
                AcademicYear academicYear = academicYearRepository.findById(dto.getAcademicYearId())
                        .orElseThrow(() -> new ResourceNotFoundException("AcademicYear", "id", dto.getAcademicYearId()));
                
                progression.setDepartment(department);
                progression.setSchoolClass(schoolClass);
                progression.setAcademicYear(academicYear);
                progression.setEnrollmentNumber(admissionNumber);
                progression.setStartDate(dto.getAdmissionDate());
                progression.setCurrent(true);
                
                studentProgressionRepository.save(progression);
                log.info("Student progression created for student: {} in class: {}", studentId, schoolClass.getName());
            } catch (Exception e) {
                log.warn("Could not create student progression for student {}: {}", studentId, e.getMessage());
                // Don't fail registration if progression fails - student is still created
            }
        }

        // Create initial status history
        StudentStatusHistory statusHistory = new StudentStatusHistory();
        statusHistory.setStudent(savedStudent);
        statusHistory.setPreviousStatus(null);
        statusHistory.setNewStatus(StudentStatus.ACTIVE);
        statusHistory.setStatusChangeDate(LocalDateTime.now());
        statusHistory.setChangedByUser(savedUser);
        statusHistory.setReason("Initial registration");

        studentStatusHistoryRepository.save(statusHistory);
        log.info("Student status history created for student: {}", studentId);

        StudentResponseDto responseDto = toResponseDto(savedStudent);
        responseDto.setTemporaryPassword(defaultPassword); // Include temporary password in response

        log.info("Student registration completed successfully: {}", studentId);
        return responseDto;
    }

    /**
     * Register a new parent with user account creation and student assignment.
     * This creates both the User account and assigns parent to specified students.
     */
    @Transactional
    public StudentParentResponseDto registerParent(ParentRegistrationDto dto) {
        log.info("Registering new parent with user account: {} {}", dto.getFirstName(), dto.getLastName());

        // Check if email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        // Generate default password
        String defaultPassword = PasswordGenerator.generateSICMSSPassword();
        log.info("Generated default password for parent: {}", dto.getEmail());

        // Create User account
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getEmail()); // Use email as username
        user.setPasswordHash(passwordEncoder.encode(defaultPassword));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(UserRole.PARENT);
        user.setPasswordChangeRequired(true); // Require password change on first login

        User savedUser = userRepository.save(user);
        log.info("User account created for parent with ID: {}", savedUser.getId());

        // Assign parent to students
        for (UUID studentId : dto.getStudentIds()) {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

            // Check if parent is already assigned to this student
            List<StudentParent> existingParents = studentParentRepository.findByStudentId(studentId);
            boolean alreadyAssigned = existingParents.stream()
                    .anyMatch(sp -> sp.getParent().getId().equals(savedUser.getId()));
            
            if (alreadyAssigned) {
                log.warn("Parent {} already assigned to student {}", savedUser.getId(), studentId);
                continue;
            }

            // Create StudentParent relationship
            StudentParent studentParent = new StudentParent();
            studentParent.setStudent(student);
            studentParent.setParent(savedUser);
            studentParent.setParentName(dto.getFirstName() + " " + dto.getLastName());
            
            // Convert string to enum
            try {
                studentParent.setRelationship(ParentRelationship.valueOf(dto.getRelationship().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid relationship type: {}, defaulting to GUARDIAN", dto.getRelationship());
                studentParent.setRelationship(ParentRelationship.GUARDIAN);
            } catch (NullPointerException e) {
                log.warn("Relationship is null, defaulting to GUARDIAN");
                studentParent.setRelationship(ParentRelationship.GUARDIAN);
            }
            
            studentParent.setPhoneNumber(dto.getPhoneNumber());
            studentParent.setEmail(dto.getEmail());
            studentParent.setAddress(dto.getAddress());
            studentParent.setOccupation(dto.getOccupation());
            studentParent.setIsPrimaryContact(true); // First parent is primary
            studentParent.setIsEmergencyContact(true); // First parent is emergency contact

            studentParentRepository.save(studentParent);
            log.info("Parent {} assigned to student {}", savedUser.getId(), studentId);
        }

        // Create response DTO
        StudentParentResponseDto responseDto = new StudentParentResponseDto();
        responseDto.setParentId(savedUser.getId());
        responseDto.setParentName(dto.getFirstName() + " " + dto.getLastName());
        responseDto.setEmail(dto.getEmail());
        responseDto.setPhoneNumber(dto.getPhoneNumber());
        
        // Convert string relationship to enum for response
        try {
            responseDto.setRelationship(ParentRelationship.valueOf(dto.getRelationship().toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            responseDto.setRelationship(ParentRelationship.GUARDIAN);
        }
        
        responseDto.setTemporaryPassword(defaultPassword); // Include temporary password in response
        responseDto.setStudentIds(dto.getStudentIds());

        log.info("Parent registration completed successfully for user: {}", savedUser.getId());
        return responseDto;
    }

    /**
     * Get student report card with grades and performance data
     */
    @Transactional(readOnly = true)
    public StudentReportCardDto getStudentReportCard(UUID studentId) {
        log.info("Fetching report card for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        // Build student info
        StudentReportCardDto.StudentInfoDto studentInfo = StudentReportCardDto.StudentInfoDto.builder()
                .name(student.getFirstName() + " " + student.getLastName())
                .studentId(student.getStudentId())
                .className("N/A")
                .grade("N/A")
                .department("N/A")
                .academicYear("2024-2025")
                .profileImage(student.getProfileImage() != null ? student.getProfileImage() : (student.getUser() != null ? student.getUser().getProfileImage() : null))
                .build();

        // TODO: Fetch actual grades from grade repository when implemented
        // For now, return empty list as placeholder
        List<StudentReportCardDto.GradeDto> grades = List.of();

        // Calculate overall performance
        double averageScore = grades.isEmpty() ? 0.0 : 
                grades.stream().mapToInt(StudentReportCardDto.GradeDto::getScore).average().orElse(0.0);
        
        StudentReportCardDto.OverallPerformanceDto overallPerformance = StudentReportCardDto.OverallPerformanceDto.builder()
                .averageScore(averageScore)
                .totalSubjects(grades.size())
                .classPosition("N/A") // TODO: Calculate actual position
                .teacherComment("Report card data will be populated when grade system is fully implemented.")
                .build();

        // Generate report ID and metadata
        String reportId = "REPORT-" + student.getStudentId() + "-2026";
        StudentReportCardDto.ReportMetadataDto metadata = StudentReportCardDto.ReportMetadataDto.builder()
                .generatedDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")))
                .reportId(reportId)
                .build();

        return StudentReportCardDto.builder()
                .studentInfo(studentInfo)
                .grades(grades)
                .overallPerformance(overallPerformance)
                .metadata(metadata)
                .build();
    }
}
