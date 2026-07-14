package com.example.attendance.domain.attendance.dto;

import com.example.attendance.domain.attendance.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceResponse(
        Long id,
        LocalDate workDate,
        LocalTime clockIn,
        LocalTime clockOut,
        Integer workMinutes,
        Integer overtimeMinutes,
        String modifiedByName,
        String modifiedReason
) {
    public static AttendanceResponse from(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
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
