package com.example.attendance.auth;

import com.example.attendance.auth.dto.LoginRequest;
import com.example.attendance.domain.employee.Employee;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String SESSION_USER_ID = "userId";
    private static final String SESSION_USER_ROLE = "userRole";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request,
            HttpSession session) {
        Employee employee = authService.login(request.email(), request.password());

        session.setAttribute(SESSION_USER_ID, employee.getId());
        session.setAttribute(SESSION_USER_ROLE, employee.getRole().name());

        return ResponseEntity.ok(toUserResponse(employee));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Employee employee = authService.getCurrentUser(userId);
        return ResponseEntity.ok(toUserResponse(employee));
    }

    private Map<String, Object> toUserResponse(Employee employee) {
        return Map.of(
                "id", employee.getId(),
                "name", employee.getName(),
                "email", employee.getEmail(),
                "department", Map.of(
                        "id", employee.getDepartment().getId(),
                        "name", employee.getDepartment().getName()
                ),
                "jobTitle", employee.getJobTitle() != null ? employee.getJobTitle() : "",
                "role", employee.getRole().name()
        );
    }
}
