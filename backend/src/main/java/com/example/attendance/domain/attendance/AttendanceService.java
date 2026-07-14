package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import com.example.attendance.domain.attendance.dto.MonthlyAttendanceResponse;

import java.util.Optional;

public interface AttendanceService {

    AttendanceResponse clockIn(Long employeeId);

    AttendanceResponse clockOut(Long employeeId);

    Optional<AttendanceResponse> getToday(Long employeeId);

    MonthlyAttendanceResponse getMonthly(Long employeeId, int year, int month);
}
