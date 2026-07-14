'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { apiFetch, ApiError } from '@/lib/api-client';

const FLOATING_EMOJIS = [
  { emoji: '🌸', top: '5%', left: '8%', delay: '0s', duration: '3s' },
  { emoji: '⭐', top: '15%', left: '85%', delay: '0.5s', duration: '2.5s' },
  { emoji: '🌈', top: '70%', left: '5%', delay: '1s', duration: '4s' },
  { emoji: '💼', top: '80%', left: '88%', delay: '1.5s', duration: '3.5s' },
  { emoji: '⏰', top: '10%', left: '45%', delay: '0.3s', duration: '2.8s' },
  { emoji: '✨', top: '60%', left: '75%', delay: '2s', duration: '2s' },
  { emoji: '🎀', top: '40%', left: '3%', delay: '0.8s', duration: '3.2s' },
  { emoji: '🦋', top: '25%', left: '92%', delay: '1.2s', duration: '4.5s' },
  { emoji: '🍭', top: '85%', left: '40%', delay: '0.7s', duration: '3.8s' },
  { emoji: '💎', top: '50%', left: '95%', delay: '1.8s', duration: '2.2s' },
  { emoji: '🎵', top: '35%', left: '12%', delay: '2.5s', duration: '3s' },
  { emoji: '🌙', top: '90%', left: '70%', delay: '0.2s', duration: '4.2s' },
];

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
      {/* Animated gradient background */}
      <div className="absolute inset-0 bg-gradient-to-br from-pink-200 via-yellow-100 via-cyan-200 to-purple-200 animate-gradient" />

      {/* Glowing orbs */}
      <div className="absolute inset-0">
        <div className="absolute top-10 left-10 w-96 h-96 bg-pink-300/50 rounded-full blur-3xl animate-float" />
        <div className="absolute top-1/3 right-10 w-80 h-80 bg-yellow-200/50 rounded-full blur-3xl animate-float" style={{ animationDelay: '1s' }} />
        <div className="absolute bottom-10 left-1/4 w-72 h-72 bg-cyan-300/50 rounded-full blur-3xl animate-float" style={{ animationDelay: '2s' }} />
        <div className="absolute bottom-1/4 right-1/4 w-64 h-64 bg-purple-300/50 rounded-full blur-3xl animate-float" style={{ animationDelay: '0.5s' }} />
        <div className="absolute top-1/2 left-1/2 w-56 h-56 bg-lime-200/40 rounded-full blur-3xl animate-float" style={{ animationDelay: '1.5s' }} />
      </div>

      {/* Floating emojis */}
      {FLOATING_EMOJIS.map((item, i) => (
        <div
          key={i}
          className="absolute animate-float text-4xl select-none"
          style={{
            top: item.top,
            left: item.left,
            animationDelay: item.delay,
            animationDuration: item.duration,
          }}
        >
          {item.emoji}
        </div>
      ))}

      {/* Sparkle particles */}
      {Array.from({ length: 20 }).map((_, i) => (
        <div
          key={`sparkle-${i}`}
          className="absolute w-2 h-2 bg-white rounded-full animate-sparkle"
          style={{
            top: `${Math.random() * 100}%`,
            left: `${Math.random() * 100}%`,
            animationDelay: `${Math.random() * 3}s`,
            animationDuration: `${1 + Math.random() * 2}s`,
          }}
        />
      ))}

      {/* Login card */}
      <div className="relative bg-white/60 backdrop-blur-lg p-8 rounded-3xl shadow-2xl w-full max-w-sm border-2 border-white/70 z-10 animate-slide-in">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-24 h-24 rounded-full bg-gradient-to-r from-pink-400 via-purple-400 to-cyan-400 mb-4 shadow-xl animate-rainbow">
            <span className="text-5xl animate-wiggle">🕐</span>
          </div>
          <h1 className="text-3xl font-extrabold bg-gradient-to-r from-pink-500 via-purple-500 to-cyan-500 bg-clip-text text-transparent animate-rainbow">
            勤怠管理
          </h1>
          <p className="text-sm text-purple-400 mt-2 font-bold">
            ✨ Welcome back! ログインしてね 🎉
          </p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="animate-slide-in" style={{ animationDelay: '0.1s' }}>
            <label htmlFor="email" className="block text-sm font-bold text-pink-500 mb-1">
              📧 メールアドレス
            </label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              placeholder="example@company.com"
              className="w-full px-4 py-3 border-2 border-pink-200 rounded-2xl focus:outline-none focus:ring-4 focus:ring-pink-200 focus:border-pink-400 bg-pink-50/50 transition-all placeholder:text-pink-300 hover:border-pink-300 hover:shadow-lg hover:shadow-pink-100"
            />
          </div>
          <div className="animate-slide-in" style={{ animationDelay: '0.2s' }}>
            <label htmlFor="password" className="block text-sm font-bold text-cyan-500 mb-1">
              🔑 パスワード
            </label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="••••••••"
              className="w-full px-4 py-3 border-2 border-cyan-200 rounded-2xl focus:outline-none focus:ring-4 focus:ring-cyan-200 focus:border-cyan-400 bg-cyan-50/50 transition-all placeholder:text-cyan-300 hover:border-cyan-300 hover:shadow-lg hover:shadow-cyan-100"
            />
          </div>
          {error && (
            <div className="bg-red-50 border-2 border-red-200 rounded-2xl p-3 animate-shake">
              <p className="text-red-500 text-sm font-medium">⚠️ {error}</p>
            </div>
          )}
          <div className="animate-slide-in" style={{ animationDelay: '0.3s' }}>
            <button
              type="submit"
              disabled={loading}
              className="w-full py-3.5 px-4 bg-gradient-to-r from-pink-400 via-purple-400 to-cyan-400 text-white rounded-2xl hover:from-pink-500 hover:via-purple-500 hover:to-cyan-500 disabled:opacity-50 font-bold text-lg shadow-xl shadow-purple-200 transition-all hover:shadow-2xl hover:shadow-purple-300 hover:scale-110 active:scale-95 animate-gradient"
            >
              {loading ? '✨ ログイン中... ✨' : '🚀 ログイン 🚀'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
