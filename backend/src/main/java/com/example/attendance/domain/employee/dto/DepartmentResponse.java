package com.example.attendance.domain.employee.dto;

import com.example.attendance.domain.department.Department;

public record DepartmentResponse(
        Long id,
        String name
) {
    public static DepartmentResponse from(Department department) {
        return new DepartmentResponse(department.getId(), department.getName());
    }
}
