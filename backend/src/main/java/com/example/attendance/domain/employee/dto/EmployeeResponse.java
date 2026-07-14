package com.example.attendance.domain.employee.dto;

import com.example.attendance.domain.employee.Employee;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        DepartmentResponse department,
        String jobTitle,
        String role,
        boolean active
) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                DepartmentResponse.from(employee.getDepartment()),
                employee.getJobTitle() != null ? employee.getJobTitle() : "",
                employee.getRole().name(),
                employee.isActive()
        );
    }
}
