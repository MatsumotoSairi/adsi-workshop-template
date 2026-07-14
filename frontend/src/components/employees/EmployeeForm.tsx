'use client';

import { useState, useEffect } from 'react';
import { Department, Employee, Role } from '@/lib/types';
import { apiFetch, ApiError } from '@/lib/api-client';

interface EmployeeFormProps {
  employee: Employee | null;
  departments: Department[];
  onClose: () => void;
  onSaved: () => void;
}

const ROLES: { value: Role; label: string }[] = [
  { value: 'EMPLOYEE', label: '一般社員' },
  { value: 'MANAGER', label: '部門長' },
  { value: 'ADMIN', label: '管理者' },
];

export default function EmployeeForm({ employee, departments, onClose, onSaved }: EmployeeFormProps) {
  const isEdit = employee !== null;
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [departmentId, setDepartmentId] = useState<number>(departments[0]?.id ?? 0);
  const [jobTitle, setJobTitle] = useState('');
  const [role, setRole] = useState<Role>('EMPLOYEE');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (employee) {
      setName(employee.name);
      setEmail(employee.email);
      setDepartmentId(employee.department.id);
      setJobTitle(employee.jobTitle);
      setRole(employee.role);
    }
  }, [employee]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      if (isEdit) {
        await apiFetch(`/api/admin/employees/${employee.id}`, {
          method: 'PUT',
          body: JSON.stringify({ name, email, departmentId, jobTitle, role }),
        });
      } else {
        await apiFetch('/api/admin/employees', {
          method: 'POST',
          body: JSON.stringify({ name, email, departmentId, jobTitle, role, password }),
        });
      }
      onSaved();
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
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md">
        <h2 className="text-xl font-bold mb-4">{isEdit ? '社員編集' : '社員登録'}</h2>
        <form onSubmit={handleSubmit} className="space-y-3">
          <div>
            <label className="block text-sm font-medium text-gray-700">氏名 *</label>
            <input type="text" value={name} onChange={(e) => setName(e.target.value)} required
              className="w-full px-3 py-2 border rounded-md" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">メール *</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required
              className="w-full px-3 py-2 border rounded-md" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">部署 *</label>
            <select value={departmentId} onChange={(e) => setDepartmentId(Number(e.target.value))}
              className="w-full px-3 py-2 border rounded-md">
              {departments.map((d) => (
                <option key={d.id} value={d.id}>{d.name}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">役職</label>
            <input type="text" value={jobTitle} onChange={(e) => setJobTitle(e.target.value)}
              className="w-full px-3 py-2 border rounded-md" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">ロール *</label>
            <select value={role} onChange={(e) => setRole(e.target.value as Role)}
              className="w-full px-3 py-2 border rounded-md">
              {ROLES.map((r) => (
                <option key={r.value} value={r.value}>{r.label}</option>
              ))}
            </select>
          </div>
          {!isEdit && (
            <div>
              <label className="block text-sm font-medium text-gray-700">初期パスワード *</label>
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
                required minLength={8} className="w-full px-3 py-2 border rounded-md" />
            </div>
          )}
          {error && <p className="text-red-600 text-sm">{error}</p>}
          <div className="flex gap-2 justify-end pt-2">
            <button type="button" onClick={onClose}
              className="px-4 py-2 border rounded-md hover:bg-gray-50">キャンセル</button>
            <button type="submit" disabled={loading}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50">
              {loading ? '保存中...' : '保存'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
