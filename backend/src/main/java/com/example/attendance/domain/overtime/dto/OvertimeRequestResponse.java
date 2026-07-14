package com.example.attendance.domain.overtime.dto;

import com.example.attendance.domain.overtime.OvertimeRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record OvertimeRequestResponse(
        Long id,
        String applicantName,
        LocalDate targetDate,
        Integer expectedMinutes,
        String reason,
        String status,
        String rejectionComment,
        LocalDateTime decidedAt,
        LocalDateTime createdAt
) {
    public static OvertimeRequestResponse from(OvertimeRequest request) {
        return new OvertimeRequestResponse(
                request.getId(),
                request.getApplicant().getName(),
                request.getTargetDate(),
                request.getExpectedMinutes(),
                request.getReason(),
                request.getStatus().name(),
                request.getRejectionComment(),
                request.getDecidedAt(),
                request.getCreatedAt()
        );
    }
}
