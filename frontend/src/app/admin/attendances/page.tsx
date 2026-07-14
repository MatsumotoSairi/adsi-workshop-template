'use client';

import { useCallback, useEffect, useState } from 'react';
import { useAuth } from '@/hooks/useAuth';
import Navigation from '@/components/Navigation';
import { apiFetch, ApiError } from '@/lib/api-client';

interface AdminAttendanceRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  workDate: string;
  clockIn: string | null;
  clockOut: string | null;
  workMinutes: number | null;
  overtimeMinutes: number | null;
  modifiedByName: string | null;
  modifiedReason: string | null;
}

export default function AdminAttendancesPage() {
  const { user, loading, logout } = useAuth();
  const [year, setYear] = useState(() => new Date().getFullYear());
  const [month, setMonth] = useState(() => new Date().getMonth() + 1);
  const [records, setRecords] = useState<AdminAttendanceRecord[]>([]);
  const [fetching, setFetching] = useState(false);
  const [filterName, setFilterName] = useState('');
  const [filterDept, setFilterDept] = useState('');

  // 修正モーダル
  const [editTarget, setEditTarget] = useState<AdminAttendanceRecord | null>(null);
  const [editClockIn, setEditClockIn] = useState('');
  const [editClockOut, setEditClockOut] = useState('');
  const [editReason, setEditReason] = useState('');
  const [editError, setEditError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const fetchRecords = useCallback(async () => {
    setFetching(true);
    try {
      const data = await apiFetch<AdminAttendanceRecord[]>(
        `/api/admin/attendances?year=${year}&month=${month}`,
      );
      setRecords(data);
    } catch {
      setRecords([]);
    } finally {
      setFetching(false);
    }
  }, [year, month]);

  useEffect(() => {
    if (user) fetchRecords();
  }, [user, fetchRecords]);

  const handlePrevMonth = () => {
    if (month === 1) { setYear(year - 1); setMonth(12); }
    else setMonth(month - 1);
  };

  const handleNextMonth = () => {
    if (month === 12) { setYear(year + 1); setMonth(1); }
    else setMonth(month + 1);
  };

  const openEditDialog = (record: AdminAttendanceRecord) => {
    setEditTarget(record);
    setEditClockIn(record.clockIn ? record.clockIn.substring(0, 5) : '');
    setEditClockOut(record.clockOut ? record.clockOut.substring(0, 5) : '');
    setEditReason('');
    setEditError(null);
  };

  const handleSaveEdit = async () => {
    if (!editTarget) return;
    if (!editReason.trim()) {
      setEditError('修正理由は必須です');
      return;
    }
    setSaving(true);
    setEditError(null);
    try {
      await apiFetch(`/api/admin/attendances/${editTarget.id}`, {
        method: 'PUT',
        body: JSON.stringify({
          clockIn: editClockIn || null,
          clockOut: editClockOut || null,
          reason: editReason,
        }),
      });
      setEditTarget(null);
      fetchRecords();
    } catch (e) {
      if (e instanceof ApiError) setEditError(e.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading || !user) return null;

  const filteredRecords = records.filter((r) => {
    if (filterName && !r.employeeName.includes(filterName)) return false;
    if (filterDept && !r.departmentName.includes(filterDept)) return false;
    return true;
  });

  const formatTime = (time: string | null) => {
    if (!time) return '';
    return time.substring(0, 5);
  };

  const formatMinutes = (minutes: number | null) => {
    if (minutes == null) return '';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return `${h}:${String(m).padStart(2, '0')}`;
  };

  const isAnomaly = (record: AdminAttendanceRecord) => {
    return record.clockIn != null && record.clockOut == null;
  };

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-6xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-6">勤怠管理</h1>

        {/* 月セレクター */}
        <div className="flex items-center justify-center gap-4 mb-4">
          <button onClick={handlePrevMonth} className="px-3 py-1 border rounded hover:bg-gray-100">
            ◀ 前月
          </button>
          <span className="text-xl font-bold">{year}年{month}月</span>
          <button onClick={handleNextMonth} className="px-3 py-1 border rounded hover:bg-gray-100">
            翌月 ▶
          </button>
        </div>

        {/* フィルター */}
        <div className="flex gap-4 mb-4">
          <input
            type="text"
            placeholder="社員名で絞り込み"
            value={filterName}
            onChange={(e) => setFilterName(e.target.value)}
            className="border rounded px-3 py-1 text-sm"
          />
          <input
            type="text"
            placeholder="部署で絞り込み"
            value={filterDept}
            onChange={(e) => setFilterDept(e.target.value)}
            className="border rounded px-3 py-1 text-sm"
          />
        </div>

        {fetching ? (
          <p className="text-center text-gray-500">読み込み中...</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse border text-sm">
              <thead>
                <tr className="bg-gray-100">
                  <th className="border px-2 py-2 text-left">社員名</th>
                  <th className="border px-2 py-2 text-left">部署</th>
                  <th className="border px-2 py-2 text-left">日付</th>
                  <th className="border px-2 py-2 text-center">出勤</th>
                  <th className="border px-2 py-2 text-center">退勤</th>
                  <th className="border px-2 py-2 text-center">勤務時間</th>
                  <th className="border px-2 py-2 text-center">残業</th>
                  <th className="border px-2 py-2 text-center">操作</th>
                </tr>
              </thead>
              <tbody>
                {filteredRecords.map((record) => (
                  <tr
                    key={`${record.employeeId}-${record.workDate}`}
                    className={isAnomaly(record) ? 'bg-yellow-50' : ''}
                  >
                    <td className="border px-2 py-1">{record.employeeName}</td>
                    <td className="border px-2 py-1">{record.departmentName}</td>
                    <td className="border px-2 py-1">{record.workDate}</td>
                    <td className="border px-2 py-1 text-center">{formatTime(record.clockIn)}</td>
                    <td className="border px-2 py-1 text-center">
                      {formatTime(record.clockOut)}
                      {isAnomaly(record) && (
                        <span className="ml-1 text-xs text-red-500">未退勤</span>
                      )}
                    </td>
                    <td className="border px-2 py-1 text-center">{formatMinutes(record.workMinutes)}</td>
                    <td className="border px-2 py-1 text-center">{formatMinutes(record.overtimeMinutes)}</td>
                    <td className="border px-2 py-1 text-center">
                      <button
                        onClick={() => openEditDialog(record)}
                        className="text-blue-600 hover:underline text-xs"
                      >
                        修正
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredRecords.length === 0 && (
                  <tr>
                    <td colSpan={8} className="border px-2 py-4 text-center text-gray-500">
                      データがありません
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        {/* 修正モーダル */}
        {editTarget && (
          <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
            <div className="bg-white rounded-lg p-6 w-96">
              <h2 className="text-lg font-bold mb-4">勤怠修正</h2>
              <p className="text-sm text-gray-500 mb-4">
                {editTarget.employeeName} / {editTarget.workDate}
              </p>
              <div className="space-y-3">
                <div>
                  <label className="block text-sm font-medium mb-1">出勤時刻</label>
                  <input
                    type="time"
                    value={editClockIn}
                    onChange={(e) => setEditClockIn(e.target.value)}
                    className="border rounded px-3 py-1 w-full"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium mb-1">退勤時刻</label>
                  <input
                    type="time"
                    value={editClockOut}
                    onChange={(e) => setEditClockOut(e.target.value)}
                    className="border rounded px-3 py-1 w-full"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium mb-1">
                    修正理由 <span className="text-red-500">*</span>
                  </label>
                  <input
                    type="text"
                    value={editReason}
                    onChange={(e) => setEditReason(e.target.value)}
                    maxLength={100}
                    placeholder="修正理由を入力（必須）"
                    className="border rounded px-3 py-1 w-full"
                  />
                </div>
                {editError && (
                  <p className="text-red-600 text-sm">{editError}</p>
                )}
              </div>
              <div className="flex justify-end gap-2 mt-6">
                <button
                  onClick={() => setEditTarget(null)}
                  className="px-4 py-2 border rounded hover:bg-gray-100"
                >
                  キャンセル
                </button>
                <button
                  onClick={handleSaveEdit}
                  disabled={saving}
                  className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:bg-gray-300"
                >
                  保存
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
    </>
  );
}
