'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch } from '@/lib/api-client';
import { OvertimeRequestResponse } from '@/lib/types';
import Navigation from '@/components/Navigation';
import ApprovalList from '@/components/overtime/ApprovalList';

export default function OvertimeApprovalPage() {
  const { user, loading: authLoading, logout } = useAuth();
  const [requests, setRequests] = useState<OvertimeRequestResponse[]>([]);

  const fetchPending = useCallback(async () => {
    const data = await apiFetch<OvertimeRequestResponse[]>('/api/overtime-requests/pending');
    setRequests(data);
  }, []);

  useEffect(() => {
    if (user) fetchPending();
  }, [user, fetchPending]);

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">残業承認</h1>
        <ApprovalList requests={requests} onRefresh={fetchPending} />
      </main>
    </>
  );
}
