'use client';

import { useEffect, useState, useCallback } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { apiFetch } from '@/lib/api-client';
import { OvertimeRequestResponse } from '@/lib/types';
import Navigation from '@/components/Navigation';
import OvertimeRequestForm from '@/components/overtime/OvertimeRequestForm';
import RequestList from '@/components/overtime/RequestList';

export default function OvertimeRequestsPage() {
  const { user, loading: authLoading, logout } = useAuth();
  const [requests, setRequests] = useState<OvertimeRequestResponse[]>([]);

  const fetchRequests = useCallback(async () => {
    const data = await apiFetch<OvertimeRequestResponse[]>('/api/overtime-requests');
    setRequests(data);
  }, []);

  useEffect(() => {
    if (user) fetchRequests();
  }, [user, fetchRequests]);

  if (authLoading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">残業申請</h1>
        <OvertimeRequestForm onCreated={fetchRequests} />
        <h2 className="text-lg font-semibold mb-3">申請履歴</h2>
        <RequestList requests={requests} onRefresh={fetchRequests} />
      </main>
    </>
  );
}
