'use client';

import { useState } from 'react';
import { OvertimeRequestResponse } from '@/lib/types';
import { apiFetch } from '@/lib/api-client';

interface ApprovalListProps {
  requests: OvertimeRequestResponse[];
  onRefresh: () => void;
}

export default function ApprovalList({ requests, onRefresh }: ApprovalListProps) {
  const [rejectId, setRejectId] = useState<number | null>(null);
  const [comment, setComment] = useState('');

  const handleApprove = async (id: number) => {
    await apiFetch(`/api/overtime-requests/${id}/approve`, { method: 'PATCH' });
    onRefresh();
  };

  const handleReject = async () => {
    if (rejectId === null) return;
    await apiFetch(`/api/overtime-requests/${rejectId}/reject`, {
      method: 'PATCH',
      body: JSON.stringify({ comment }),
    });
    setRejectId(null);
    setComment('');
    onRefresh();
  };

  if (requests.length === 0) {
    return <p className="text-gray-500 text-sm">承認待ちの申請はありません</p>;
  }

  return (
    <>
      <div className="overflow-x-auto">
        <table className="w-full text-sm border-collapse">
          <thead>
            <tr className="border-b bg-gray-50">
              <th className="text-left p-3">申請者</th>
              <th className="text-left p-3">対象日付</th>
              <th className="text-left p-3">時間</th>
              <th className="text-left p-3">理由</th>
              <th className="text-left p-3">操作</th>
            </tr>
          </thead>
          <tbody>
            {requests.map((req) => (
              <tr key={req.id} className="border-b hover:bg-gray-50">
                <td className="p-3">{req.applicantName}</td>
                <td className="p-3">{req.targetDate}</td>
                <td className="p-3">{req.expectedMinutes / 60}h{req.expectedMinutes % 60 > 0 ? ` ${req.expectedMinutes % 60}m` : ''}</td>
                <td className="p-3 max-w-xs truncate">{req.reason}</td>
                <td className="p-3">
                  <div className="flex gap-1">
                    <button onClick={() => handleApprove(req.id)}
                      className="px-2 py-1 text-xs bg-green-600 text-white rounded hover:bg-green-700">承認</button>
                    <button onClick={() => setRejectId(req.id)}
                      className="px-2 py-1 text-xs bg-red-600 text-white rounded hover:bg-red-700">却下</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {rejectId !== null && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-sm">
            <h3 className="text-lg font-bold mb-3">却下理由</h3>
            <textarea value={comment} onChange={(e) => setComment(e.target.value)}
              placeholder="理由を入力（任意）" rows={3}
              className="w-full px-3 py-2 border rounded-md mb-3" />
            <div className="flex gap-2 justify-end">
              <button onClick={() => { setRejectId(null); setComment(''); }}
                className="px-4 py-2 border rounded-md hover:bg-gray-50">キャンセル</button>
              <button onClick={handleReject}
                className="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700">却下</button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
