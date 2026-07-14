package com.example.attendance.domain.employee;

import com.example.attendance.domain.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeTest {

    @Test
    @DisplayName("ロック時刻が未来の場合、isLocked()はtrueを返す")
    void isLocked_lockedUntilInFuture_returnsTrue() {
        var employee = Employee.builder()
                .lockedUntil(LocalDateTime.now().plusMinutes(10))
                .build();

        assertThat(employee.isLocked()).isTrue();
    }

    @Test
    @DisplayName("ロック時刻が過去の場合、isLocked()はfalseを返す")
    void isLocked_lockedUntilInPast_returnsFalse() {
        var employee = Employee.builder()
                .lockedUntil(LocalDateTime.now().minusMinutes(1))
                .build();

        assertThat(employee.isLocked()).isFalse();
    }

    @Test
    @DisplayName("ロック時刻がnullの場合、isLocked()はfalseを返す")
    void isLocked_lockedUntilNull_returnsFalse() {
        var employee = Employee.builder().build();

        assertThat(employee.isLocked()).isFalse();
    }

    @Test
    @DisplayName("4回失敗してもロックされない")
    void incrementFailedAttempts_fourTimes_notLocked() {
        var employee = Employee.builder()
                .failedLoginAttempts(0)
                .build();

        for (int i = 0; i < 4; i++) {
            employee.incrementFailedAttempts();
        }

        assertThat(employee.getFailedLoginAttempts()).isEqualTo(4);
        assertThat(employee.getLockedUntil()).isNull();
    }

    @Test
    @DisplayName("5回失敗するとロックされる")
    void incrementFailedAttempts_fiveTimes_locked() {
        var employee = Employee.builder()
                .failedLoginAttempts(0)
                .build();

        for (int i = 0; i < 5; i++) {
            employee.incrementFailedAttempts();
        }

        assertThat(employee.getFailedLoginAttempts()).isEqualTo(5);
        assertThat(employee.getLockedUntil()).isNotNull();
        assertThat(employee.getLockedUntil()).isAfter(LocalDateTime.now().plusMinutes(29));
    }

    @Test
    @DisplayName("resetFailedAttempts()でカウントとロック時刻がリセットされる")
    void resetFailedAttempts_clearsCountAndLock() {
        var employee = Employee.builder()
                .failedLoginAttempts(5)
                .lockedUntil(LocalDateTime.now().plusMinutes(30))
                .role(Role.EMPLOYEE)
                .build();

        employee.resetFailedAttempts();

        assertThat(employee.getFailedLoginAttempts()).isZero();
        assertThat(employee.getLockedUntil()).isNull();
    }
}
