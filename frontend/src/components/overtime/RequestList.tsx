'use client';

import { OvertimeRequestResponse } from '@/lib/types';
import { apiFetch } from '@/lib/api-client';

interface RequestListProps {
  requests: OvertimeRequestResponse[];
  onRefresh: () => void;
}

const STATUS_LABELS: Record<string, { label: string; className: string }> = {
  PENDING: { label: '申請中', className: 'bg-yellow-100 text-yellow-800' },
  APPROVED: { label: '承認済み', className: 'bg-green-100 text-green-800' },
  REJECTED: { label: '却下', className: 'bg-red-100 text-red-800' },
  CANCELLED: { label: '取り下げ', className: 'bg-gray-100 text-gray-800' },
};

export default function RequestList({ requests, onRefresh }: RequestListProps) {
  const handleCancel = async (id: number) => {
    if (!confirm('申請を取り下げますか？')) return;
    await apiFetch(`/api/overtime-requests/${id}/cancel`, { method: 'PATCH' });
    onRefresh();
  };

  if (requests.length === 0) {
    return <p className="text-gray-500 text-sm">申請履歴がありません</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm border-collapse">
        <thead>
          <tr className="border-b bg-gray-50">
            <th className="text-left p-3">対象日付</th>
            <th className="text-left p-3">時間</th>
            <th className="text-left p-3">理由</th>
            <th className="text-left p-3">ステータス</th>
            <th className="text-left p-3">操作</th>
          </tr>
        </thead>
        <tbody>
          {requests.map((req) => {
            const status = STATUS_LABELS[req.status] ?? { label: req.status, className: '' };
            return (
              <tr key={req.id} className="border-b hover:bg-gray-50">
                <td className="p-3">{req.targetDate}</td>
                <td className="p-3">{req.expectedMinutes / 60}h{req.expectedMinutes % 60 > 0 ? ` ${req.expectedMinutes % 60}m` : ''}</td>
                <td className="p-3 max-w-xs truncate">{req.reason}</td>
                <td className="p-3">
                  <span className={`px-2 py-1 rounded text-xs ${status.className}`}>{status.label}</span>
                  {req.status === 'REJECTED' && req.rejectionComment && (
                    <p className="text-xs text-gray-500 mt-1">理由: {req.rejectionComment}</p>
                  )}
                </td>
                <td className="p-3">
                  {req.status === 'PENDING' && (
                    <button onClick={() => handleCancel(req.id)}
                      className="px-2 py-1 text-xs border rounded hover:bg-gray-100">
                      取り下げ
                    </button>
                  )}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
