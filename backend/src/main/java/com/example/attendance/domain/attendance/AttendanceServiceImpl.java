package com.example.attendance.domain.attendance;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.attendance.dto.*;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final Clock clock;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                 EmployeeRepository employeeRepository,
                                 Clock clock) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AttendanceResponse clockIn(Long employeeId) {
        LocalDate today = LocalDate.now(clock);
        Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today);

        if (existing.isPresent()) {
            throw new BusinessException(
                    "ALREADY_CLOCKED_IN",
                    "本日は既に出勤打刻済みです",
                    HttpStatus.CONFLICT);
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException(
                        "USER_NOT_FOUND", "ユーザーが見つかりません", HttpStatus.NOT_FOUND));

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .workDate(today)
                .clockIn(LocalTime.now(clock))
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.from(saved);
    }

    @Override
    @Transactional
    public AttendanceResponse clockOut(Long employeeId) {
        LocalDate today = LocalDate.now(clock);
        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> new BusinessException(
                        "NOT_CLOCKED_IN",
                        "出勤打刻がされていません",
                        HttpStatus.CONFLICT));

        if (attendance.getClockOut() != null) {
            throw new BusinessException(
                    "ALREADY_CLOCKED_OUT",
                    "本日は既に退勤打刻済みです",
                    HttpStatus.CONFLICT);
        }

        attendance.setClockOut(LocalTime.now(clock));
        attendance.calculateWorkTime();

        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AttendanceResponse> getToday(Long employeeId) {
        LocalDate today = LocalDate.now(clock);
        return attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .map(AttendanceResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlyAttendanceResponse getMonthly(Long employeeId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<AttendanceResponse> records = attendanceRepository
                .findByEmployeeIdAndWorkDateBetween(employeeId, start, end)
                .stream()
                .map(AttendanceResponse::from)
                .toList();

        return new MonthlyAttendanceResponse(year, month, records);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminAttendanceResponse> getAllMonthly(int year, int month, Long employeeId, Long departmentId) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        return attendanceRepository.findAllFiltered(start, end, employeeId, departmentId)
                .stream()
                .map(AdminAttendanceResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public AdminAttendanceResponse modify(Long attendanceId, AttendanceModifyRequest request, Long adminId) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new BusinessException(
                        "ATTENDANCE_NOT_FOUND", "勤怠レコードが見つかりません", HttpStatus.NOT_FOUND));

        Employee admin = employeeRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException(
                        "USER_NOT_FOUND", "管理者が見つかりません", HttpStatus.NOT_FOUND));

        attendance.setClockIn(request.clockIn());
        attendance.setClockOut(request.clockOut());
        attendance.calculateWorkTime();
        attendance.setModifiedBy(admin);
        attendance.setModifiedReason(request.reason());

        Attendance saved = attendanceRepository.save(attendance);
        return AdminAttendanceResponse.from(saved);
    }

    @Override
    @Transactional
    public AdminAttendanceResponse createManual(AttendanceCreateRequest request, Long adminId) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new BusinessException(
                        "EMPLOYEE_NOT_FOUND", "社員が見つかりません", HttpStatus.NOT_FOUND));

        Optional<Attendance> existing = attendanceRepository
                .findByEmployeeIdAndWorkDate(request.employeeId(), request.workDate());
        if (existing.isPresent()) {
            throw new BusinessException(
                    "ATTENDANCE_ALREADY_EXISTS",
                    "指定日には既に勤怠レコードが存在します",
                    HttpStatus.CONFLICT);
        }

        Employee admin = employeeRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException(
                        "USER_NOT_FOUND", "管理者が見つかりません", HttpStatus.NOT_FOUND));

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .workDate(request.workDate())
                .clockIn(request.clockIn())
                .clockOut(request.clockOut())
                .modifiedBy(admin)
                .modifiedReason(request.reason())
                .build();
        attendance.calculateWorkTime();

        Attendance saved = attendanceRepository.save(attendance);
        return AdminAttendanceResponse.from(saved);
    }
}
