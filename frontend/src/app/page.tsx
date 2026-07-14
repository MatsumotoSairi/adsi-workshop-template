'use client';

import { useCallback, useEffect, useState } from 'react';
import { useAuth } from '@/hooks/useAuth';
import Navigation from '@/components/Navigation';
import { apiFetch, ApiError } from '@/lib/api-client';
import { AttendanceRecord } from '@/lib/types';

export default function HomePage() {
  const { user, loading, logout } = useAuth();
  const [today, setToday] = useState<AttendanceRecord | null>(null);
  const [currentTime, setCurrentTime] = useState(new Date());
  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchToday = useCallback(async () => {
    try {
      const data = await apiFetch<AttendanceRecord | null>('/api/attendances/today');
      setToday(data);
    } catch {
      // 未打刻時は null
    }
  }, []);

  useEffect(() => {
    if (user) fetchToday();
  }, [user, fetchToday]);

  useEffect(() => {
    const timer = setInterval(() => setCurrentTime(new Date()), 1000);
    return () => clearInterval(timer);
  }, []);

  const handleClockIn = async () => {
    setProcessing(true);
    setError(null);
    try {
      const data = await apiFetch<AttendanceRecord>('/api/attendances/clock-in', { method: 'POST' });
      setToday(data);
    } catch (e) {
      if (e instanceof ApiError) setError(e.message);
    } finally {
      setProcessing(false);
    }
  };

  const handleClockOut = async () => {
    setProcessing(true);
    setError(null);
    try {
      const data = await apiFetch<AttendanceRecord>('/api/attendances/clock-out', { method: 'POST' });
      setToday(data);
    } catch (e) {
      if (e instanceof ApiError) setError(e.message);
    } finally {
      setProcessing(false);
    }
  };

  if (loading || !user) return null;

  const canClockIn = !today || !today.clockIn;
  const canClockOut = today?.clockIn != null && today.clockOut == null;

  const formatTime = (time: string | null) => {
    if (!time) return '−';
    return time.substring(0, 5);
  };

  const formatMinutes = (minutes: number | null) => {
    if (minutes == null) return '−';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return `${h}時間${m > 0 ? `${m}分` : ''}`;
  };

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-6">打刻</h1>

        {/* 現在時刻 */}
        <div className="text-center mb-8">
          <p className="text-4xl font-mono font-bold">
            {currentTime.toLocaleTimeString('ja-JP')}
          </p>
          <p className="text-gray-500 mt-1">
            {currentTime.toLocaleDateString('ja-JP', {
              year: 'numeric', month: 'long', day: 'numeric', weekday: 'long',
            })}
          </p>
        </div>

        {/* 打刻ボタン */}
        <div className="flex justify-center gap-4 mb-8">
          <button
            onClick={handleClockIn}
            disabled={!canClockIn || processing}
            className="px-8 py-4 bg-blue-600 text-white text-lg font-bold rounded-lg
                       disabled:bg-gray-300 disabled:cursor-not-allowed
                       hover:bg-blue-700 transition-colors"
          >
            出勤
          </button>
          <button
            onClick={handleClockOut}
            disabled={!canClockOut || processing}
            className="px-8 py-4 bg-red-600 text-white text-lg font-bold rounded-lg
                       disabled:bg-gray-300 disabled:cursor-not-allowed
                       hover:bg-red-700 transition-colors"
          >
            退勤
          </button>
        </div>

        {error && (
          <div className="text-center text-red-600 mb-4">{error}</div>
        )}

        {/* 当日ステータス */}
        <div className="bg-white border rounded-lg p-6">
          <h2 className="text-lg font-bold mb-4">本日の勤怠</h2>
          {!today || !today.clockIn ? (
            <p className="text-gray-500">未出勤</p>
          ) : (
            <div className="grid grid-cols-2 gap-4">
              <div>
                <p className="text-sm text-gray-500">出勤時刻</p>
                <p className="text-xl font-bold">{formatTime(today.clockIn)}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">退勤時刻</p>
                <p className="text-xl font-bold">{formatTime(today.clockOut)}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">勤務時間</p>
                <p className="text-xl font-bold">{formatMinutes(today.workMinutes)}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">残業時間</p>
                <p className="text-xl font-bold">{formatMinutes(today.overtimeMinutes)}</p>
              </div>
            </div>
          )}
        </div>
      </main>
    </>
  );
}
