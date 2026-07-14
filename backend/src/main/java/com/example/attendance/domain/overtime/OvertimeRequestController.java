package com.example.attendance.domain.overtime;

import com.example.attendance.domain.overtime.dto.OvertimeRejectRequest;
import com.example.attendance.domain.overtime.dto.OvertimeRequestCreateRequest;
import com.example.attendance.domain.overtime.dto.OvertimeRequestResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/overtime-requests")
public class OvertimeRequestController {

    private static final String SESSION_USER_ID = "userId";

    private final OvertimeRequestService overtimeRequestService;

    public OvertimeRequestController(OvertimeRequestService overtimeRequestService) {
        this.overtimeRequestService = overtimeRequestService;
    }

    @PostMapping
    public ResponseEntity<OvertimeRequestResponse> create(
            @Valid @RequestBody OvertimeRequestCreateRequest request,
            HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        OvertimeRequest created = overtimeRequestService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(OvertimeRequestResponse.from(created));
    }

    @GetMapping
    public ResponseEntity<List<OvertimeRequestResponse>> getMyRequests(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        List<OvertimeRequestResponse> requests = overtimeRequestService.getMyRequests(userId).stream()
                .map(OvertimeRequestResponse::from)
                .toList();
        return ResponseEntity.ok(requests);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        overtimeRequestService.cancel(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/pending")
    public ResponseEntity<List<OvertimeRequestResponse>> getPending(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        List<OvertimeRequestResponse> requests = overtimeRequestService.getPending(userId).stream()
                .map(OvertimeRequestResponse::from)
                .toList();
        return ResponseEntity.ok(requests);
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<OvertimeRequestResponse> approve(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        OvertimeRequest approved = overtimeRequestService.approve(id, userId);
        return ResponseEntity.ok(OvertimeRequestResponse.from(approved));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<OvertimeRequestResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody OvertimeRejectRequest request,
            HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        OvertimeRequest rejected = overtimeRequestService.reject(id, userId, request.comment());
        return ResponseEntity.ok(OvertimeRequestResponse.from(rejected));
    }
}
