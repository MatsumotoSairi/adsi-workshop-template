package com.example.attendance.domain.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record AttendanceModifyRequest(
        @NotNull(message = "出勤時刻は必須です")
        LocalTime clockIn,

        @NotNull(message = "退勤時刻は必須です")
        LocalTime clockOut,

        @NotBlank(message = "修正理由は必須です")
        @Size(max = 100, message = "修正理由は100文字以内です")
        String reason
) {}
