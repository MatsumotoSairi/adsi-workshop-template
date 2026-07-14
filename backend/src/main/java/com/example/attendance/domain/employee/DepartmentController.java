package com.example.attendance.domain.employee;

import com.example.attendance.domain.department.DepartmentRepository;
import com.example.attendance.domain.employee.dto.DepartmentResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;

    public DepartmentController(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAll() {
        List<DepartmentResponse> departments = departmentRepository.findAll().stream()
                .map(DepartmentResponse::from)
                .toList();
        return ResponseEntity.ok(departments);
    }
}
