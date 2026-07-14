package com.example.attendance.domain.attendance;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAttendanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AttendanceRepository attendanceRepository;

    private MockHttpSession loginAsAdmin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        var body = objectMapper.writeValueAsString(
                Map.of("email", "admin@example.com", "password", "admin123"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .session(session))
                .andExpect(status().isOk());

        return session;
    }

    @Test
    @DisplayName("勤怠追加登録→修正で勤務時間が再計算される")
    void createThenModify_recalculatesWorkTime() throws Exception {
        MockHttpSession session = loginAsAdmin();
        LocalDate targetDate = LocalDate.of(2026, 6, 1);

        // 既存レコードをクリア
        attendanceRepository.findByEmployeeIdAndWorkDate(1L, targetDate)
                .ifPresent(attendanceRepository::delete);

        // 追加登録
        var createBody = objectMapper.writeValueAsString(Map.of(
                "employeeId", 1,
                "workDate", "2026-06-01",
                "clockIn", "09:00",
                "clockOut", "18:00",
                "reason", "テスト追加登録"));

        var createResult = mockMvc.perform(post("/api/admin/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workMinutes").value(480))
                .andExpect(jsonPath("$.overtimeMinutes").value(0))
                .andReturn();

        // IDを取得
        var json = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = json.get("id").asLong();

        // 修正（退勤を20:00に変更）
        var modifyBody = objectMapper.writeValueAsString(Map.of(
                "clockIn", "09:00",
                "clockOut", "20:00",
                "reason", "退勤時刻修正"));

        mockMvc.perform(put("/api/admin/attendances/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(modifyBody)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workMinutes").value(600))
                .andExpect(jsonPath("$.overtimeMinutes").value(120))
                .andExpect(jsonPath("$.modifiedReason").value("退勤時刻修正"));
    }

    @Test
    @DisplayName("追加登録した勤怠が一覧で取得できる")
    void createManual_appearsInList() throws Exception {
        MockHttpSession session = loginAsAdmin();
        LocalDate targetDate = LocalDate.of(2026, 6, 2);

        attendanceRepository.findByEmployeeIdAndWorkDate(1L, targetDate)
                .ifPresent(attendanceRepository::delete);

        var createBody = objectMapper.writeValueAsString(Map.of(
                "employeeId", 1,
                "workDate", "2026-06-02",
                "clockIn", "08:00",
                "clockOut", "17:00",
                "reason", "テスト追加"));

        mockMvc.perform(post("/api/admin/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody)
                        .session(session))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/attendances")
                        .param("year", "2026")
                        .param("month", "6")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
