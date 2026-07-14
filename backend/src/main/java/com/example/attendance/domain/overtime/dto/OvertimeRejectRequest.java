package com.example.attendance.domain.overtime.dto;

import jakarta.validation.constraints.Size;

public record OvertimeRejectRequest(
        @Size(max = 200, message = "コメントは200文字以内です")
        String comment
) {}
