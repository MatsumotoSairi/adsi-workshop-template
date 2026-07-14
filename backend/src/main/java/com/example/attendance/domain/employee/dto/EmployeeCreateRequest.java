package com.example.attendance.domain.employee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmployeeCreateRequest(
        @NotBlank(message = "氏名は必須です")
        @Size(max = 100, message = "氏名は100文字以内です")
        String name,

        @NotBlank(message = "メールアドレスは必須です")
        @Email(message = "メールアドレスの形式が正しくありません")
        @Size(max = 255)
        String email,

        @NotNull(message = "部署は必須です")
        Long departmentId,

        @Size(max = 100, message = "役職は100文字以内です")
        String jobTitle,

        @NotBlank(message = "ロールは必須です")
        String role,

        @NotBlank(message = "パスワードは必須です")
        @Size(min = 8, message = "パスワードは8文字以上です")
        String password
) {}
