package com.example.attendance.domain.attendance;

import com.example.attendance.config.SecurityConfig;
import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import com.example.attendance.domain.attendance.dto.MonthlyAttendanceResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
@Import(SecurityConfig.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceService attendanceService;

    private static final Long EMPLOYEE_ID = 1L;

    private static final AttendanceResponse CLOCK_IN_RESPONSE = new AttendanceResponse(
            1L, LocalDate.of(2026, 7, 14), LocalTime.of(9, 0), null, null, null);

    private static final AttendanceResponse CLOCK_OUT_RESPONSE = new AttendanceResponse(
            1L, LocalDate.of(2026, 7, 14), LocalTime.of(9, 0), LocalTime.of(18, 0), 480, 0);

    private MockHttpSession authenticatedSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", EMPLOYEE_ID);
        session.setAttribute("userRole", "EMPLOYEE");
        return session;
    }

    @Test
    @DisplayName("POST /clock-in: 認証済みユーザーが出勤すると200が返る")
    void clockIn_authenticated_returns200WithAttendance() throws Exception {
        when(attendanceService.clockIn(eq(EMPLOYEE_ID))).thenReturn(CLOCK_IN_RESPONSE);

        mockMvc.perform(post("/api/attendances/clock-in")
                        .session(authenticatedSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clockIn").value("09:00:00"))
                .andExpect(jsonPath("$.workDate").value("2026-07-14"));
    }

    @Test
    @DisplayName("POST /clock-in: 未認証の場合401が返る")
    void clockIn_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/attendances/clock-in"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /clock-out: 認証済みユーザーが退勤すると200と計算結果が返る")
    void clockOut_authenticated_returns200WithCalculation() throws Exception {
        when(attendanceService.clockOut(eq(EMPLOYEE_ID))).thenReturn(CLOCK_OUT_RESPONSE);

        mockMvc.perform(post("/api/attendances/clock-out")
                        .session(authenticatedSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clockOut").value("18:00:00"))
                .andExpect(jsonPath("$.workMinutes").value(480))
                .andExpect(jsonPath("$.overtimeMinutes").value(0));
    }

    @Test
    @DisplayName("GET /today: レコードありの場合200が返る")
    void getToday_hasRecord_returns200() throws Exception {
        when(attendanceService.getToday(eq(EMPLOYEE_ID))).thenReturn(Optional.of(CLOCK_OUT_RESPONSE));

        mockMvc.perform(get("/api/attendances/today")
                        .session(authenticatedSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workMinutes").value(480));
    }

    @Test
    @DisplayName("GET /today: レコードなしの場合200でnullが返る")
    void getToday_noRecord_returns200WithNull() throws Exception {
        when(attendanceService.getToday(eq(EMPLOYEE_ID))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/attendances/today")
                        .session(authenticatedSession()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /?year=2026&month=7: 月別一覧が返る")
    void getMonthly_validParams_returns200() throws Exception {
        var monthly = new MonthlyAttendanceResponse(2026, 7, List.of(CLOCK_OUT_RESPONSE));
        when(attendanceService.getMonthly(eq(EMPLOYEE_ID), eq(2026), eq(7))).thenReturn(monthly);

        mockMvc.perform(get("/api/attendances")
                        .param("year", "2026")
                        .param("month", "7")
                        .session(authenticatedSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.month").value(7))
                .andExpect(jsonPath("$.records").isArray())
                .andExpect(jsonPath("$.records[0].workMinutes").value(480));
    }

    @Test
    @DisplayName("GET /: パラメータ不足で400が返る")
    void getMonthly_missingParams_returns400() throws Exception {
        mockMvc.perform(get("/api/attendances")
                        .session(authenticatedSession()))
                .andExpect(status().isBadRequest());
    }
}
