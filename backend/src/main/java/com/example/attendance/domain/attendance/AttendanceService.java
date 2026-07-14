package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AttendanceCreateRequest;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;

import java.util.List;

public interface AttendanceService {

    Attendance clockIn(Long employeeId);

    Attendance clockOut(Long employeeId);

    Attendance getToday(Long employeeId);

    List<Attendance> getMonthly(Long employeeId, int year, int month);

    List<Attendance> getAllMonthly(int year, int month, Long employeeId, Long departmentId);

    Attendance modify(Long id, AttendanceModifyRequest request, Long modifiedById);

    Attendance createManual(AttendanceCreateRequest request, Long modifiedById);
}
