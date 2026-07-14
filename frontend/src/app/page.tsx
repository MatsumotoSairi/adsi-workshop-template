'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch } from '@/lib/api-client';
import { AttendanceRecord } from '@/lib/types';
import Navigation from '@/components/Navigation';
import ClockButton from '@/components/attendance/ClockButton';
import TodayStatus from '@/components/attendance/TodayStatus';

export default function HomePage() {
  const { user, loading: authLoading, logout } = useAuth();
  const [today, setToday] = useState<AttendanceRecord | null>(null);

  const fetchToday = useCallback(async () => {
    const data = await apiFetch<AttendanceRecord | null>('/api/attendances/today');
    setToday(data);
  }, []);

  useEffect(() => {
    if (user) fetchToday();
  }, [user, fetchToday]);

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-2xl mx-auto p-6 space-y-6">
        <h1 className="text-2xl font-bold">⏰ 打刻</h1>
        <ClockButton today={today} onClocked={fetchToday} />
        <TodayStatus today={today} />
      </main>
    </>
  );
}
