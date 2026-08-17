package com.sicmss.finance.service;

import com.sicmss.common.exception.ConflictException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.finance.dto.BulkFeeAssignDto;
import com.sicmss.finance.dto.StudentFeeAssignDto;
import com.sicmss.finance.dto.StudentFeeCreateDto;
import com.sicmss.finance.dto.StudentFeeResponseDto;
import com.sicmss.finance.dto.StudentFeeUpdateDto;
import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.entity.FeeStructure;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.entity.StudentFee;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.finance.repository.FeeStructureRepository;
import com.sicmss.finance.repository.StudentFeeRepository;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for StudentFee operations.
 */
@Service
public class StudentFeeService {

    private static final Logger log = LoggerFactory.getLogger(StudentFeeService.class);

    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final CurrencyRepository currencyRepository;
    private final ClassRepository classRepository;

    public StudentFeeService(
            StudentFeeRepository studentFeeRepository,
            StudentRepository studentRepository,
            FeeStructureRepository feeStructureRepository,
            CurrencyRepository currencyRepository,
            ClassRepository classRepository) {
        this.studentFeeRepository = studentFeeRepository;
        this.studentRepository = studentRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.currencyRepository = currencyRepository;
        this.classRepository = classRepository;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    @Transactional
    public StudentFeeResponseDto createStudentFee(StudentFeeCreateDto dto) {
        log.info("Creating student fee for student: {}", dto.getStudentId());

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        FeeStructure feeStructure = feeStructureRepository.findById(dto.getFeeStructureId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + dto.getFeeStructureId()));

        Currency currency = currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId()));

        StudentFee studentFee = new StudentFee();
        studentFee.setStudent(student);
        studentFee.setFeeStructure(feeStructure);
        studentFee.setTotalAmount(dto.getTotalAmount());
        studentFee.setCurrency(currency);
        studentFee.setPaidAmount(BigDecimal.ZERO);
        studentFee.setBalanceAmount(dto.getTotalAmount());
        studentFee.setPaymentStatus(PaymentStatus.UNPAID);

        StudentFee savedStudentFee = studentFeeRepository.save(studentFee);
        log.info("Student fee created successfully with ID: {}", savedStudentFee.getId());

        return toResponseDto(savedStudentFee);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public StudentFeeResponseDto getStudentFeeById(UUID id) {
        log.info("Fetching student fee with ID: {}", id);
        StudentFee studentFee = studentFeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student fee not found with ID: " + id));
        return toResponseDto(studentFee);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF', 'TEACHER', 'PARENT', 'STUDENT')")
    public List<StudentFeeResponseDto> getStudentFeesByStudent(UUID studentId) {
        log.info("Fetching student fees for student: {}", studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        List<StudentFee> studentFees = studentFeeRepository.findByStudent(student);
        return studentFees.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public Page<StudentFeeResponseDto> getAllStudentFees(Pageable pageable) {
        log.info("Fetching all student fees with pagination");
        Page<StudentFee> studentFees = studentFeeRepository.findAll(pageable);
        return studentFees.map(this::toResponseDto);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    public List<StudentFeeResponseDto> getStudentFeesByStatus(PaymentStatus status) {
        log.info("Fetching student fees with status: {}", status);
        List<StudentFee> studentFees = studentFeeRepository.findByPaymentStatus(status);
        return studentFees.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public StudentFeeResponseDto updateStudentFee(UUID id, StudentFeeUpdateDto dto) {
        log.info("Updating student fee for ID: {}", id);

        StudentFee studentFee = studentFeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student fee not found with ID: " + id));

        studentFee.setTotalAmount(dto.getTotalAmount());
        studentFee.setCurrency(currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with ID: " + dto.getCurrencyId())));

        StudentFee updatedStudentFee = studentFeeRepository.save(studentFee);
        log.info("Student fee updated successfully with ID: {}", updatedStudentFee.getId());

        return toResponseDto(updatedStudentFee);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public StudentFeeResponseDto updateStudentFeePayment(UUID id, Double paymentAmount) {
        log.info("Updating student fee payment for ID: {} with amount: {}", id, paymentAmount);

        StudentFee studentFee = studentFeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student fee not found with ID: " + id));

        BigDecimal payment = BigDecimal.valueOf(paymentAmount);
        studentFee.setPaidAmount(studentFee.getPaidAmount().add(payment));
        studentFee.setBalanceAmount(studentFee.getTotalAmount().subtract(studentFee.getPaidAmount()));

        if (studentFee.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            studentFee.setPaymentStatus(PaymentStatus.PAID);
            studentFee.setBalanceAmount(BigDecimal.ZERO);
        } else {
            studentFee.setPaymentStatus(PaymentStatus.PARTIAL);
        }

        StudentFee updatedStudentFee = studentFeeRepository.save(studentFee);
        log.info("Student fee payment updated successfully with ID: {}", updatedStudentFee.getId());

        return toResponseDto(updatedStudentFee);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public StudentFeeResponseDto assignFeeToStudent(StudentFeeAssignDto dto) {
        log.info("Assigning fee structure {} to student {}", dto.getFeeStructureId(), dto.getStudentId());

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        FeeStructure feeStructure = feeStructureRepository.findById(dto.getFeeStructureId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + dto.getFeeStructureId()));

        // Check for duplicate assignment
        if (studentFeeRepository.findByStudentAndFeeStructure(student, feeStructure.getId()).isPresent()) {
            throw new ConflictException("Fee already assigned to this student");
        }

        StudentFee studentFee = new StudentFee();
        studentFee.setStudent(student);
        studentFee.setFeeStructure(feeStructure);
        
        // Use provided amount or default to fee structure amount
        BigDecimal amount = dto.getAmount() != null ? dto.getAmount() : feeStructure.getAmount();
        studentFee.setTotalAmount(amount);
        studentFee.setCurrency(feeStructure.getCurrency());
        studentFee.setPaidAmount(BigDecimal.ZERO);
        studentFee.setBalanceAmount(amount);
        studentFee.setPaymentStatus(PaymentStatus.UNPAID);

        StudentFee savedStudentFee = studentFeeRepository.save(studentFee);
        log.info("Fee assigned successfully with ID: {}", savedStudentFee.getId());

        return toResponseDto(savedStudentFee);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public List<StudentFeeResponseDto> bulkAssignFees(BulkFeeAssignDto dto) {
        log.info("Bulk assigning fee structure {} to {} students", dto.getFeeStructureId(), dto.getStudentIds().size());

        FeeStructure feeStructure = feeStructureRepository.findById(dto.getFeeStructureId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + dto.getFeeStructureId()));

        List<StudentFeeResponseDto> results = new ArrayList<>();
        int successCount = 0;
        int skipCount = 0;

        for (UUID studentId : dto.getStudentIds()) {
            try {
                Student student = studentRepository.findById(studentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

                // Check for duplicate assignment
                if (studentFeeRepository.findByStudentAndFeeStructure(student, feeStructure.getId()).isPresent()) {
                    log.info("Skipping student {} - fee already assigned", studentId);
                    skipCount++;
                    continue;
                }

                StudentFee studentFee = new StudentFee();
                studentFee.setStudent(student);
                studentFee.setFeeStructure(feeStructure);
                studentFee.setTotalAmount(feeStructure.getAmount());
                studentFee.setCurrency(feeStructure.getCurrency());
                studentFee.setPaidAmount(BigDecimal.ZERO);
                studentFee.setBalanceAmount(feeStructure.getAmount());
                studentFee.setPaymentStatus(PaymentStatus.UNPAID);

                StudentFee saved = studentFeeRepository.save(studentFee);
                results.add(toResponseDto(saved));
                successCount++;
            } catch (Exception e) {
                log.error("Failed to assign fee to student {}: {}", studentId, e.getMessage());
            }
        }

        log.info("Bulk assignment completed: {} successful, {} skipped", successCount, skipCount);
        return results;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'FINANCE_STAFF')")
    @Transactional
    public List<StudentFeeResponseDto> assignFeeToClass(UUID classId, UUID feeStructureId) {
        log.info("Assigning fee structure {} to class {}", feeStructureId, classId);

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + classId));

        FeeStructure feeStructure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + feeStructureId));

        // Get all students in the class
        List<Student> students = studentRepository.findBySchoolClass(schoolClass);
        List<UUID> studentIds = students.stream().map(Student::getId).toList();

        BulkFeeAssignDto bulkDto = new BulkFeeAssignDto();
        bulkDto.setFeeStructureId(feeStructureId);
        bulkDto.setStudentIds(studentIds);

        return bulkAssignFees(bulkDto);
    }

    @Transactional
    public List<StudentFeeResponseDto> assignFeeToDepartment(String department, UUID feeStructureId) {
        log.info("Assigning fee structure {} to department {}", feeStructureId, department);

        FeeStructure feeStructure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with ID: " + feeStructureId));

        // Get all students in the department
        List<Student> students = studentRepository.findByDepartment(department);
        List<UUID> studentIds = students.stream().map(Student::getId).toList();

        BulkFeeAssignDto bulkDto = new BulkFeeAssignDto();
        bulkDto.setFeeStructureId(feeStructureId);
        bulkDto.setStudentIds(studentIds);

        return bulkAssignFees(bulkDto);
    }

    private StudentFeeResponseDto toResponseDto(StudentFee studentFee) {
        StudentFeeResponseDto dto = new StudentFeeResponseDto();
        dto.setId(studentFee.getId());
        dto.setStudentId(studentFee.getStudent().getId());
        dto.setStudentName(studentFee.getStudent().getFirstName() + " " + studentFee.getStudent().getLastName());
        dto.setStudentIdNumber(studentFee.getStudent().getStudentId());
        dto.setFeeStructureId(studentFee.getFeeStructure().getId());
        dto.setFeeName(studentFee.getFeeStructure().getFeeName());
        dto.setTotalAmount(studentFee.getTotalAmount());
        if (studentFee.getCurrency() != null) {
            dto.setCurrencyId(studentFee.getCurrency().getId());
            dto.setCurrencyCode(studentFee.getCurrency().getCode());
            dto.setCurrencySymbol(studentFee.getCurrency().getSymbol());
        }
        dto.setPaidAmount(studentFee.getPaidAmount());
        dto.setBalanceAmount(studentFee.getBalanceAmount());
        dto.setPaymentStatus(studentFee.getPaymentStatus());
        dto.setCreatedAt(studentFee.getCreatedAt());
        dto.setUpdatedAt(studentFee.getUpdatedAt());
        return dto;
    }
}
