package com.example.attendance.auth;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.domain.employee.Employee;
import com.example.attendance.domain.employee.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Employee login(String email, String password) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(
                        "AUTHENTICATION_FAILED",
                        "メールアドレスまたはパスワードが正しくありません",
                        HttpStatus.UNAUTHORIZED));

        if (!employee.isActive()) {
            throw new BusinessException(
                    "AUTHENTICATION_FAILED",
                    "メールアドレスまたはパスワードが正しくありません",
                    HttpStatus.UNAUTHORIZED);
        }

        if (employee.isLocked()) {
            throw new BusinessException(
                    "ACCOUNT_LOCKED",
                    "アカウントがロックされています。30分後に再試行してください",
                    HttpStatus.LOCKED);
        }

        if (!passwordEncoder.matches(password, employee.getPassword())) {
            employee.incrementFailedAttempts();
            employeeRepository.save(employee);
            throw new BusinessException(
                    "AUTHENTICATION_FAILED",
                    "メールアドレスまたはパスワードが正しくありません",
                    HttpStatus.UNAUTHORIZED);
        }

        employee.resetFailedAttempts();
        employeeRepository.save(employee);
        return employee;
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getCurrentUser(Long userId) {
        return employeeRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        "USER_NOT_FOUND",
                        "ユーザーが見つかりません",
                        HttpStatus.NOT_FOUND));
    }
}
