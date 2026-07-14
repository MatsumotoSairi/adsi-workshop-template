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
    <nav className="bg-gray-800 text-white">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-14">
          <div className="flex items-center gap-6">
            <span className="font-bold text-lg">勤怠管理</span>
            <div className="flex gap-1">
              {visibleItems.map((item) => (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`px-3 py-2 rounded text-sm ${
                    pathname === item.href
                      ? 'bg-gray-900'
                      : 'hover:bg-gray-700'
                  }`}
                >
                  {item.label}
                </Link>
              ))}
            </div>
          </div>
          <div className="flex items-center gap-4">
            <span className="text-sm text-gray-300">{user.name}</span>
            <button
              onClick={onLogout}
              className="text-sm text-gray-400 hover:text-white"
            >
              ログアウト
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
}
