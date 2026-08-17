package com.sicmss.attendance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sicmss.attendance.dto.AttendanceCreateDto;
import com.sicmss.attendance.dto.AttendanceResponseDto;
import com.sicmss.attendance.dto.AttendanceUpdateDto;
import com.sicmss.attendance.entity.Attendance;
import com.sicmss.attendance.entity.AttendanceStatus;
import com.sicmss.attendance.repository.AttendanceRepository;
import com.sicmss.common.entity.enums.SyncSource;
import com.sicmss.common.exception.BadRequestException;
import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.students.entity.Student;
import com.sicmss.students.repository.StudentRepository;
import com.sicmss.sync.entity.SyncQueue;
import com.sicmss.sync.entity.enums.ActionType;
import com.sicmss.sync.entity.enums.SyncStatus;
import com.sicmss.sync.repository.SyncQueueRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for attendance operations.
 */
@Service
@Transactional
public class AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final UserRepository userRepository;
    private final SyncQueueRepository syncQueueRepository;
    private final ObjectMapper objectMapper;

    public AttendanceService(AttendanceRepository attendanceRepository,
                            StudentRepository studentRepository,
                            ClassRepository classRepository,
                            UserRepository userRepository,
                            SyncQueueRepository syncQueueRepository,
                            ObjectMapper objectMapper) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
        this.userRepository = userRepository;
        this.syncQueueRepository = syncQueueRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Create attendance record.
     */
    public AttendanceResponseDto createAttendance(AttendanceCreateDto dto) {
        log.info("Creating attendance for student: {}", dto.getStudentId());

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        // Check if attendance already exists
        if (attendanceRepository.existsByStudentIdAndSchoolClassIdAndAttendanceDate(
                student.getId(), schoolClass.getId(), dto.getAttendanceDate())) {
            throw new BadRequestException("Attendance already exists for this student on this date");
        }

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setSchoolClass(schoolClass);
        attendance.setAttendanceDate(dto.getAttendanceDate());
        attendance.setCheckInTime(dto.getCheckInTime());
        attendance.setCheckOutTime(dto.getCheckOutTime());
        attendance.setStatus(dto.getStatus());
        attendance.setRemarks(dto.getRemarks());
        attendance.setSyncSource(dto.getSyncSource() != null ? dto.getSyncSource() : SyncSource.SERVER);

        if (dto.getMarkedById() != null) {
            User markedBy = userRepository.findById(dto.getMarkedById())
                    .orElse(null);
            attendance.setMarkedBy(markedBy);
        }

        Attendance saved = attendanceRepository.save(attendance);
        log.info("Attendance created successfully: {}", saved.getId());

        // Queue for sync if created from client
        if (attendance.getSyncSource() == SyncSource.CLIENT) {
            queueAttendanceForSync(saved, ActionType.CREATE);
        }

        return toResponseDto(saved);
    }

    /**
     * Get attendance by ID.
     */
    public AttendanceResponseDto getAttendanceById(UUID id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found"));
        return toResponseDto(attendance);
    }

    /**
     * Get all attendance records with pagination.
     */
    public Page<AttendanceResponseDto> getAllAttendance(Pageable pageable) {
        Page<Attendance> attendancePage = attendanceRepository.findAll(pageable);
        return attendancePage.map(this::toResponseDto);
    }

    /**
     * Get attendance by student ID.
     */
    public List<AttendanceResponseDto> getAttendanceByStudent(UUID studentId) {
        List<Attendance> attendanceList = attendanceRepository.findByStudentId(studentId);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by class ID.
     */
    public List<AttendanceResponseDto> getAttendanceByClass(UUID classId) {
        List<Attendance> attendanceList = attendanceRepository.findBySchoolClassId(classId);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by date.
     */
    public List<AttendanceResponseDto> getAttendanceByDate(LocalDate date) {
        List<Attendance> attendanceList = attendanceRepository.findByAttendanceDate(date);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by class and date.
     */
    public List<AttendanceResponseDto> getAttendanceByClassAndDate(UUID classId, LocalDate date) {
        List<Attendance> attendanceList = attendanceRepository.findByClassIdAndDate(classId, date);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by student and date range.
     */
    public List<AttendanceResponseDto> getAttendanceByStudentAndDateRange(UUID studentId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendanceList = attendanceRepository.findByStudentIdAndDateRange(studentId, startDate, endDate);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by class and date range.
     */
    public List<AttendanceResponseDto> getAttendanceByClassAndDateRange(UUID classId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendanceList = attendanceRepository.findByClassIdAndDateRange(classId, startDate, endDate);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Get attendance by status.
     */
    public List<AttendanceResponseDto> getAttendanceByStatus(AttendanceStatus status) {
        List<Attendance> attendanceList = attendanceRepository.findByStatus(status);
        return attendanceList.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    /**
     * Update attendance record.
     */
    public AttendanceResponseDto updateAttendance(UUID id, AttendanceUpdateDto dto) {
        log.info("Updating attendance: {}", id);

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found"));

        // Conflict resolution: check sync version if provided
        if (dto.getClientSyncVersion() != null && 
            attendance.getSyncVersion() != null && 
            !dto.getClientSyncVersion().equals(attendance.getSyncVersion())) {
            log.warn("Sync version mismatch for attendance {}: client={}, server={}", 
                id, dto.getClientSyncVersion(), attendance.getSyncVersion());
            // For now, server wins (latest update)
            // In production, this would trigger a conflict resolution workflow
        }

        if (dto.getAttendanceDate() != null) {
            attendance.setAttendanceDate(dto.getAttendanceDate());
        }
        if (dto.getCheckInTime() != null) {
            attendance.setCheckInTime(dto.getCheckInTime());
        }
        if (dto.getCheckOutTime() != null) {
            attendance.setCheckOutTime(dto.getCheckOutTime());
        }
        if (dto.getStatus() != null) {
            attendance.setStatus(dto.getStatus());
        }
        if (dto.getRemarks() != null) {
            attendance.setRemarks(dto.getRemarks());
        }
        if (dto.getSyncSource() != null) {
            attendance.setSyncSource(dto.getSyncSource());
        }

        Attendance updated = attendanceRepository.save(attendance);
        log.info("Attendance updated successfully: {}", updated.getId());

        // Queue for sync if updated from client
        if (attendance.getSyncSource() == SyncSource.CLIENT) {
            queueAttendanceForSync(updated, ActionType.UPDATE);
        }

        return toResponseDto(updated);
    }

    /**
     * Delete attendance record.
     */
    public void deleteAttendance(UUID id) {
        log.info("Deleting attendance: {}", id);
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found"));
        attendanceRepository.delete(attendance);
        log.info("Attendance deleted successfully: {}", id);
    }

    /**
     * Get attendance statistics for a student.
     */
    public Object getStudentAttendanceStats(UUID studentId, LocalDate startDate, LocalDate endDate) {
        long presentCount = attendanceRepository.countByStudentIdAndDateRangeAndStatus(
                studentId, startDate, endDate, AttendanceStatus.PRESENT);
        long absentCount = attendanceRepository.countByStudentIdAndDateRangeAndStatus(
                studentId, startDate, endDate, AttendanceStatus.ABSENT);
        long lateCount = attendanceRepository.countByStudentIdAndDateRangeAndStatus(
                studentId, startDate, endDate, AttendanceStatus.LATE);
        long excusedCount = attendanceRepository.countByStudentIdAndDateRangeAndStatus(
                studentId, startDate, endDate, AttendanceStatus.EXCUSED);
        long halfDayCount = attendanceRepository.countByStudentIdAndDateRangeAndStatus(
                studentId, startDate, endDate, AttendanceStatus.HALF_DAY);

        long totalCount = presentCount + absentCount + lateCount + excusedCount + halfDayCount;
        double attendancePercentage = totalCount > 0 ? (double) (presentCount + halfDayCount) / totalCount * 100 : 0;

        return new AttendanceStats(
                presentCount, absentCount, lateCount, excusedCount, halfDayCount, totalCount, attendancePercentage);
    }

    /**
     * Get attendance statistics for a class on a specific date.
     */
    public Object getClassAttendanceStats(UUID classId, LocalDate date) {
        long presentCount = attendanceRepository.countByClassIdAndDateAndStatus(
                classId, date, AttendanceStatus.PRESENT);
        long absentCount = attendanceRepository.countByClassIdAndDateAndStatus(
                classId, date, AttendanceStatus.ABSENT);
        long lateCount = attendanceRepository.countByClassIdAndDateAndStatus(
                classId, date, AttendanceStatus.LATE);
        long excusedCount = attendanceRepository.countByClassIdAndDateAndStatus(
                classId, date, AttendanceStatus.EXCUSED);
        long halfDayCount = attendanceRepository.countByClassIdAndDateAndStatus(
                classId, date, AttendanceStatus.HALF_DAY);

        long totalCount = presentCount + absentCount + lateCount + excusedCount + halfDayCount;
        double attendancePercentage = totalCount > 0 ? (double) (presentCount + halfDayCount) / totalCount * 100 : 0;

        return new AttendanceStats(
                presentCount, absentCount, lateCount, excusedCount, halfDayCount, totalCount, attendancePercentage);
    }

    /**
     * Inner class for attendance statistics.
     */
    public static class AttendanceStats {
        private final long present;
        private final long absent;
        private final long late;
        private final long excused;
        private final long halfDay;
        private final long total;
        private final double attendancePercentage;

        public AttendanceStats(long present, long absent, long late, long excused, long halfDay, long total, double attendancePercentage) {
            this.present = present;
            this.absent = absent;
            this.late = late;
            this.excused = excused;
            this.halfDay = halfDay;
            this.total = total;
            this.attendancePercentage = attendancePercentage;
        }

        public long getPresent() { return present; }
        public long getAbsent() { return absent; }
        public long getLate() { return late; }
        public long getExcused() { return excused; }
        public long getHalfDay() { return halfDay; }
        public long getTotal() { return total; }
        public double getAttendancePercentage() { return attendancePercentage; }
    }

    /**
     * Convert entity to DTO.
     */
    private AttendanceResponseDto toResponseDto(Attendance attendance) {
        AttendanceResponseDto dto = new AttendanceResponseDto();
        dto.setId(attendance.getId().toString());
        dto.setStudentId(attendance.getStudent().getId().toString());
        dto.setStudentFirstName(attendance.getStudent().getFirstName());
        dto.setStudentLastName(attendance.getStudent().getLastName());
        dto.setClassId(attendance.getSchoolClass().getId().toString());
        dto.setClassName(attendance.getSchoolClass().getName());
        dto.setAttendanceDate(attendance.getAttendanceDate());
        dto.setCheckInTime(attendance.getCheckInTime());
        dto.setCheckOutTime(attendance.getCheckOutTime());
        dto.setStatus(attendance.getStatus());
        dto.setRemarks(attendance.getRemarks());
        if (attendance.getMarkedBy() != null) {
            dto.setMarkedById(attendance.getMarkedBy().getId().toString());
            dto.setMarkedByFirstName(attendance.getMarkedBy().getFirstName());
            dto.setMarkedByLastName(attendance.getMarkedBy().getLastName());
        }
        dto.setCreatedAt(attendance.getCreatedAt().toString());
        dto.setUpdatedAt(attendance.getUpdatedAt().toString());
        dto.setSyncVersion(attendance.getSyncVersion());
        dto.setSyncSource(attendance.getSyncSource());
        dto.setLastSyncedAt(attendance.getLastSyncedAt() != null ? attendance.getLastSyncedAt().toString() : null);
        return dto;
    }

    /**
     * Queue attendance for synchronization.
     */
    private void queueAttendanceForSync(Attendance attendance, ActionType actionType) {
        try {
            Map<String, Object> payload = Map.of(
                "id", attendance.getId().toString(),
                "studentId", attendance.getStudent().getId().toString(),
                "classId", attendance.getSchoolClass().getId().toString(),
                "attendanceDate", attendance.getAttendanceDate().toString(),
                "checkInTime", attendance.getCheckInTime() != null ? attendance.getCheckInTime().toString() : null,
                "checkOutTime", attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().toString() : null,
                "status", attendance.getStatus().toString(),
                "remarks", attendance.getRemarks(),
                "markedById", attendance.getMarkedBy() != null ? attendance.getMarkedBy().getId().toString() : null,
                "syncVersion", attendance.getSyncVersion()
            );

            SyncQueue syncQueue = new SyncQueue(
                "ATTENDANCE",
                attendance.getId().toString(),
                actionType,
                objectMapper.writeValueAsString(payload)
            );
            syncQueue.setSyncStatus(SyncStatus.COMPLETED); // Already saved to DB
            syncQueue.setProcessedAt(java.time.LocalDateTime.now());
            
            syncQueueRepository.save(syncQueue);
            log.info("Attendance queued for sync: {} action: {}", attendance.getId(), actionType);
            
        } catch (Exception e) {
            log.error("Failed to queue attendance for sync: {}", attendance.getId(), e);
        }
    }
}
