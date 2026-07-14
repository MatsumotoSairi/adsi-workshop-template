package com.example.attendance.domain.overtime.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record OvertimeRequestCreateRequest(
        @NotNull(message = "対象日付は必須です")
        LocalDate targetDate,

        @NotNull(message = "予定残業時間は必須です")
        @Positive(message = "予定残業時間は正の値で入力してください")
        Integer expectedMinutes,

        @NotBlank(message = "理由は必須です")
        @Size(max = 200, message = "理由は200文字以内です")
        String reason
) {}
