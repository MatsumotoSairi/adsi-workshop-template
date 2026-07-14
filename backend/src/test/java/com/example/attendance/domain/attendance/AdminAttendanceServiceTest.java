package com.example.attendance.domain.attendance;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.attendance.dto.AdminAttendanceResponse;
import com.example.attendance.domain.attendance.dto.AttendanceCreateRequest;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import com.example.attendance.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private AttendanceServiceImpl service;

    private static final Long ADMIN_ID = 10L;
    private static final Long EMPLOYEE_ID = 1L;
    private static final LocalDate WORK_DATE = LocalDate.of(2026, 7, 10);

    private Employee admin;
    private Employee employee;
    private Department department;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(
                LocalDateTime.of(2026, 7, 14, 9, 0).toInstant(ZoneOffset.of("+09:00")),
                ZoneId.of("Asia/Tokyo")
        );
        service = new AttendanceServiceImpl(attendanceRepository, employeeRepository, fixedClock);

        department = Department.builder().id(1L).name("営業部").build();
        admin = Employee.builder().id(ADMIN_ID).name("管理者").department(department).role(Role.ADMIN).build();
        employee = Employee.builder().id(EMPLOYEE_ID).name("田中太郎").department(department).role(Role.EMPLOYEE).build();
    }

    @Test
    @DisplayName("勤怠修正: 時刻を修正すると勤務時間が再計算される")
    void modify_validRequest_updatesTimesAndRecalculates() {
        var existing = Attendance.builder()
                .id(1L).employee(employee).workDate(WORK_DATE)
                .clockIn(LocalTime.of(9, 0)).clockOut(LocalTime.of(18, 0))
                .workMinutes(480).overtimeMinutes(0).build();
        when(attendanceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findById(ADMIN_ID)).thenReturn(Optional.of(admin));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        var request = new AttendanceModifyRequest(LocalTime.of(9, 0), LocalTime.of(20, 0), "打刻忘れ修正");
        AdminAttendanceResponse result = service.modify(1L, request, ADMIN_ID);

        assertThat(result.clockOut()).isEqualTo(LocalTime.of(20, 0));
        assertThat(result.workMinutes()).isEqualTo(600);
        assertThat(result.overtimeMinutes()).isEqualTo(120);
        assertThat(result.modifiedByName()).isEqualTo("管理者");
        assertThat(result.modifiedReason()).isEqualTo("打刻忘れ修正");
    }

    @Test
    @DisplayName("勤怠修正: 存在しないIDで404エラー")
    void modify_attendanceNotFound_throwsNotFound() {
        when(attendanceRepository.findById(999L)).thenReturn(Optional.empty());

        var request = new AttendanceModifyRequest(LocalTime.of(9, 0), LocalTime.of(18, 0), "修正");
        assertThatThrownBy(() -> service.modify(999L, request, ADMIN_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    var bex = (BusinessException) ex;
                    assertThat(bex.getErrorCode()).isEqualTo("ATTENDANCE_NOT_FOUND");
                });
    }

    @Test
    @DisplayName("追加登録: 未打刻日に新規レコードが作成される")
    void createManual_newRecord_createsAttendance() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, WORK_DATE))
                .thenReturn(Optional.empty());
        when(employeeRepository.findById(ADMIN_ID)).thenReturn(Optional.of(admin));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        var request = new AttendanceCreateRequest(
                EMPLOYEE_ID, WORK_DATE, LocalTime.of(9, 0), LocalTime.of(18, 0), "打刻忘れ追加");
        AdminAttendanceResponse result = service.createManual(request, ADMIN_ID);

        assertThat(result.workDate()).isEqualTo(WORK_DATE);
        assertThat(result.workMinutes()).isEqualTo(480);
        assertThat(result.modifiedByName()).isEqualTo("管理者");
    }

    @Test
    @DisplayName("追加登録: 既存レコードがある日は409エラー")
    void createManual_existingRecord_throwsConflict() {
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        var existing = Attendance.builder().id(1L).employee(employee).workDate(WORK_DATE).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, WORK_DATE))
                .thenReturn(Optional.of(existing));

        var request = new AttendanceCreateRequest(
                EMPLOYEE_ID, WORK_DATE, LocalTime.of(9, 0), LocalTime.of(18, 0), "追加");
        assertThatThrownBy(() -> service.createManual(request, ADMIN_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    var bex = (BusinessException) ex;
                    assertThat(bex.getErrorCode()).isEqualTo("ATTENDANCE_ALREADY_EXISTS");
                });
    }

    @Test
    @DisplayName("全社員月別取得: フィルター条件でレコードが返る")
    void getAllMonthly_withFilters_returnsFilteredRecords() {
        var record = Attendance.builder()
                .id(1L).employee(employee).workDate(WORK_DATE)
                .clockIn(LocalTime.of(9, 0)).clockOut(LocalTime.of(18, 0))
                .workMinutes(480).overtimeMinutes(0).build();
        when(attendanceRepository.findAllFiltered(
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31), null, null))
                .thenReturn(List.of(record));

        List<AdminAttendanceResponse> result = service.getAllMonthly(2026, 7, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).employeeName()).isEqualTo("田中太郎");
    }
}
