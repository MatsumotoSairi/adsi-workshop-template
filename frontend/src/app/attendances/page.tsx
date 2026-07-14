'use client';

import { useCallback, useEffect, useState } from 'react';
import { useAuth } from '@/hooks/useAuth';
import Navigation from '@/components/Navigation';
import { apiFetch } from '@/lib/api-client';
import { MonthlyAttendance, AttendanceRecord } from '@/lib/types';

export default function AttendancesPage() {
  const { user, loading, logout } = useAuth();
  const [year, setYear] = useState(() => new Date().getFullYear());
  const [month, setMonth] = useState(() => new Date().getMonth() + 1);
  const [records, setRecords] = useState<AttendanceRecord[]>([]);
  const [fetching, setFetching] = useState(false);

  const fetchMonthly = useCallback(async () => {
    setFetching(true);
    try {
      const data = await apiFetch<MonthlyAttendance>(
        `/api/attendances?year=${year}&month=${month}`,
      );
      setRecords(data.records);
    } catch {
      setRecords([]);
    } finally {
      setFetching(false);
    }
  }, [year, month]);

  useEffect(() => {
    if (user) fetchMonthly();
  }, [user, fetchMonthly]);

  const handlePrevMonth = () => {
    if (month === 1) {
      setYear(year - 1);
      setMonth(12);
    } else {
      setMonth(month - 1);
    }
  };

  const handleNextMonth = () => {
    if (month === 12) {
      setYear(year + 1);
      setMonth(1);
    } else {
      setMonth(month + 1);
    }
  };

  if (loading || !user) return null;

  const daysInMonth = new Date(year, month, 0).getDate();
  const allDays = Array.from({ length: daysInMonth }, (_, i) => {
    const day = i + 1;
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
    const record = records.find((r) => r.workDate === dateStr);
    return { day, dateStr, record };
  });

  const formatTime = (time: string | null | undefined) => {
    if (!time) return '';
    return time.substring(0, 5);
  };

  const formatMinutes = (minutes: number | null | undefined) => {
    if (minutes == null) return '';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return `${h}:${String(m).padStart(2, '0')}`;
  };

  const getDayOfWeek = (dateStr: string) => {
    const d = new Date(dateStr);
    return ['日', '月', '火', '水', '木', '金', '土'][d.getDay()];
  };

  const isWeekend = (dateStr: string) => {
    const d = new Date(dateStr);
    return d.getDay() === 0 || d.getDay() === 6;
  };

  const totalWorkMinutes = records.reduce((sum, r) => sum + (r.workMinutes ?? 0), 0);
  const totalOvertimeMinutes = records.reduce((sum, r) => sum + (r.overtimeMinutes ?? 0), 0);

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-6">勤怠一覧</h1>

        {/* 月セレクター */}
        <div className="flex items-center justify-center gap-4 mb-6">
          <button
            onClick={handlePrevMonth}
            className="px-3 py-1 border rounded hover:bg-gray-100"
          >
            ◀ 前月
          </button>
          <span className="text-xl font-bold">
            {year}年{month}月
          </span>
          <button
            onClick={handleNextMonth}
            className="px-3 py-1 border rounded hover:bg-gray-100"
          >
            翌月 ▶
          </button>
        </div>

        {fetching ? (
          <p className="text-center text-gray-500">読み込み中...</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse border text-sm">
              <thead>
                <tr className="bg-gray-100">
                  <th className="border px-3 py-2 text-left">日付</th>
                  <th className="border px-3 py-2 text-left">曜日</th>
                  <th className="border px-3 py-2 text-center">出勤</th>
                  <th className="border px-3 py-2 text-center">退勤</th>
                  <th className="border px-3 py-2 text-center">勤務時間</th>
                  <th className="border px-3 py-2 text-center">残業時間</th>
                </tr>
              </thead>
              <tbody>
                {allDays.map(({ day, dateStr, record }) => (
                  <tr
                    key={day}
                    className={isWeekend(dateStr) ? 'bg-gray-50 text-gray-400' : ''}
                  >
                    <td className="border px-3 py-2">{day}</td>
                    <td className={`border px-3 py-2 ${
                      getDayOfWeek(dateStr) === '日' ? 'text-red-500' :
                      getDayOfWeek(dateStr) === '土' ? 'text-blue-500' : ''
                    }`}>
                      {getDayOfWeek(dateStr)}
                    </td>
                    <td className="border px-3 py-2 text-center">
                      {record ? formatTime(record.clockIn) : (isWeekend(dateStr) ? '' : '−')}
                    </td>
                    <td className="border px-3 py-2 text-center">
                      {record ? formatTime(record.clockOut) : (isWeekend(dateStr) ? '' : '−')}
                    </td>
                    <td className="border px-3 py-2 text-center">
                      {record ? formatMinutes(record.workMinutes) : ''}
                    </td>
                    <td className="border px-3 py-2 text-center">
                      {record ? formatMinutes(record.overtimeMinutes) : ''}
                    </td>
                  </tr>
                ))}
                {/* 合計行 */}
                <tr className="bg-gray-100 font-bold">
                  <td className="border px-3 py-2" colSpan={4}>合計</td>
                  <td className="border px-3 py-2 text-center">
                    {formatMinutes(totalWorkMinutes)}
                  </td>
                  <td className="border px-3 py-2 text-center">
                    {formatMinutes(totalOvertimeMinutes)}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        )}
      </main>
    </>
  );
}
