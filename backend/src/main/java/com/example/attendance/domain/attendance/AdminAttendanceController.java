package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AdminAttendanceResponse;
import com.example.attendance.domain.attendance.dto.AttendanceCreateRequest;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attendances")
public class AdminAttendanceController {

    private final AttendanceService attendanceService;

    public AdminAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public ResponseEntity<List<AdminAttendanceResponse>> getAll(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId) {
        List<AdminAttendanceResponse> result = attendanceService.getAllMonthly(year, month, employeeId, departmentId);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminAttendanceResponse> modify(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceModifyRequest request) {
        Long adminId = getCurrentUserId();
        AdminAttendanceResponse result = attendanceService.modify(id, request, adminId);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<AdminAttendanceResponse> create(
            @Valid @RequestBody AttendanceCreateRequest request) {
        Long adminId = getCurrentUserId();
        AdminAttendanceResponse result = attendanceService.createManual(request, adminId);
        return ResponseEntity.ok(result);
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
