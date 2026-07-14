'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Role, User } from '@/lib/types';

interface NavigationProps {
  user: User | null;
  onLogout: () => void;
}

const NAV_ITEMS: { href: string; label: string; roles: Role[] }[] = [
  { href: '/', label: '打刻', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/attendances', label: '勤怠一覧', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/overtime-requests', label: '残業申請', roles: ['EMPLOYEE', 'MANAGER', 'ADMIN'] },
  { href: '/overtime-requests/approval', label: '残業承認', roles: ['MANAGER'] },
  { href: '/admin/attendances', label: '勤怠管理', roles: ['ADMIN'] },
  { href: '/employees', label: '社員管理', roles: ['ADMIN'] },
];

export default function Navigation({ user, onLogout }: NavigationProps) {
  const pathname = usePathname();

  if (!user) return null;

  const visibleItems = NAV_ITEMS.filter((item) =>
    item.roles.includes(user.role),
  );

  return (
    <nav className="bg-gradient-to-r from-indigo-600 to-purple-600 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-14">
          <div className="flex items-center gap-6">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center">
                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <span className="font-bold text-lg">勤怠管理</span>
            </div>
            <div className="flex gap-1">
              {visibleItems.map((item) => (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`px-3 py-1.5 rounded-lg text-sm font-medium transition-all ${
                    pathname === item.href
                      ? 'bg-white/25 shadow-inner'
                      : 'hover:bg-white/15'
                  }`}
                >
                  {item.label}
                </Link>
              ))}
            </div>
          </div>
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <div className="w-7 h-7 rounded-full bg-white/20 flex items-center justify-center text-xs font-bold">
                {user.name.charAt(0)}
              </div>
              <span className="text-sm text-white/80">{user.name}</span>
            </div>
            <button
              onClick={onLogout}
              className="text-sm text-white/60 hover:text-white transition px-2 py-1 rounded hover:bg-white/10"
            >
              ログアウト
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
}
