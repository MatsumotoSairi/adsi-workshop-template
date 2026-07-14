'use client';

import { AttendanceRecord } from '@/lib/types';

interface TodayStatusProps {
  today: AttendanceRecord | null;
}

function formatMinutes(minutes: number | null): string {
  if (minutes === null) return '--';
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}h ${m.toString().padStart(2, '0')}m`;
}

export default function TodayStatus({ today }: TodayStatusProps) {
  return (
    <div className="bg-white/70 backdrop-blur rounded-2xl p-6 border-2 border-purple-200 shadow-lg">
      <h2 className="text-lg font-bold text-purple-600 mb-4">📊 本日の勤怠</h2>
      <div className="grid grid-cols-2 gap-4">
        <div className="text-center p-3 bg-green-50 rounded-xl">
          <p className="text-sm text-gray-500">出勤</p>
          <p className="text-2xl font-bold text-green-600">{today?.clockIn ?? '--:--'}</p>
        </div>
        <div className="text-center p-3 bg-orange-50 rounded-xl">
          <p className="text-sm text-gray-500">退勤</p>
          <p className="text-2xl font-bold text-orange-600">{today?.clockOut ?? '--:--'}</p>
        </div>
        <div className="text-center p-3 bg-blue-50 rounded-xl">
          <p className="text-sm text-gray-500">勤務時間</p>
          <p className="text-xl font-bold text-blue-600">{formatMinutes(today?.workMinutes ?? null)}</p>
        </div>
        <div className="text-center p-3 bg-red-50 rounded-xl">
          <p className="text-sm text-gray-500">残業</p>
          <p className="text-xl font-bold text-red-600">{formatMinutes(today?.overtimeMinutes ?? null)}</p>
        </div>
      </div>
    </div>
  );
}
