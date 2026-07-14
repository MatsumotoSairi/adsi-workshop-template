'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { apiFetch, ApiError } from '@/lib/api-client';

const CHAOS_EMOJIS = [
  '🌸', '⭐', '🌈', '💼', '⏰', '✨', '🎀', '🦋', '🍭', '💎',
  '🎵', '🌙', '🔥', '💥', '🎉', '🎊', '🦄', '🍩', '🎪', '🌺',
  '🐱', '🐶', '🎸', '🏀', '🎯', '🍕', '🚀', '💫', '🌟', '🎆',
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
      {/* DISCO BACKGROUND */}
      <div className="absolute inset-0 animate-disco" />
      <div className="absolute inset-0 bg-gradient-to-br from-red-500/30 via-yellow-500/30 via-green-500/30 via-blue-500/30 to-purple-500/30 animate-gradient" />

      {/* STROBING OVERLAY */}
      <div className="absolute inset-0 bg-white/20 animate-strobe" />

      {/* HUGE SPINNING BACKGROUND EMOJIS */}
      <div className="absolute top-0 left-0 text-[200px] animate-spin-crazy opacity-30">🌈</div>
      <div className="absolute bottom-0 right-0 text-[180px] animate-spin-crazy opacity-30" style={{ animationDelay: '1s' }}>🦄</div>
      <div className="absolute top-1/2 left-0 text-[150px] animate-spin-crazy opacity-20" style={{ animationDelay: '0.5s', animationDirection: 'reverse' }}>🎪</div>

      {/* 30 FLOATING CHAOTIC EMOJIS */}
      {CHAOS_EMOJIS.map((emoji, i) => (
        <div
          key={i}
          className="absolute animate-float select-none"
          style={{
            fontSize: `${30 + (i % 5) * 15}px`,
            top: `${(i * 3.3) % 100}%`,
            left: `${(i * 7.1) % 100}%`,
            animationDelay: `${i * 0.2}s`,
            animationDuration: `${1.5 + (i % 4) * 0.5}s`,
          }}
        >
          {emoji}
        </div>
      ))}

      {/* SPARKLE PARTICLE EXPLOSION */}
      {Array.from({ length: 50 }).map((_, i) => (
        <div
          key={`s-${i}`}
          className="absolute rounded-full animate-sparkle"
          style={{
            width: `${4 + (i % 8)}px`,
            height: `${4 + (i % 8)}px`,
            backgroundColor: ['#ff0000', '#ff7700', '#ffff00', '#00ff00', '#0077ff', '#8b00ff', '#ff00ff'][i % 7],
            top: `${(i * 2) % 100}%`,
            left: `${(i * 3.7) % 100}%`,
            animationDelay: `${i * 0.1}s`,
            animationDuration: `${0.5 + (i % 5) * 0.3}s`,
          }}
        />
      ))}

      {/* MARQUEE */}
      <div className="absolute top-2 left-0 w-full overflow-hidden z-20">
        <div className="animate-marquee whitespace-nowrap text-2xl font-bold text-yellow-300 drop-shadow-lg" style={{ textShadow: '2px 2px 0 #ff0000, -2px -2px 0 #0000ff' }}>
          🎉🎉🎉 勤怠管理システムへようこそ！！！ 今日も元気に出勤しよう！！！ 🎉🎉🎉 WELCOME!!! LET&apos;S GOOOOO!!! 🚀🚀🚀
        </div>
      </div>

      {/* LOGIN CARD */}
      <div className="relative bg-gradient-to-br from-pink-200/80 via-yellow-200/80 to-cyan-200/80 backdrop-blur-sm p-8 rounded-3xl shadow-2xl w-full max-w-sm border-4 border-dashed border-purple-500 z-10 animate-zoom-pulse">
        <div className="text-center mb-6">
          <div className="inline-flex items-center justify-center w-28 h-28 rounded-full bg-gradient-to-r from-red-400 via-yellow-400 via-green-400 to-blue-400 mb-4 shadow-xl animate-spin" style={{ animationDuration: '3s' }}>
            <span className="text-6xl animate-wiggle">🕐</span>
          </div>
          <h1 className="text-4xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-red-500 via-yellow-500 via-green-500 to-blue-500 animate-rainbow animate-neon">
            勤怠管理
          </h1>
          <p className="text-lg text-purple-600 mt-2 font-black animate-zoom-pulse">
            ✨🎊 ログインしてね 🎊✨
          </p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="email" className="block text-sm font-black text-red-500 mb-1 animate-wiggle">
              📧💌 メールアドレス 💌📧
            </label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              placeholder="example@company.com"
              className="w-full px-4 py-3 border-4 border-pink-400 rounded-2xl focus:outline-none focus:ring-4 focus:ring-yellow-400 focus:border-red-500 bg-white/70 transition-all placeholder:text-pink-300 font-bold text-purple-700 hover:scale-105 hover:rotate-1"
            />
          </div>
          <div>
            <label htmlFor="password" className="block text-sm font-black text-blue-500 mb-1 animate-wiggle" style={{ animationDelay: '0.1s' }}>
              🔑🗝️ パスワード 🗝️🔑
            </label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="••••••••"
              className="w-full px-4 py-3 border-4 border-cyan-400 rounded-2xl focus:outline-none focus:ring-4 focus:ring-green-400 focus:border-blue-500 bg-white/70 transition-all placeholder:text-cyan-300 font-bold text-purple-700 hover:scale-105 hover:-rotate-1"
            />
          </div>
          {error && (
            <div className="bg-red-300 border-4 border-red-600 rounded-2xl p-3 animate-shake">
              <p className="text-red-900 text-sm font-black">🚨🚨🚨 {error} 🚨🚨🚨</p>
            </div>
          )}
          <button
            type="submit"
            disabled={loading}
            className="w-full py-4 px-4 bg-gradient-to-r from-red-500 via-yellow-500 via-green-500 to-blue-500 text-white rounded-2xl disabled:opacity-50 font-black text-xl shadow-2xl transition-all hover:scale-125 active:scale-75 animate-gradient border-4 border-white"
            style={{ textShadow: '2px 2px 0 #000' }}
          >
            {loading ? '💫💫💫 ログイン中... 💫💫💫' : '🚀🔥 ログイン 🔥🚀'}
          </button>
        </form>
      </div>

      {/* BOTTOM MARQUEE */}
      <div className="absolute bottom-2 left-0 w-full overflow-hidden z-20">
        <div className="animate-marquee whitespace-nowrap text-xl font-bold text-lime-300" style={{ animationDirection: 'reverse', textShadow: '2px 2px 0 #ff00ff' }}>
          💼💼💼 残業は申請してから！ 部門長の承認が必要です！ 💼💼💼 OVERTIME REQUEST REQUIRED!!! 📝📝📝
        </div>
      </div>
    </div>
  );
}
