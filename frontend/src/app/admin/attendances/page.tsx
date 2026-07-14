'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch, ApiError } from '@/lib/api-client';
import { AttendanceRecord } from '@/lib/types';
import Navigation from '@/components/Navigation';

function formatMinutes(minutes: number | null): string {
  if (minutes === null) return '--';
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}h ${m.toString().padStart(2, '0')}m`;
}

interface AdminAttendanceRecord extends AttendanceRecord {
  employeeName?: string;
  departmentName?: string;
}

export default function AdminAttendancesPage() {
  const { user, loading: authLoading, logout } = useAuth();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [records, setRecords] = useState<AdminAttendanceRecord[]>([]);
  const [editId, setEditId] = useState<number | null>(null);
  const [editClockIn, setEditClockIn] = useState('');
  const [editClockOut, setEditClockOut] = useState('');
  const [editReason, setEditReason] = useState('');

  const fetchAll = useCallback(async () => {
    const data = await apiFetch<AdminAttendanceRecord[]>(`/api/admin/attendances?year=${year}&month=${month}`);
    setRecords(data);
  }, [year, month]);

  useEffect(() => {
    if (user) fetchAll();
  }, [user, fetchAll]);

  const handleEdit = (rec: AdminAttendanceRecord) => {
    setEditId(rec.id);
    setEditClockIn(rec.clockIn ?? '');
    setEditClockOut(rec.clockOut ?? '');
    setEditReason('');
  };

  const handleSave = async () => {
    if (!editId) return;
    try {
      await apiFetch(`/api/admin/attendances/${editId}`, {
        method: 'PUT',
        body: JSON.stringify({ clockIn: editClockIn, clockOut: editClockOut, reason: editReason }),
      });
      setEditId(null);
      fetchAll();
    } catch (err) {
      if (err instanceof ApiError) alert(err.message);
    }
  };

  const prevMonth = () => {
    if (month === 1) { setYear(year - 1); setMonth(12); } else setMonth(month - 1);
  };
  const nextMonth = () => {
    if (month === 12) { setYear(year + 1); setMonth(1); } else setMonth(month + 1);
  };

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-6xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">🔧 勤怠管理</h1>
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
                <th className="text-left p-3">勤務</th>
                <th className="text-left p-3">残業</th>
                <th className="text-left p-3">操作</th>
              </tr>
            </thead>
            <tbody>
              {records.map((rec) => (
                <tr key={`${rec.id}-${rec.workDate}`} className="border-b hover:bg-gray-50">
                  <td className="p-3">{rec.workDate}</td>
                  <td className="p-3">{rec.clockIn ?? '--:--'}</td>
                  <td className="p-3">{rec.clockOut ?? '--:--'}</td>
                  <td className="p-3">{formatMinutes(rec.workMinutes)}</td>
                  <td className="p-3">{formatMinutes(rec.overtimeMinutes)}</td>
                  <td className="p-3">
                    {rec.id && (
                      <button onClick={() => handleEdit(rec)}
                        className="px-2 py-1 text-xs border rounded hover:bg-gray-100">修正</button>
                    )}
                  </td>
                </tr>
              ))}
              {records.length === 0 && (
                <tr><td colSpan={6} className="p-6 text-center text-gray-400">データなし</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </main>

      {editId && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-sm">
            <h2 className="text-xl font-bold mb-4">勤怠修正</h2>
            <div className="space-y-3">
              <div>
                <label className="block text-sm font-medium text-gray-700">出勤時刻</label>
                <input type="time" value={editClockIn} onChange={(e) => setEditClockIn(e.target.value)}
                  className="w-full px-3 py-2 border rounded-md" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">退勤時刻</label>
                <input type="time" value={editClockOut} onChange={(e) => setEditClockOut(e.target.value)}
                  className="w-full px-3 py-2 border rounded-md" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">修正理由 *</label>
                <input type="text" value={editReason} onChange={(e) => setEditReason(e.target.value)}
                  required className="w-full px-3 py-2 border rounded-md" />
              </div>
              <div className="flex gap-2 justify-end pt-2">
                <button onClick={() => setEditId(null)}
                  className="px-4 py-2 border rounded-md hover:bg-gray-50">キャンセル</button>
                <button onClick={handleSave}
                  className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">保存</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
