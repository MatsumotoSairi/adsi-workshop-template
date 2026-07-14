package com.example.attendance.domain.employee;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.department.DepartmentRepository;
import com.example.attendance.domain.employee.dto.EmployeeCreateRequest;
import com.example.attendance.domain.employee.dto.EmployeeUpdateRequest;
import com.example.attendance.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmployeeServiceImplTest {

    private EmployeeRepository employeeRepository;
    private DepartmentRepository departmentRepository;
    private PasswordEncoder passwordEncoder;
    private EmployeeServiceImpl service;

    private Department department;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        service = new EmployeeServiceImpl(employeeRepository, departmentRepository, passwordEncoder);

        department = Department.builder().id(1L).name("営業部").build();
    }

    @Test
    @DisplayName("正常な入力で社員を登録できる")
    void create_validInput_createsEmployee() {
        var request = new EmployeeCreateRequest("田中太郎", "tanaka@example.com", 1L, "主任", "EMPLOYEE", "password123");
        when(employeeRepository.findByEmail("tanaka@example.com")).thenReturn(Optional.empty());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employee result = service.create(request);

        assertThat(result.getName()).isEqualTo("田中太郎");
        assertThat(result.getEmail()).isEqualTo("tanaka@example.com");
        assertThat(result.getRole()).isEqualTo(Role.EMPLOYEE);
        assertThat(result.isActive()).isTrue();

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("encoded");
    }

    @Test
    @DisplayName("メールアドレス重複時にエラーが発生する")
    void create_duplicateEmail_throwsException() {
        var request = new EmployeeCreateRequest("田中太郎", "existing@example.com", 1L, null, "EMPLOYEE", "password123");
        when(employeeRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(new Employee()));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("メールアドレスは既に使用されています");
    }

    @Test
    @DisplayName("社員情報を編集できる")
    void update_validInput_updatesEmployee() {
        var existing = Employee.builder().id(1L).name("旧名").email("old@example.com")
                .department(department).role(Role.EMPLOYEE).active(true).build();
        var request = new EmployeeUpdateRequest("新名", "new@example.com", 1L, "課長", "MANAGER");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employee result = service.update(1L, request);

        assertThat(result.getName()).isEqualTo("新名");
        assertThat(result.getEmail()).isEqualTo("new@example.com");
        assertThat(result.getRole()).isEqualTo(Role.MANAGER);
    }

    @Test
    @DisplayName("社員を無効化できる")
    void deactivate_activeEmployee_deactivates() {
        var employee = Employee.builder().id(1L).active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.deactivate(1L);

        verify(employeeRepository).save(argThat(e -> !e.isActive()));
    }

    @Test
    @DisplayName("社員を有効化できる")
    void activate_inactiveEmployee_activates() {
        var employee = Employee.builder().id(1L).active(false).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.activate(1L);

        verify(employeeRepository).save(argThat(Employee::isActive));
    }

    @Test
    @DisplayName("パスワードをリセットできる")
    void resetPassword_validInput_updatesPassword() {
        var employee = Employee.builder().id(1L).password("old").build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(passwordEncoder.encode("newpass123")).thenReturn("newencoded");
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.resetPassword(1L, "newpass123");

        verify(employeeRepository).save(argThat(e -> "newencoded".equals(e.getPassword())));
    }
}
