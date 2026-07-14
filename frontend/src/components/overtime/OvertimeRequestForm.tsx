'use client';

import { useState } from 'react';
import { apiFetch, ApiError } from '@/lib/api-client';

interface OvertimeRequestFormProps {
  onCreated: () => void;
}

const MINUTES_OPTIONS = [30, 60, 90, 120, 150, 180, 210, 240, 270, 300, 330, 360];

export default function OvertimeRequestForm({ onCreated }: OvertimeRequestFormProps) {
  const [targetDate, setTargetDate] = useState('');
  const [expectedMinutes, setExpectedMinutes] = useState(60);
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const today = new Date().toISOString().split('T')[0];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await apiFetch('/api/overtime-requests', {
        method: 'POST',
        body: JSON.stringify({ targetDate, expectedMinutes, reason }),
      });
      setTargetDate('');
      setReason('');
      setExpectedMinutes(60);
      onCreated();
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message);
      } else {
        setError('エラーが発生しました');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white p-4 rounded-lg border mb-6">
      <h2 className="text-lg font-semibold mb-3">新規残業申請</h2>
      <form onSubmit={handleSubmit} className="space-y-3">
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium text-gray-700">対象日付 *</label>
            <input type="date" value={targetDate} min={today}
              onChange={(e) => setTargetDate(e.target.value)} required
              className="w-full px-3 py-2 border rounded-md" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">予定残業時間 *</label>
            <select value={expectedMinutes} onChange={(e) => setExpectedMinutes(Number(e.target.value))}
              className="w-full px-3 py-2 border rounded-md">
              {MINUTES_OPTIONS.map((m) => (
                <option key={m} value={m}>{m / 60}時間{m % 60 > 0 ? `${m % 60}分` : ''}</option>
              ))}
            </select>
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700">理由 *（200文字以内）</label>
          <textarea value={reason} onChange={(e) => setReason(e.target.value)}
            required maxLength={200} rows={2}
            className="w-full px-3 py-2 border rounded-md" />
        </div>
        {error && <p className="text-red-600 text-sm">{error}</p>}
        <button type="submit" disabled={loading}
          className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50">
          {loading ? '申請中...' : '申請'}
        </button>
      </form>
    </div>
  );
}
