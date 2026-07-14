package com.example.attendance.domain.overtime;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import com.example.attendance.domain.enums.RequestStatus;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.overtime.dto.OvertimeRequestCreateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OvertimeRequestServiceImpl implements OvertimeRequestService {

    private final OvertimeRequestRepository overtimeRequestRepository;
    private final EmployeeRepository employeeRepository;

    public OvertimeRequestServiceImpl(OvertimeRequestRepository overtimeRequestRepository,
                                      EmployeeRepository employeeRepository) {
        this.overtimeRequestRepository = overtimeRequestRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public OvertimeRequest create(Long applicantId, OvertimeRequestCreateRequest request) {
        if (request.targetDate().isBefore(LocalDate.now())) {
            throw new BusinessException("INVALID_DATE", "対象日付は今日以降を指定してください", HttpStatus.BAD_REQUEST);
        }

        if (request.expectedMinutes() % 30 != 0) {
            throw new BusinessException("INVALID_MINUTES", "予定残業時間は30分単位で入力してください", HttpStatus.BAD_REQUEST);
        }

        Employee applicant = findEmployeeById(applicantId);
        Long departmentId = applicant.getDepartment().getId();

        List<Employee> managers = employeeRepository.findByDepartmentIdAndRole(departmentId, Role.MANAGER);
        if (managers.isEmpty()) {
            throw new BusinessException("NO_MANAGER_IN_DEPARTMENT",
                    "所属部署に部門長が設定されていないため申請できません", HttpStatus.BAD_REQUEST);
        }

        OvertimeRequest overtimeRequest = OvertimeRequest.builder()
                .applicant(applicant)
                .targetDate(request.targetDate())
                .expectedMinutes(request.expectedMinutes())
                .reason(request.reason())
                .status(RequestStatus.PENDING)
                .build();

        return overtimeRequestRepository.save(overtimeRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OvertimeRequest> getMyRequests(Long applicantId) {
        return overtimeRequestRepository.findByApplicantId(applicantId);
    }

    @Override
    @Transactional
    public void cancel(Long requestId, Long applicantId) {
        OvertimeRequest request = findRequestById(requestId);

        if (!request.getApplicant().getId().equals(applicantId)) {
            throw new BusinessException("FORBIDDEN", "他人の申請はキャンセルできません", HttpStatus.FORBIDDEN);
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "申請中の申請のみキャンセルできます", HttpStatus.CONFLICT);
        }

        request.setStatus(RequestStatus.CANCELLED);
        overtimeRequestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OvertimeRequest> getPending(Long managerId) {
        Employee manager = findEmployeeById(managerId);
        Long departmentId = manager.getDepartment().getId();
        return overtimeRequestRepository.findByApplicantDepartmentIdAndStatus(departmentId, RequestStatus.PENDING);
    }

    @Override
    @Transactional
    public OvertimeRequest approve(Long requestId, Long managerId) {
        OvertimeRequest request = findRequestById(requestId);
        Employee manager = findEmployeeById(managerId);
        validateManagerDepartment(request, manager);

        request.setStatus(RequestStatus.APPROVED);
        request.setApprover(manager);
        request.setDecidedAt(LocalDateTime.now());

        return overtimeRequestRepository.save(request);
    }

    @Override
    @Transactional
    public OvertimeRequest reject(Long requestId, Long managerId, String comment) {
        OvertimeRequest request = findRequestById(requestId);
        Employee manager = findEmployeeById(managerId);
        validateManagerDepartment(request, manager);

        request.setStatus(RequestStatus.REJECTED);
        request.setApprover(manager);
        request.setRejectionComment(comment);
        request.setDecidedAt(LocalDateTime.now());

        return overtimeRequestRepository.save(request);
    }

    private void validateManagerDepartment(OvertimeRequest request, Employee manager) {
        Long applicantDeptId = request.getApplicant().getDepartment().getId();
        Long managerDeptId = manager.getDepartment().getId();

        if (!applicantDeptId.equals(managerDeptId)) {
            throw new BusinessException("DEPARTMENT_MISMATCH",
                    "他部門の申請は承認できません", HttpStatus.FORBIDDEN);
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS",
                    "申請中の申請のみ承認/却下できます", HttpStatus.CONFLICT);
        }
    }

    private OvertimeRequest findRequestById(Long id) {
        return overtimeRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException("REQUEST_NOT_FOUND", "申請が見つかりません", HttpStatus.NOT_FOUND));
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("EMPLOYEE_NOT_FOUND", "社員が見つかりません", HttpStatus.NOT_FOUND));
    }
}
