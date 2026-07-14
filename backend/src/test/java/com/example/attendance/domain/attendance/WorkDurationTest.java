package com.example.attendance.domain.attendance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class WorkDurationTest {

    @Test
    @DisplayName("9:00-18:00: 勤務480分、残業0分")
    void calculate_standardDay_noOvertime() {
        var duration = WorkDuration.calculate(LocalTime.of(9, 0), LocalTime.of(18, 0));

        assertThat(duration.minutes()).isEqualTo(480);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("9:00-20:00: 勤務600分、残業120分")
    void calculate_withOvertime_calculatesCorrectly() {
        var duration = WorkDuration.calculate(LocalTime.of(9, 0), LocalTime.of(20, 0));

        assertThat(duration.minutes()).isEqualTo(600);
        assertThat(duration.overtimeMinutes()).isEqualTo(120);
    }

    @Test
    @DisplayName("9:00-14:00: 5時間、休憩控除なし")
    void calculate_underSixHours_noBreakDeduction() {
        var duration = WorkDuration.calculate(LocalTime.of(9, 0), LocalTime.of(14, 0));

        assertThat(duration.minutes()).isEqualTo(300);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("9:00-15:00: ちょうど6時間、休憩控除なし")
    void calculate_exactlySixHours_noBreakDeduction() {
        var duration = WorkDuration.calculate(LocalTime.of(9, 0), LocalTime.of(15, 0));

        assertThat(duration.minutes()).isEqualTo(360);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("9:00-15:01: 6時間1分、休憩控除あり→301分")
    void calculate_justOverSixHours_breakDeducted() {
        var duration = WorkDuration.calculate(LocalTime.of(9, 0), LocalTime.of(15, 1));

        assertThat(duration.minutes()).isEqualTo(301);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("8:00-22:00: 長時間勤務、780分、残業300分")
    void calculate_longDay_highOvertime() {
        var duration = WorkDuration.calculate(LocalTime.of(8, 0), LocalTime.of(22, 0));

        assertThat(duration.minutes()).isEqualTo(780);
        assertThat(duration.overtimeMinutes()).isEqualTo(300);
    }
}
