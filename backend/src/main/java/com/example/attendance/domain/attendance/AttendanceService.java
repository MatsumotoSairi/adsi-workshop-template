package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.*;

import java.util.List;
import java.util.Optional;

public interface AttendanceService {

    AttendanceResponse clockIn(Long employeeId);

    AttendanceResponse clockOut(Long employeeId);

    Optional<AttendanceResponse> getToday(Long employeeId);

    MonthlyAttendanceResponse getMonthly(Long employeeId, int year, int month);

    List<AdminAttendanceResponse> getAllMonthly(int year, int month, Long employeeId, Long departmentId);

    AdminAttendanceResponse modify(Long attendanceId, AttendanceModifyRequest request, Long adminId);

    AdminAttendanceResponse createManual(AttendanceCreateRequest request, Long adminId);
}
