package com.example.attendance.domain.overtime;

import com.example.attendance.config.SecurityConfig;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.enums.RequestStatus;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.overtime.dto.OvertimeRequestCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OvertimeRequestController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class OvertimeRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OvertimeRequestService overtimeRequestService;

    @Test
    @DisplayName("認証済みユーザーが残業申請を作成できる")
    @WithMockUser(roles = "EMPLOYEE")
    void create_authenticated_returns201() throws Exception {
        var dept = Department.builder().id(1L).name("営業部").build();
        var applicant = Employee.builder().id(1L).name("田中").department(dept).role(Role.EMPLOYEE).build();
        var overtimeRequest = OvertimeRequest.builder()
                .id(1L).applicant(applicant).targetDate(LocalDate.of(2026, 7, 15))
                .expectedMinutes(60).reason("資料作成").status(RequestStatus.PENDING)
                .createdAt(LocalDateTime.now()).build();
        when(overtimeRequestService.create(any(), any())).thenReturn(overtimeRequest);

        var request = new OvertimeRequestCreateRequest(LocalDate.of(2026, 7, 15), 60, "資料作成");

        mockMvc.perform(post("/api/overtime-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .sessionAttr("userId", 1L))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.expectedMinutes").value(60));
    }

    @Test
    @DisplayName("MANAGER権限で承認待ち一覧を取得できる")
    @WithMockUser(roles = "MANAGER")
    void getPending_asManager_returns200() throws Exception {
        when(overtimeRequestService.getPending(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/overtime-requests/pending")
                        .sessionAttr("userId", 2L))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("EMPLOYEE権限では承認待ち一覧にアクセスできない")
    @WithMockUser(roles = "EMPLOYEE")
    void getPending_asEmployee_returns403() throws Exception {
        mockMvc.perform(get("/api/overtime-requests/pending"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("MANAGER権限で申請を承認できる")
    @WithMockUser(roles = "MANAGER")
    void approve_asManager_returns200() throws Exception {
        var dept = Department.builder().id(1L).name("営業部").build();
        var applicant = Employee.builder().id(1L).name("田中").department(dept).role(Role.EMPLOYEE).build();
        var overtimeRequest = OvertimeRequest.builder()
                .id(1L).applicant(applicant).targetDate(LocalDate.of(2026, 7, 15))
                .expectedMinutes(60).reason("資料作成").status(RequestStatus.APPROVED)
                .decidedAt(LocalDateTime.now()).createdAt(LocalDateTime.now()).build();
        when(overtimeRequestService.approve(eq(1L), any())).thenReturn(overtimeRequest);

        mockMvc.perform(patch("/api/overtime-requests/1/approve")
                        .sessionAttr("userId", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
