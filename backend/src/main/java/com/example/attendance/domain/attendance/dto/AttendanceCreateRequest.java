package com.example.attendance.domain.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceCreateRequest(
        @NotNull(message = "社員IDは必須です")
        Long employeeId,
        @NotNull(message = "勤務日は必須です")
        LocalDate workDate,
        LocalTime clockIn,
        LocalTime clockOut,
        @NotBlank(message = "登録理由は必須です")
        @Size(max = 100, message = "登録理由は100文字以内で入力してください")
        String reason
) {
}
