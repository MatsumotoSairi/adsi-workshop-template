package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AttendanceCreateRequest;
import com.example.attendance.domain.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attendances")
public class AdminAttendanceController {

    private static final String SESSION_USER_ID = "userId";

    private final AttendanceService attendanceService;

    public AdminAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public ResponseEntity<List<AttendanceResponse>> getAll(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId) {
        List<AttendanceResponse> records = attendanceService.getAllMonthly(year, month, employeeId, departmentId).stream()
                .map(AttendanceResponse::from)
                .toList();
        return ResponseEntity.ok(records);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttendanceResponse> modify(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceModifyRequest request,
            HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Attendance attendance = attendanceService.modify(id, request, userId);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @PostMapping
    public ResponseEntity<AttendanceResponse> create(
            @Valid @RequestBody AttendanceCreateRequest request,
            HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Attendance attendance = attendanceService.createManual(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(AttendanceResponse.from(attendance));
    }
}
