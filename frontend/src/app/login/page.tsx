'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { apiFetch, ApiError } from '@/lib/api-client';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const router = useRouter();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await apiFetch('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      });
      router.push('/');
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
    <div className="min-h-screen flex items-center justify-center relative overflow-hidden">
      {/* Animated pastel background */}
      <div className="absolute inset-0 bg-gradient-to-br from-pink-200 via-yellow-100 to-cyan-200 animate-pulse" />
      <div className="absolute inset-0">
        <div className="absolute top-10 left-10 w-72 h-72 bg-pink-300/60 rounded-full blur-3xl animate-bounce" style={{ animationDuration: '3s' }} />
        <div className="absolute top-40 right-20 w-60 h-60 bg-yellow-200/60 rounded-full blur-3xl animate-bounce" style={{ animationDuration: '4s', animationDelay: '1s' }} />
        <div className="absolute bottom-20 left-1/3 w-80 h-80 bg-cyan-200/60 rounded-full blur-3xl animate-bounce" style={{ animationDuration: '5s', animationDelay: '0.5s' }} />
        <div className="absolute bottom-10 right-10 w-52 h-52 bg-purple-200/60 rounded-full blur-3xl animate-bounce" style={{ animationDuration: '3.5s', animationDelay: '2s' }} />
        <div className="absolute top-1/2 left-10 w-40 h-40 bg-lime-200/50 rounded-full blur-2xl animate-bounce" style={{ animationDuration: '4.5s', animationDelay: '1.5s' }} />
      </div>

      {/* Decorative images */}
      <div className="absolute top-8 right-12 text-6xl animate-spin" style={{ animationDuration: '8s' }}>🌸</div>
      <div className="absolute bottom-12 left-12 text-5xl animate-spin" style={{ animationDuration: '10s' }}>🌈</div>
      <div className="absolute top-1/4 left-8 text-4xl animate-bounce" style={{ animationDuration: '2s' }}>⭐</div>
      <div className="absolute bottom-1/4 right-8 text-4xl animate-bounce" style={{ animationDuration: '2.5s' }}>💼</div>
      <div className="absolute top-12 left-1/3 text-3xl animate-bounce" style={{ animationDuration: '3s' }}>⏰</div>
      <div className="absolute bottom-8 right-1/3 text-3xl animate-bounce" style={{ animationDuration: '2s', animationDelay: '1s' }}>✨</div>

      {/* Login card */}
      <div className="relative bg-white/70 backdrop-blur-md p-8 rounded-3xl shadow-2xl w-full max-w-sm border-2 border-pink-200/50 z-10">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-gradient-to-r from-pink-400 via-purple-400 to-cyan-400 mb-4 shadow-lg animate-pulse" style={{ animationDuration: '2s' }}>
            <span className="text-3xl">🕐</span>
          </div>
          <h1 className="text-3xl font-extrabold bg-gradient-to-r from-pink-500 via-purple-500 to-cyan-500 bg-clip-text text-transparent">
            勤怠管理
          </h1>
          <p className="text-sm text-purple-400 mt-2 font-medium">Welcome back! ログインしてね 🎉</p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="email" className="block text-sm font-bold text-purple-500 mb-1">
              📧 メールアドレス
            </label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              placeholder="example@company.com"
              className="w-full px-4 py-3 border-2 border-pink-200 rounded-2xl focus:outline-none focus:ring-4 focus:ring-pink-200 focus:border-pink-400 bg-pink-50/50 transition-all placeholder:text-pink-300"
            />
          </div>
          <div>
            <label htmlFor="password" className="block text-sm font-bold text-purple-500 mb-1">
              🔑 パスワード
            </label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="••••••••"
              className="w-full px-4 py-3 border-2 border-cyan-200 rounded-2xl focus:outline-none focus:ring-4 focus:ring-cyan-200 focus:border-cyan-400 bg-cyan-50/50 transition-all placeholder:text-cyan-300"
            />
          </div>
          {error && (
            <div className="bg-red-50 border-2 border-red-200 rounded-2xl p-3 animate-shake">
              <p className="text-red-500 text-sm font-medium">⚠️ {error}</p>
            </div>
          )}
          <button
            type="submit"
            disabled={loading}
            className="w-full py-3 px-4 bg-gradient-to-r from-pink-400 via-purple-400 to-cyan-400 text-white rounded-2xl hover:from-pink-500 hover:via-purple-500 hover:to-cyan-500 disabled:opacity-50 font-bold text-lg shadow-xl shadow-purple-200 transition-all hover:shadow-2xl hover:shadow-purple-300 hover:scale-105 active:scale-95"
          >
            {loading ? '✨ ログイン中...' : '🚀 ログイン'}
          </button>
        </form>
      </div>
    </div>
  );
}
