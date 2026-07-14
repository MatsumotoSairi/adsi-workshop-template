package com.example.attendance.domain.employee;

import com.example.attendance.domain.employee.dto.EmployeeCreateRequest;
import com.example.attendance.domain.employee.dto.EmployeeUpdateRequest;

import java.util.List;

public interface EmployeeService {

    Employee create(EmployeeCreateRequest request);

    Employee update(Long id, EmployeeUpdateRequest request);

    void deactivate(Long id);

    void activate(Long id);

    void resetPassword(Long id, String newPassword);

    List<Employee> findAll();

    Employee findById(Long id);
}
