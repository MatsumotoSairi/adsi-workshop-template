package com.example.attendance.domain.employee;

import com.example.attendance.config.SecurityConfig;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.employee.dto.EmployeeCreateRequest;
import com.example.attendance.domain.enums.Role;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    @DisplayName("ADMIN権限で社員一覧を取得できる")
    @WithMockUser(roles = "ADMIN")
    void getAll_asAdmin_returns200() throws Exception {
        var dept = Department.builder().id(1L).name("営業部").build();
        var employee = Employee.builder().id(1L).name("田中").email("tanaka@example.com")
                .department(dept).role(Role.EMPLOYEE).active(true).build();
        when(employeeService.findAll()).thenReturn(List.of(employee));

        mockMvc.perform(get("/api/admin/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("田中"))
                .andExpect(jsonPath("$[0].role").value("EMPLOYEE"));
    }

    @Test
    @DisplayName("ADMIN権限で社員を登録できる")
    @WithMockUser(roles = "ADMIN")
    void create_asAdmin_returns201() throws Exception {
        var dept = Department.builder().id(1L).name("営業部").build();
        var employee = Employee.builder().id(1L).name("田中太郎").email("tanaka@example.com")
                .department(dept).jobTitle("主任").role(Role.EMPLOYEE).active(true).build();
        when(employeeService.create(any())).thenReturn(employee);

        var request = new EmployeeCreateRequest("田中太郎", "tanaka@example.com", 1L, "主任", "EMPLOYEE", "password123");

        mockMvc.perform(post("/api/admin/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("田中太郎"))
                .andExpect(jsonPath("$.department.name").value("営業部"));
    }

    @Test
    @DisplayName("EMPLOYEE権限では社員一覧にアクセスできない")
    @WithMockUser(roles = "EMPLOYEE")
    void getAll_asEmployee_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/employees"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN権限で社員を無効化できる")
    @WithMockUser(roles = "ADMIN")
    void deactivate_asAdmin_returns200() throws Exception {
        mockMvc.perform(patch("/api/admin/employees/1/deactivate"))
                .andExpect(status().isOk());
    }
}
