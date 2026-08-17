package com.sicmss.finance.controller;

import com.sicmss.common.dto.ApiResponse;
import com.sicmss.finance.dto.StudentFeeCreateDto;
import com.sicmss.finance.dto.StudentFeeResponseDto;
import com.sicmss.finance.entity.PaymentStatus;
import com.sicmss.finance.service.StudentFeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for StudentFee operations.
 */
@Tag(name = "Student Fees", description = "Student fee management endpoints")
@RestController
@RequestMapping("/finance/student-fees")
public class StudentFeeController {

    private final StudentFeeService studentFeeService;

    public StudentFeeController(StudentFeeService studentFeeService) {
        this.studentFeeService = studentFeeService;
    }

    @Operation(summary = "Create a new student fee", description = "Assign a fee structure to a student")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<StudentFeeResponseDto>> createStudentFee(@Valid @RequestBody StudentFeeCreateDto dto) {
        StudentFeeResponseDto createdStudentFee = studentFeeService.createStudentFee(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student fee created successfully", createdStudentFee));
    }

    @Operation(summary = "Get student fee by ID", description = "Retrieve a student fee by its ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<StudentFeeResponseDto>> getStudentFeeById(
            @Parameter(description = "Student fee ID") @PathVariable UUID id) {
        StudentFeeResponseDto studentFee = studentFeeService.getStudentFeeById(id);
        return ResponseEntity.ok(ApiResponse.success(studentFee));
    }

    @Operation(summary = "Get student fees by student", description = "Retrieve all fees for a specific student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<StudentFeeResponseDto>>> getStudentFeesByStudent(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        List<StudentFeeResponseDto> studentFees = studentFeeService.getStudentFeesByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success(studentFees));
    }

    @Operation(summary = "Get all student fees", description = "Retrieve all student fees with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<Page<StudentFeeResponseDto>>> getAllStudentFees(
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Page<StudentFeeResponseDto> studentFees = studentFeeService.getAllStudentFees(pageable);
        return ResponseEntity.ok(ApiResponse.success(studentFees));
    }

    @Operation(summary = "Get student fees by status", description = "Retrieve student fees by payment status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<List<StudentFeeResponseDto>>> getStudentFeesByStatus(
            @Parameter(description = "Payment status") @PathVariable PaymentStatus status) {
        List<StudentFeeResponseDto> studentFees = studentFeeService.getStudentFeesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(studentFees));
    }

    @Operation(summary = "Update student fee payment", description = "Record a payment for a student fee")
    @PostMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT')")
    public ResponseEntity<ApiResponse<StudentFeeResponseDto>> updateStudentFeePayment(
            @Parameter(description = "Student fee ID") @PathVariable UUID id,
            @Parameter(description = "Payment amount") @RequestParam Double amount) {
        StudentFeeResponseDto updatedStudentFee = studentFeeService.updateStudentFeePayment(id, amount);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", updatedStudentFee));
    }
}
