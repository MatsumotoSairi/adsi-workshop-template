package com.example.attendance.domain.attendance;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import com.example.attendance.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AttendanceServiceImplTest {

    private AttendanceRepository attendanceRepository;
    private EmployeeRepository employeeRepository;
    private AttendanceServiceImpl service;

    private Department department;
    private Employee employee;
    private Employee admin;

    @BeforeEach
    void setUp() {
        attendanceRepository = mock(AttendanceRepository.class);
        employeeRepository = mock(EmployeeRepository.class);
        service = new AttendanceServiceImpl(attendanceRepository, employeeRepository);

        department = Department.builder().id(1L).name("営業部").build();
        employee = Employee.builder().id(1L).name("田中").department(department).role(Role.EMPLOYEE).build();
        admin = Employee.builder().id(10L).name("管理者").department(department).role(Role.ADMIN).build();
    }

    @Test
    @DisplayName("出勤打刻ができる")
    void clockIn_noExisting_recordsClockIn() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, LocalDate.now())).thenReturn(Optional.empty());
        when(attendanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = service.clockIn(1L);

        assertThat(result.getClockIn()).isNotNull();
        assertThat(result.getEmployee()).isEqualTo(employee);
    }

    @Test
    @DisplayName("既に出勤済みの場合エラーになる")
    void clockIn_alreadyClockedIn_throwsException() {
        var existing = Attendance.builder().employee(employee).workDate(LocalDate.now())
                .clockIn(LocalTime.of(9, 0)).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, LocalDate.now())).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.clockIn(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("既に出勤打刻済み");
    }

    @Test
    @DisplayName("退勤打刻で勤務時間が計算される")
    void clockOut_afterClockIn_calculatesWorkTime() {
        var existing = Attendance.builder().id(1L).employee(employee).workDate(LocalDate.now())
                .clockIn(LocalTime.of(9, 0)).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, LocalDate.now())).thenReturn(Optional.of(existing));
        when(attendanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = service.clockOut(1L);

        assertThat(result.getClockOut()).isNotNull();
        assertThat(result.getWorkMinutes()).isNotNull();
    }

    @Test
    @DisplayName("出勤していない場合は退勤できない")
    void clockOut_notClockedIn_throwsException() {
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, LocalDate.now())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.clockOut(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("出勤打刻がされていません");
    }

    @Test
    @DisplayName("管理者が勤怠を修正すると再計算される")
    void modify_validInput_recalculates() {
        var existing = Attendance.builder().id(1L).employee(employee).workDate(LocalDate.now())
                .clockIn(LocalTime.of(9, 0)).clockOut(LocalTime.of(18, 0))
                .workMinutes(480).overtimeMinutes(0).build();
        var request = new AttendanceModifyRequest(LocalTime.of(8, 0), LocalTime.of(20, 0), "修正理由");

        when(attendanceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(admin));
        when(attendanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = service.modify(1L, request, 10L);

        assertThat(result.getClockIn()).isEqualTo(LocalTime.of(8, 0));
        assertThat(result.getClockOut()).isEqualTo(LocalTime.of(20, 0));
        assertThat(result.getWorkMinutes()).isEqualTo(660);
        assertThat(result.getOvertimeMinutes()).isEqualTo(180);
        assertThat(result.getModifiedReason()).isEqualTo("修正理由");
    }
}
