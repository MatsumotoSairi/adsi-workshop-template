package com.example.attendance.domain.attendance.dto;

import com.example.attendance.domain.attendance.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;

public record AdminAttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String departmentName,
        LocalDate workDate,
        LocalTime clockIn,
        LocalTime clockOut,
        Integer workMinutes,
        Integer overtimeMinutes,
        String modifiedByName,
        String modifiedReason
) {
    public static AdminAttendanceResponse from(Attendance attendance) {
        return new AdminAttendanceResponse(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getName(),
                attendance.getEmployee().getDepartment().getName(),
                attendance.getWorkDate(),
                attendance.getClockIn(),
                attendance.getClockOut(),
                attendance.getWorkMinutes(),
                attendance.getOvertimeMinutes(),
                attendance.getModifiedBy() != null ? attendance.getModifiedBy().getName() : null,
                attendance.getModifiedReason()
        );
    }
}
