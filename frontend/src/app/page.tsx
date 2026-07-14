'use client';

import { useAuth } from '@/hooks/useAuth';
import Navigation from '@/components/Navigation';

export default function HomePage() {
  const { user, loading, logout } = useAuth();

  if (loading || !user) return null;

  return (
    <>
      <Navigation user={user} onLogout={logout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">打刻</h1>
        <p className="text-gray-500">Unit 2 で実装予定</p>
      </main>
    </>
  );
}
