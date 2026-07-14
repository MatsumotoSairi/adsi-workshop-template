package com.example.attendance.domain.attendance;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.attendance.dto.AttendanceCreateRequest;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                 EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public Attendance clockIn(Long employeeId) {
        LocalDate today = LocalDate.now();
        Employee employee = findEmployeeById(employeeId);

        attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .ifPresent(a -> {
                    if (a.getClockIn() != null) {
                        throw new BusinessException("ALREADY_CLOCKED_IN", "本日は既に出勤打刻済みです", HttpStatus.CONFLICT);
                    }
                });

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElse(Attendance.builder()
                        .employee(employee)
                        .workDate(today)
                        .build());

        attendance.setClockIn(LocalTime.now().withSecond(0).withNano(0));
        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional
    public Attendance clockOut(Long employeeId) {
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> new BusinessException("NOT_CLOCKED_IN", "出勤打刻がされていません", HttpStatus.CONFLICT));

        if (attendance.getClockIn() == null) {
            throw new BusinessException("NOT_CLOCKED_IN", "出勤打刻がされていません", HttpStatus.CONFLICT);
        }

        if (attendance.getClockOut() != null) {
            throw new BusinessException("ALREADY_CLOCKED_OUT", "本日は既に退勤打刻済みです", HttpStatus.CONFLICT);
        }

        attendance.setClockOut(LocalTime.now().withSecond(0).withNano(0));
        attendance.calculateWorkTime();
        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public Attendance getToday(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, LocalDate.now())
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getMonthly(Long employeeId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return attendanceRepository.findByEmployeeIdAndWorkDateBetween(employeeId, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAllMonthly(int year, int month, Long employeeId, Long departmentId) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);

        List<Attendance> all = attendanceRepository.findByWorkDateBetween(start, end);

        if (employeeId != null) {
            all = all.stream().filter(a -> a.getEmployee().getId().equals(employeeId)).toList();
        }
        if (departmentId != null) {
            all = all.stream().filter(a -> a.getEmployee().getDepartment().getId().equals(departmentId)).toList();
        }

        return all;
    }

    @Override
    @Transactional
    public Attendance modify(Long id, AttendanceModifyRequest request, Long modifiedById) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("ATTENDANCE_NOT_FOUND", "勤怠記録が見つかりません", HttpStatus.NOT_FOUND));

        Employee modifier = findEmployeeById(modifiedById);

        attendance.setClockIn(request.clockIn());
        attendance.setClockOut(request.clockOut());
        attendance.setModifiedBy(modifier);
        attendance.setModifiedReason(request.reason());
        attendance.calculateWorkTime();

        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional
    public Attendance createManual(AttendanceCreateRequest request, Long modifiedById) {
        attendanceRepository.findByEmployeeIdAndWorkDate(request.employeeId(), request.workDate())
                .ifPresent(a -> {
                    throw new BusinessException("ATTENDANCE_EXISTS", "指定日の勤怠記録が既に存在します", HttpStatus.CONFLICT);
                });

        Employee employee = findEmployeeById(request.employeeId());
        Employee modifier = findEmployeeById(modifiedById);

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .workDate(request.workDate())
                .clockIn(request.clockIn())
                .clockOut(request.clockOut())
                .modifiedBy(modifier)
                .modifiedReason(request.reason())
                .build();
        attendance.calculateWorkTime();

        return attendanceRepository.save(attendance);
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("EMPLOYEE_NOT_FOUND", "社員が見つかりません", HttpStatus.NOT_FOUND));
    }
}
