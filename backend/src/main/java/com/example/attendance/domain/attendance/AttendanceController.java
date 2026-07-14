package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import com.example.attendance.domain.attendance.dto.MonthlyAttendanceResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendances")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceResponse> clockIn() {
        Long employeeId = getCurrentUserId();
        AttendanceResponse response = attendanceService.clockIn(employeeId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceResponse> clockOut() {
        Long employeeId = getCurrentUserId();
        AttendanceResponse response = attendanceService.clockOut(employeeId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/today")
    public ResponseEntity<AttendanceResponse> getToday() {
        Long employeeId = getCurrentUserId();
        return attendanceService.getToday(employeeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(null));
    }

    @GetMapping
    public ResponseEntity<MonthlyAttendanceResponse> getMonthly(
            @RequestParam int year,
            @RequestParam int month) {
        Long employeeId = getCurrentUserId();
        MonthlyAttendanceResponse response = attendanceService.getMonthly(employeeId, year, month);
        return ResponseEntity.ok(response);
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
