'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Role, User } from '@/lib/types';

interface NavigationProps {
  user: User | null;
  onLogout: () => void;
}

const NAV_ITEMS: { href: string; label: string; emoji: string; roles: Role[] }[] = [
  { href: '/', label: '打刻', emoji: '⏰', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/attendances', label: '勤怠一覧', emoji: '📋', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/overtime-requests', label: '残業申請', emoji: '📝', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/overtime-requests/approval', label: '残業承認', emoji: '✅', roles: ['MANAGER'] },
  { href: '/admin/attendances', label: '勤怠管理', emoji: '🔧', roles: ['ADMIN'] },
  { href: '/employees', label: '社員管理', emoji: '👥', roles: ['ADMIN'] },
];

export default function Navigation({ user, onLogout }: NavigationProps) {
  const pathname = usePathname();

  if (!user) return null;

  const visibleItems = NAV_ITEMS.filter((item) =>
    item.roles.includes(user.role),
  );

  return (
    <nav className="bg-gradient-to-r from-pink-300 via-purple-300 to-cyan-300 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <div className="flex items-center gap-6">
            <div className="flex items-center gap-2">
              <span className="text-2xl">🌟</span>
              <span className="font-extrabold text-lg text-white drop-shadow">勤怠管理</span>
            </div>
            <div className="flex gap-1">
              {visibleItems.map((item) => (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`px-3 py-1.5 rounded-xl text-sm font-bold transition-all ${
                    pathname === item.href
                      ? 'bg-white/40 shadow-inner scale-105'
                      : 'hover:bg-white/25 hover:scale-105'
                  }`}
                >
                  {item.emoji} {item.label}
                </Link>
              ))}
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className="flex items-center gap-2 bg-white/20 rounded-full px-3 py-1">
              <span className="text-lg">😊</span>
              <span className="text-sm font-bold">{user.name}</span>
            </div>
            <button
              onClick={onLogout}
              className="text-sm font-medium text-white/80 hover:text-white transition px-3 py-1 rounded-xl hover:bg-white/20"
            >
              👋 ログアウト
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
}
