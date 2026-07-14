package com.example.attendance.domain.attendance;

import com.example.attendance.domain.attendance.dto.AttendanceResponse;
import com.example.attendance.domain.attendance.dto.MonthlyAttendanceResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendances")
public class AttendanceController {

    private static final String SESSION_USER_ID = "userId";

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceResponse> clockIn(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Attendance attendance = attendanceService.clockIn(userId);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceResponse> clockOut(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Attendance attendance = attendanceService.clockOut(userId);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @GetMapping("/today")
    public ResponseEntity<AttendanceResponse> getToday(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        Attendance attendance = attendanceService.getToday(userId);
        if (attendance == null) {
            return ResponseEntity.ok(null);
        }
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @GetMapping
    public ResponseEntity<MonthlyAttendanceResponse> getMonthly(
            @RequestParam int year,
            @RequestParam int month,
            HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        List<AttendanceResponse> records = attendanceService.getMonthly(userId, year, month).stream()
                .map(AttendanceResponse::from)
                .toList();
        return ResponseEntity.ok(new MonthlyAttendanceResponse(year, month, records));
    }
}
