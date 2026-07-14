package com.example.attendance.domain.overtime;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import com.example.attendance.domain.enums.RequestStatus;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.overtime.dto.OvertimeRequestCreateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OvertimeRequestServiceImplTest {

    private OvertimeRequestRepository overtimeRequestRepository;
    private EmployeeRepository employeeRepository;
    private OvertimeRequestServiceImpl service;

    private Department department;
    private Employee applicant;
    private Employee manager;

    @BeforeEach
    void setUp() {
        overtimeRequestRepository = mock(OvertimeRequestRepository.class);
        employeeRepository = mock(EmployeeRepository.class);
        service = new OvertimeRequestServiceImpl(overtimeRequestRepository, employeeRepository);

        department = Department.builder().id(1L).name("営業部").build();
        applicant = Employee.builder().id(1L).name("田中").department(department).role(Role.EMPLOYEE).build();
        manager = Employee.builder().id(2L).name("鈴木課長").department(department).role(Role.MANAGER).build();
    }

    @Test
    @DisplayName("正常な入力で残業申請を作成できる")
    void create_validInput_createsPendingRequest() {
        var request = new OvertimeRequestCreateRequest(LocalDate.now().plusDays(1), 60, "資料作成");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(applicant));
        when(employeeRepository.findByDepartmentIdAndRole(1L, Role.MANAGER)).thenReturn(List.of(manager));
        when(overtimeRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = service.create(1L, request);

        assertThat(result.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(result.getExpectedMinutes()).isEqualTo(60);
        assertThat(result.getReason()).isEqualTo("資料作成");
    }

    @Test
    @DisplayName("部門長不在の場合エラーになる")
    void create_noManagerInDepartment_throwsException() {
        var request = new OvertimeRequestCreateRequest(LocalDate.now().plusDays(1), 60, "理由");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(applicant));
        when(employeeRepository.findByDepartmentIdAndRole(1L, Role.MANAGER)).thenReturn(List.of());

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("部門長が設定されていない");
    }

    @Test
    @DisplayName("過去日付の場合エラーになる")
    void create_pastDate_throwsException() {
        var request = new OvertimeRequestCreateRequest(LocalDate.now().minusDays(1), 60, "理由");

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("今日以降");
    }

    @Test
    @DisplayName("30分単位でない場合エラーになる")
    void create_invalidMinutes_throwsException() {
        var request = new OvertimeRequestCreateRequest(LocalDate.now().plusDays(1), 45, "理由");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(applicant));

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("30分単位");
    }

    @Test
    @DisplayName("PENDING状態の申請をキャンセルできる")
    void cancel_pendingRequest_cancels() {
        var request = OvertimeRequest.builder().id(1L).applicant(applicant).status(RequestStatus.PENDING).build();
        when(overtimeRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(overtimeRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.cancel(1L, 1L);

        verify(overtimeRequestRepository).save(argThat(r -> r.getStatus() == RequestStatus.CANCELLED));
    }

    @Test
    @DisplayName("APPROVED状態の申請はキャンセルできない")
    void cancel_approvedRequest_throwsException() {
        var request = OvertimeRequest.builder().id(1L).applicant(applicant).status(RequestStatus.APPROVED).build();
        when(overtimeRequestRepository.findById(1L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> service.cancel(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("申請中の申請のみ");
    }

    @Test
    @DisplayName("部門長が自部門の申請を承認できる")
    void approve_ownDepartment_approves() {
        var request = OvertimeRequest.builder().id(1L).applicant(applicant).status(RequestStatus.PENDING).build();
        when(overtimeRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));
        when(overtimeRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = service.approve(1L, 2L);

        assertThat(result.getStatus()).isEqualTo(RequestStatus.APPROVED);
        assertThat(result.getApprover()).isEqualTo(manager);
    }

    @Test
    @DisplayName("他部門の申請は承認できない")
    void approve_otherDepartment_throwsException() {
        var otherDept = Department.builder().id(2L).name("開発部").build();
        var otherEmployee = Employee.builder().id(3L).department(otherDept).role(Role.EMPLOYEE).build();
        var request = OvertimeRequest.builder().id(1L).applicant(otherEmployee).status(RequestStatus.PENDING).build();
        when(overtimeRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));

        assertThatThrownBy(() -> service.approve(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("他部門");
    }

    @Test
    @DisplayName("却下時にコメントを記録できる")
    void reject_withComment_rejects() {
        var request = OvertimeRequest.builder().id(1L).applicant(applicant).status(RequestStatus.PENDING).build();
        when(overtimeRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));
        when(overtimeRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = service.reject(1L, 2L, "対応不要");

        assertThat(result.getStatus()).isEqualTo(RequestStatus.REJECTED);
        assertThat(result.getRejectionComment()).isEqualTo("対応不要");
    }
}
