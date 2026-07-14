'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch } from '@/lib/api-client';
import { MonthlyAttendance } from '@/lib/types';
import Navigation from '@/components/Navigation';

function formatMinutes(minutes: number | null): string {
  if (minutes === null) return '--';
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}h ${m.toString().padStart(2, '0')}m`;
}

export default function AttendancesPage() {
  const { user, loading: authLoading, logout } = useAuth();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [data, setData] = useState<MonthlyAttendance | null>(null);

  const fetchMonthly = useCallback(async () => {
    const result = await apiFetch<MonthlyAttendance>(`/api/attendances?year=${year}&month=${month}`);
    setData(result);
  }, [year, month]);

  useEffect(() => {
    if (user) fetchMonthly();
  }, [user, fetchMonthly]);

  const prevMonth = () => {
    if (month === 1) { setYear(year - 1); setMonth(12); }
    else setMonth(month - 1);
  };

  const nextMonth = () => {
    if (month === 12) { setYear(year + 1); setMonth(1); }
    else setMonth(month + 1);
  };

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">📋 勤怠一覧</h1>
        <div className="flex items-center gap-4 mb-4">
          <button onClick={prevMonth} className="px-3 py-1 border rounded-lg hover:bg-gray-100">◀</button>
          <span className="text-lg font-bold">{year}年{month}月</span>
          <button onClick={nextMonth} className="px-3 py-1 border rounded-lg hover:bg-gray-100">▶</button>
        </div>
        <div className="bg-white rounded-xl shadow overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b bg-gray-50">
                <th className="text-left p-3">日付</th>
                <th className="text-left p-3">出勤</th>
                <th className="text-left p-3">退勤</th>
                <th className="text-left p-3">勤務時間</th>
                <th className="text-left p-3">残業</th>
              </tr>
            </thead>
            <tbody>
              {data?.records.map((rec) => (
                <tr key={rec.workDate} className="border-b hover:bg-gray-50">
                  <td className="p-3">{rec.workDate}</td>
                  <td className="p-3">{rec.clockIn ?? '--:--'}</td>
                  <td className="p-3">{rec.clockOut ?? '--:--'}</td>
                  <td className="p-3">{formatMinutes(rec.workMinutes)}</td>
                  <td className="p-3">{formatMinutes(rec.overtimeMinutes)}</td>
                </tr>
              ))}
              {(!data || data.records.length === 0) && (
                <tr><td colSpan={5} className="p-6 text-center text-gray-400">データなし</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </main>
    </>
  );
}
