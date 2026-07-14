package com.example.attendance.domain.employee;

import com.example.attendance.domain.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    List<Employee> findByDepartmentIdAndRole(Long departmentId, Role role);

    List<Employee> findByActiveTrue();
}
