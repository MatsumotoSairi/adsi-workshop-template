package com.example.attendance.domain.employee;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.department.Department;
import com.example.attendance.domain.department.DepartmentRepository;
import com.example.attendance.domain.employee.dto.EmployeeCreateRequest;
import com.example.attendance.domain.employee.dto.EmployeeUpdateRequest;
import com.example.attendance.domain.enums.Role;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Employee create(EmployeeCreateRequest request) {
        if (employeeRepository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException("EMAIL_DUPLICATE", "このメールアドレスは既に使用されています", HttpStatus.CONFLICT);
        }

        Department department = findDepartmentById(request.departmentId());

        Employee employee = Employee.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .department(department)
                .jobTitle(request.jobTitle())
                .role(Role.valueOf(request.role()))
                .active(true)
                .failedLoginAttempts(0)
                .build();

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public Employee update(Long id, EmployeeUpdateRequest request) {
        Employee employee = findById(id);

        if (!employee.getEmail().equals(request.email())
                && employeeRepository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException("EMAIL_DUPLICATE", "このメールアドレスは既に使用されています", HttpStatus.CONFLICT);
        }

        Department department = findDepartmentById(request.departmentId());

        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(department);
        employee.setJobTitle(request.jobTitle());
        employee.setRole(Role.valueOf(request.role()));

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Employee employee = findById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void activate(Long id) {
        Employee employee = findById(id);
        employee.setActive(true);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        Employee employee = findById(id);
        employee.setPassword(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("EMPLOYEE_NOT_FOUND", "社員が見つかりません", HttpStatus.NOT_FOUND));
    }

    private Department findDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("DEPARTMENT_NOT_FOUND", "部署が見つかりません", HttpStatus.NOT_FOUND));
    }
}
