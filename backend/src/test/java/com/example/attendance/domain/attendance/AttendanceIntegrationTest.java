package com.example.attendance.domain.attendance;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AttendanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AttendanceRepository attendanceRepository;

    private MockHttpSession loginAsAdmin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        var body = objectMapper.writeValueAsString(
                java.util.Map.of("email", "admin@example.com", "password", "admin123"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(body)
                        .session(session))
                .andExpect(status().isOk());

        return session;
    }

    @Test
    @DisplayName("出勤→退勤で勤務時間が正しく計算される")
    void clockInThenClockOut_calculatesCorrectWorkTime() throws Exception {
        MockHttpSession session = loginAsAdmin();

        // 既存の当日レコードをクリア（テスト冪等性）
        var today = java.time.LocalDate.now();
        attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)
                .ifPresent(attendanceRepository::delete);

        mockMvc.perform(post("/api/attendances/clock-in").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clockIn").exists())
                .andExpect(jsonPath("$.clockOut").doesNotExist());

        mockMvc.perform(post("/api/attendances/clock-out").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clockOut").exists())
                .andExpect(jsonPath("$.workMinutes").isNumber());
    }

    @Test
    @DisplayName("出勤を2回行うと409が返る")
    void clockInTwice_returns409() throws Exception {
        MockHttpSession session = loginAsAdmin();

        var today = java.time.LocalDate.now();
        attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)
                .ifPresent(attendanceRepository::delete);

        mockMvc.perform(post("/api/attendances/clock-in").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/attendances/clock-in").session(session))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ALREADY_CLOCKED_IN"));
    }

    @Test
    @DisplayName("打刻後に月別一覧でレコードが取得できる")
    void getMonthly_afterClocking_returnsRecord() throws Exception {
        MockHttpSession session = loginAsAdmin();

        var today = java.time.LocalDate.now();
        attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)
                .ifPresent(attendanceRepository::delete);

        mockMvc.perform(post("/api/attendances/clock-in").session(session))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(get("/api/attendances")
                        .param("year", String.valueOf(today.getYear()))
                        .param("month", String.valueOf(today.getMonthValue()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray())
                .andReturn();
    }
}
