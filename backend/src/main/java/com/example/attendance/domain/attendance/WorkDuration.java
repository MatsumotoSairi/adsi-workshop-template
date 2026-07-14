package com.example.attendance.domain.attendance;

import java.time.Duration;
import java.time.LocalTime;

public record WorkDuration(int minutes) {

    private static final int BREAK_DEDUCTION_MINUTES = 60;
    private static final int BREAK_THRESHOLD_MINUTES = 360;
    private static final int STANDARD_WORK_MINUTES = 480;

    public static WorkDuration calculate(LocalTime clockIn, LocalTime clockOut) {
        int totalMinutes = (int) Duration.between(clockIn, clockOut).toMinutes();
        int breakDeduction = totalMinutes > BREAK_THRESHOLD_MINUTES ? BREAK_DEDUCTION_MINUTES : 0;
        return new WorkDuration(totalMinutes - breakDeduction);
    }

    public int overtimeMinutes() {
        return Math.max(0, minutes - STANDARD_WORK_MINUTES);
    }
}
