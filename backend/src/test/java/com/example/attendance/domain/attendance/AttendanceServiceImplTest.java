package com.example.attendance.domain.attendance;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import com.example.attendance.domain.attendance.dto.MonthlyAttendanceResponse;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private AttendanceServiceImpl service;

    private static final Long EMPLOYEE_ID = 1L;
    private static final LocalDate TODAY = LocalDate.of(2026, 7, 14);
    private static final LocalTime CLOCK_IN_TIME = LocalTime.of(9, 0);
    private static final LocalTime CLOCK_OUT_TIME = LocalTime.of(18, 0);

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(
                LocalDateTime.of(TODAY, CLOCK_IN_TIME).toInstant(ZoneOffset.of("+09:00")),
                ZoneId.of("Asia/Tokyo")
        );
        service = new AttendanceServiceImpl(attendanceRepository, employeeRepository, fixedClock);
    }

    @Test
    @DisplayName("出勤打刻: 当日未打刻の場合、出勤レコードが作成される")
    void clockIn_noExistingRecord_createsAttendanceWithClockIn() {
        var employee = Employee.builder().id(EMPLOYEE_ID).build();
        when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY)).thenReturn(Optional.empty());
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AttendanceResponse result = service.clockIn(EMPLOYEE_ID);

        assertThat(result.clockIn()).isEqualTo(CLOCK_IN_TIME);
        assertThat(result.clockOut()).isNull();
        assertThat(result.workDate()).isEqualTo(TODAY);
        verify(attendanceRepository).save(any(Attendance.class));
    }

    @Test
    @DisplayName("出勤打刻: 既に出勤済みの場合、409エラーが発生する")
    void clockIn_alreadyClockedIn_throwsConflict409() {
        var existing = Attendance.builder()
                .id(1L).workDate(TODAY).clockIn(CLOCK_IN_TIME).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.clockIn(EMPLOYEE_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    var bex = (BusinessException) ex;
                    assertThat(bex.getErrorCode()).isEqualTo("ALREADY_CLOCKED_IN");
                });
    }

    @Test
    @DisplayName("退勤打刻: 出勤済み・未退勤の場合、退勤が記録され勤務時間が計算される")
    void clockOut_clockedInAndNotOut_recordsClockOutAndCalculates() {
        Clock clockOutClock = Clock.fixed(
                LocalDateTime.of(TODAY, CLOCK_OUT_TIME).toInstant(ZoneOffset.of("+09:00")),
                ZoneId.of("Asia/Tokyo")
        );
        service = new AttendanceServiceImpl(attendanceRepository, employeeRepository, clockOutClock);

        var existing = Attendance.builder()
                .id(1L).workDate(TODAY).clockIn(CLOCK_IN_TIME).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.of(existing));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        AttendanceResponse result = service.clockOut(EMPLOYEE_ID);

        assertThat(result.clockOut()).isEqualTo(CLOCK_OUT_TIME);
        assertThat(result.workMinutes()).isEqualTo(480);
        assertThat(result.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("退勤打刻: 出勤していない場合、409エラーが発生する")
    void clockOut_noClockInToday_throwsConflict409() {
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.clockOut(EMPLOYEE_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    var bex = (BusinessException) ex;
                    assertThat(bex.getErrorCode()).isEqualTo("NOT_CLOCKED_IN");
                });
    }

    @Test
    @DisplayName("退勤打刻: 既に退勤済みの場合、409エラーが発生する")
    void clockOut_alreadyClockedOut_throwsConflict409() {
        var existing = Attendance.builder()
                .id(1L).workDate(TODAY).clockIn(CLOCK_IN_TIME).clockOut(CLOCK_OUT_TIME).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.clockOut(EMPLOYEE_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    var bex = (BusinessException) ex;
                    assertThat(bex.getErrorCode()).isEqualTo("ALREADY_CLOCKED_OUT");
                });
    }

    @Test
    @DisplayName("当日勤怠取得: レコードなしの場合、空のOptionalが返る")
    void getToday_noRecord_returnsEmpty() {
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.empty());

        Optional<AttendanceResponse> result = service.getToday(EMPLOYEE_ID);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("当日勤怠取得: レコードありの場合、DTOが返る")
    void getToday_hasRecord_returnsResponse() {
        var existing = Attendance.builder()
                .id(1L).workDate(TODAY).clockIn(CLOCK_IN_TIME).clockOut(CLOCK_OUT_TIME)
                .workMinutes(480).overtimeMinutes(0).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDate(EMPLOYEE_ID, TODAY))
                .thenReturn(Optional.of(existing));

        Optional<AttendanceResponse> result = service.getToday(EMPLOYEE_ID);

        assertThat(result).isPresent();
        assertThat(result.get().workMinutes()).isEqualTo(480);
    }

    @Test
    @DisplayName("月別勤怠取得: 該当月のレコードが全て返る")
    void getMonthly_returnsAllRecordsInRange() {
        var record1 = Attendance.builder()
                .id(1L).workDate(LocalDate.of(2026, 7, 1))
                .clockIn(LocalTime.of(9, 0)).clockOut(LocalTime.of(18, 0))
                .workMinutes(480).overtimeMinutes(0).build();
        var record2 = Attendance.builder()
                .id(2L).workDate(LocalDate.of(2026, 7, 2))
                .clockIn(LocalTime.of(9, 0)).clockOut(LocalTime.of(20, 0))
                .workMinutes(600).overtimeMinutes(120).build();
        when(attendanceRepository.findByEmployeeIdAndWorkDateBetween(
                EMPLOYEE_ID, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31)))
                .thenReturn(List.of(record1, record2));

        MonthlyAttendanceResponse result = service.getMonthly(EMPLOYEE_ID, 2026, 7);

        assertThat(result.year()).isEqualTo(2026);
        assertThat(result.month()).isEqualTo(7);
        assertThat(result.records()).hasSize(2);
    }
}
