'use client';

import { Employee } from '@/lib/types';
import { apiFetch } from '@/lib/api-client';

interface EmployeeTableProps {
  employees: Employee[];
  onEdit: (employee: Employee) => void;
  onRefresh: () => void;
}

const ROLE_LABELS: Record<string, string> = {
  EMPLOYEE: '一般社員',
  MANAGER: '部門長',
  ADMIN: '管理者',
};

export default function EmployeeTable({ employees, onEdit, onRefresh }: EmployeeTableProps) {

  const handleToggleActive = async (employee: Employee) => {
    const action = employee.active ? 'deactivate' : 'activate';
    await apiFetch(`/api/admin/employees/${employee.id}/${action}`, { method: 'PATCH' });
    onRefresh();
  };

  const handleResetPassword = async (employee: Employee) => {
    const newPassword = prompt('新しいパスワードを入力（8文字以上）');
    if (!newPassword || newPassword.length < 8) return;
    await apiFetch(`/api/admin/employees/${employee.id}/reset-password`, {
      method: 'PATCH',
      body: JSON.stringify({ newPassword }),
    });
    alert('パスワードをリセットしました');
  };

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm border-collapse">
        <thead>
          <tr className="border-b bg-gray-50">
            <th className="text-left p-3">氏名</th>
            <th className="text-left p-3">メール</th>
            <th className="text-left p-3">部署</th>
            <th className="text-left p-3">役職</th>
            <th className="text-left p-3">ロール</th>
            <th className="text-left p-3">状態</th>
            <th className="text-left p-3">操作</th>
          </tr>
        </thead>
        <tbody>
          {employees.map((emp) => (
            <tr key={emp.id} className="border-b hover:bg-gray-50">
              <td className="p-3">{emp.name}</td>
              <td className="p-3 text-gray-600">{emp.email}</td>
              <td className="p-3">{emp.department.name}</td>
              <td className="p-3">{emp.jobTitle}</td>
              <td className="p-3">
                <span className="px-2 py-1 rounded text-xs bg-gray-100">
                  {ROLE_LABELS[emp.role] ?? emp.role}
                </span>
              </td>
              <td className="p-3">
                <span className={`px-2 py-1 rounded text-xs ${emp.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}`}>
                  {emp.active ? '有効' : '無効'}
                </span>
              </td>
              <td className="p-3">
                <div className="flex gap-1">
                  <button onClick={() => onEdit(emp)}
                    className="px-2 py-1 text-xs border rounded hover:bg-gray-100">編集</button>
                  <button onClick={() => handleToggleActive(emp)}
                    className="px-2 py-1 text-xs border rounded hover:bg-gray-100">
                    {emp.active ? '無効化' : '有効化'}
                  </button>
                  <button onClick={() => handleResetPassword(emp)}
                    className="px-2 py-1 text-xs border rounded hover:bg-gray-100">PW</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
