'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch } from '@/lib/api-client';
import { Department, Employee } from '@/lib/types';
import Navigation from '@/components/Navigation';
import EmployeeTable from '@/components/employees/EmployeeTable';
import EmployeeForm from '@/components/employees/EmployeeForm';

export default function EmployeesPage() {
  const { user, loading: authLoading, logout } = useAuth();
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [showForm, setShowForm] = useState(false);
  const [editTarget, setEditTarget] = useState<Employee | null>(null);

  const fetchEmployees = useCallback(async () => {
    const data = await apiFetch<Employee[]>('/api/admin/employees');
    setEmployees(data);
  }, []);

  const fetchDepartments = useCallback(async () => {
    const data = await apiFetch<Department[]>('/api/departments');
    setDepartments(data);
  }, []);

  useEffect(() => {
    if (user) {
      fetchEmployees();
      fetchDepartments();
    }
  }, [user, fetchEmployees, fetchDepartments]);

  const handleEdit = (employee: Employee) => {
    setEditTarget(employee);
    setShowForm(true);
  };

  const handleCreate = () => {
    setEditTarget(null);
    setShowForm(true);
  };

  const handleSaved = () => {
    setShowForm(false);
    setEditTarget(null);
    fetchEmployees();
  };

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-6xl mx-auto p-6">
        <div className="flex justify-between items-center mb-4">
          <h1 className="text-2xl font-bold">社員管理</h1>
          <button onClick={handleCreate}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
            + 新規登録
          </button>
        </div>
        <EmployeeTable employees={employees} onEdit={handleEdit} onRefresh={fetchEmployees} />
        {showForm && (
          <EmployeeForm
            employee={editTarget}
            departments={departments}
            onClose={() => { setShowForm(false); setEditTarget(null); }}
            onSaved={handleSaved}
          />
        )}
      </main>
    </>
  );
}
