'use client';

import { apiFetch, ApiError } from '@/lib/api-client';
import { AttendanceRecord } from '@/lib/types';

interface ClockButtonProps {
  today: AttendanceRecord | null;
  onClocked: () => void;
}

export default function ClockButton({ today, onClocked }: ClockButtonProps) {
  const canClockIn = !today || !today.clockIn;
  const canClockOut = today?.clockIn && !today?.clockOut;

  const handleClockIn = async () => {
    try {
      await apiFetch('/api/attendances/clock-in', { method: 'POST' });
      onClocked();
    } catch (err) {
      if (err instanceof ApiError) alert(err.message);
    }
  };

  const handleClockOut = async () => {
    try {
      await apiFetch('/api/attendances/clock-out', { method: 'POST' });
      onClocked();
    } catch (err) {
      if (err instanceof ApiError) alert(err.message);
    }
  };

  return (
    <div className="flex gap-4">
      <button
        onClick={handleClockIn}
        disabled={!canClockIn}
        className="px-8 py-4 bg-gradient-to-r from-green-400 to-emerald-500 text-white text-lg font-bold rounded-2xl shadow-lg disabled:opacity-30 disabled:cursor-not-allowed hover:scale-105 active:scale-95 transition-all"
      >
        ⏰ 出勤
      </button>
      <button
        onClick={handleClockOut}
        disabled={!canClockOut}
        className="px-8 py-4 bg-gradient-to-r from-orange-400 to-red-500 text-white text-lg font-bold rounded-2xl shadow-lg disabled:opacity-30 disabled:cursor-not-allowed hover:scale-105 active:scale-95 transition-all"
      >
        🏠 退勤
      </button>
    </div>
  );
}
