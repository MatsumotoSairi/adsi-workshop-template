'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { User } from '@/lib/types';
import { apiFetch } from '@/lib/api-client';
import Navigation from '@/components/Navigation';

export default function HomePage() {
  const [user, setUser] = useState<User | null>(null);
  const router = useRouter();

  useEffect(() => {
    apiFetch<User>('/api/auth/me')
      .then(setUser)
      .catch(() => router.push('/login'));
  }, [router]);

  const handleLogout = async () => {
    await apiFetch('/api/auth/logout', { method: 'POST' });
    router.push('/login');
  };

  if (!user) return null;

  return (
    <>
      <Navigation user={user} onLogout={handleLogout} />
      <main className="max-w-4xl mx-auto p-6">
        <h1 className="text-2xl font-bold mb-4">打刻</h1>
        <p className="text-gray-500">Unit 2 で実装予定</p>
      </main>
    </>
  );
}
