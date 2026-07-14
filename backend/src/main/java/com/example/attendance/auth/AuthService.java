package com.example.attendance.auth;

import com.example.attendance.domain.employee.Employee;

public interface AuthService {

    Employee login(String email, String password);

    Employee getCurrentUser(Long userId);
}
