package com.example.attendance.domain.attendance;

import com.example.attendance.config.SecurityConfig;
import com.example.attendance.domain.attendance.dto.AdminAttendanceResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminAttendanceController.class)
@Import(SecurityConfig.class)
class AdminAttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AttendanceService attendanceService;

    private static final AdminAttendanceResponse SAMPLE_RESPONSE = new AdminAttendanceResponse(
            1L, 1L, "田中太郎", "営業部",
            LocalDate.of(2026, 7, 10), LocalTime.of(9, 0), LocalTime.of(18, 0),
            480, 0, "管理者", "打刻忘れ修正");

    private MockHttpSession adminSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 10L);
        session.setAttribute("userRole", "ADMIN");
        return session;
    }

    private MockHttpSession employeeSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 1L);
        session.setAttribute("userRole", "EMPLOYEE");
        return session;
    }

    @Test
    @DisplayName("GET /api/admin/attendances: ADMINなら200が返る")
    void getAll_admin_returns200() throws Exception {
        when(attendanceService.getAllMonthly(eq(2026), eq(7), isNull(), isNull()))
                .thenReturn(List.of(SAMPLE_RESPONSE));

        mockMvc.perform(get("/api/admin/attendances")
                        .param("year", "2026")
                        .param("month", "7")
                        .session(adminSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeName").value("田中太郎"))
                .andExpect(jsonPath("$[0].workMinutes").value(480));
    }

    @Test
    @DisplayName("GET /api/admin/attendances: EMPLOYEEなら403が返る")
    void getAll_employee_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/attendances")
                        .param("year", "2026")
                        .param("month", "7")
                        .session(employeeSession()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/admin/attendances/{id}: ADMINが修正すると200が返る")
    void modify_admin_returns200() throws Exception {
        when(attendanceService.modify(eq(1L), any(), eq(10L))).thenReturn(SAMPLE_RESPONSE);

        var body = Map.of("clockIn", "09:00", "clockOut", "18:00", "reason", "打刻忘れ修正");

        mockMvc.perform(put("/api/admin/attendances/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
                        .session(adminSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modifiedReason").value("打刻忘れ修正"));
    }

    @Test
    @DisplayName("PUT /api/admin/attendances/{id}: 理由なしで400が返る")
    void modify_invalidRequest_returns400() throws Exception {
        var body = Map.of("clockIn", "09:00", "clockOut", "18:00", "reason", "");

        mockMvc.perform(put("/api/admin/attendances/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
                        .session(adminSession()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/admin/attendances: ADMINが追加登録すると200が返る")
    void create_admin_returns200() throws Exception {
        when(attendanceService.createManual(any(), eq(10L))).thenReturn(SAMPLE_RESPONSE);

        var body = Map.of(
                "employeeId", 1,
                "workDate", "2026-07-10",
                "clockIn", "09:00",
                "clockOut", "18:00",
                "reason", "打刻忘れ追加");

        mockMvc.perform(post("/api/admin/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
                        .session(adminSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("田中太郎"));
    }
}
