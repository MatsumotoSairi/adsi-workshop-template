package com.example.attendance.domain.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record AttendanceModifyRequest(
        LocalTime clockIn,
        LocalTime clockOut,
        @NotBlank(message = "修正理由は必須です")
        @Size(max = 100, message = "修正理由は100文字以内で入力してください")
        String reason
) {
}
