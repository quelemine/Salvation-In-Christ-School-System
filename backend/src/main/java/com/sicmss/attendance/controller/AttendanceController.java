package com.sicmss.attendance.controller;

import com.sicmss.attendance.dto.AttendanceCreateDto;
import com.sicmss.attendance.dto.AttendanceResponseDto;
import com.sicmss.attendance.dto.AttendanceUpdateDto;
import com.sicmss.attendance.entity.AttendanceStatus;
import com.sicmss.attendance.service.AttendanceService;
import com.sicmss.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for attendance operations.
 */
@Tag(name = "Attendance", description = "Attendance management endpoints")
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    /**
     * Create attendance record.
     */
    @Operation(summary = "Create attendance", description = "Create a new attendance record")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceResponseDto>> createAttendance(@Valid @RequestBody AttendanceCreateDto dto) {
        AttendanceResponseDto attendance = attendanceService.createAttendance(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance created successfully", attendance));
    }

    /**
     * Get attendance by ID.
     */
    @Operation(summary = "Get attendance by ID", description = "Get attendance record by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AttendanceResponseDto>> getAttendanceById(@PathVariable UUID id) {
        AttendanceResponseDto attendance = attendanceService.getAttendanceById(id);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    /**
     * Get all attendance records with pagination.
     */
    @Operation(summary = "Get all attendance", description = "Get all attendance records with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Page<AttendanceResponseDto>>> getAllAttendance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "attendanceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AttendanceResponseDto> attendancePage = attendanceService.getAllAttendance(pageable);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendancePage));
    }

    /**
     * Get attendance by student ID.
     */
    @Operation(summary = "Get attendance by student", description = "Get attendance records for a student")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStudent(@PathVariable UUID studentId) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by class ID.
     */
    @Operation(summary = "Get attendance by class", description = "Get attendance records for a class")
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByClass(@PathVariable UUID classId) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByClass(classId);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by date.
     */
    @Operation(summary = "Get attendance by date", description = "Get attendance records for a specific date")
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByDate(@PathVariable LocalDate date) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByDate(date);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by class and date.
     */
    @Operation(summary = "Get attendance by class and date", description = "Get attendance records for a class on a specific date")
    @GetMapping("/class/{classId}/date/{date}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByClassAndDate(
            @PathVariable UUID classId,
            @PathVariable LocalDate date) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByClassAndDate(classId, date);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by student and date range.
     */
    @Operation(summary = "Get attendance by student and date range", description = "Get attendance records for a student within a date range")
    @GetMapping("/student/{studentId}/range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStudentAndDateRange(
            @PathVariable UUID studentId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByStudentAndDateRange(studentId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by class and date range.
     */
    @Operation(summary = "Get attendance by class and date range", description = "Get attendance records for a class within a date range")
    @GetMapping("/class/{classId}/range")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByClassAndDateRange(
            @PathVariable UUID classId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByClassAndDateRange(classId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Get attendance by status.
     */
    @Operation(summary = "Get attendance by status", description = "Get attendance records by status")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStatus(@PathVariable AttendanceStatus status) {
        List<AttendanceResponseDto> attendanceList = attendanceService.getAttendanceByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    /**
     * Update attendance record.
     */
    @Operation(summary = "Update attendance", description = "Update an existing attendance record")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceResponseDto>> updateAttendance(
            @PathVariable UUID id,
            @Valid @RequestBody AttendanceUpdateDto dto) {
        AttendanceResponseDto attendance = attendanceService.updateAttendance(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Attendance updated successfully", attendance));
    }

    /**
     * Delete attendance record.
     */
    @Operation(summary = "Delete attendance", description = "Delete an attendance record")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable UUID id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.ok(ApiResponse.success("Attendance deleted successfully", null));
    }

    /**
     * Get student attendance statistics.
     */
    @Operation(summary = "Get student attendance stats", description = "Get attendance statistics for a student")
    @GetMapping("/student/{studentId}/stats")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Object>> getStudentAttendanceStats(
            @PathVariable UUID studentId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Object stats = attendanceService.getStudentAttendanceStats(studentId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance statistics retrieved successfully", stats));
    }

    /**
     * Get class attendance statistics.
     */
    @Operation(summary = "Get class attendance stats", description = "Get attendance statistics for a class on a specific date")
    @GetMapping("/class/{classId}/stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<Object>> getClassAttendanceStats(
            @PathVariable UUID classId,
            @RequestParam LocalDate date) {
        Object stats = attendanceService.getClassAttendanceStats(classId, date);
        return ResponseEntity.ok(ApiResponse.success("Attendance statistics retrieved successfully", stats));
    }
}
