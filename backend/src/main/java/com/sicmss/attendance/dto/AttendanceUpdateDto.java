package com.sicmss.attendance.dto;

import com.sicmss.attendance.entity.AttendanceStatus;
import com.sicmss.common.entity.enums.SyncSource;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for updating attendance records.
 */
public class AttendanceUpdateDto {

    private LocalDate attendanceDate;

    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    private AttendanceStatus status;

    private String remarks;

    // Sync fields for offline support
    private Long clientSyncVersion;
    private SyncSource syncSource;

    // Getters and Setters
    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getClientSyncVersion() {
        return clientSyncVersion;
    }

    public void setClientSyncVersion(Long clientSyncVersion) {
        this.clientSyncVersion = clientSyncVersion;
    }

    public SyncSource getSyncSource() {
        return syncSource;
    }

    public void setSyncSource(SyncSource syncSource) {
        this.syncSource = syncSource;
    }
}
