package com.example.attendance.domain.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank(message = "パスワードは必須です")
        @Size(min = 8, message = "パスワードは8文字以上です")
        String newPassword
) {}
