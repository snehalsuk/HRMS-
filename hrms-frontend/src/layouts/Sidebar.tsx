import { NavLink } from 'react-router-dom'
import clsx from 'clsx'
import {
  LayoutDashboard,
  Users,
  Network,
  Clock,
  CalendarDays,
  Wallet,
  Target,
  Briefcase,
  ShieldCheck,
  ChevronLeft,
  ChevronRight,
  type LucideIcon,
} from 'lucide-react'
import { useAuth } from '../hooks/useAuth'
import type { Role } from '../types'

interface NavItem {
  to: string
  label: string
  icon: LucideIcon
  roles?: Role[]
}

interface NavSection {
  title: string
  items: NavItem[]
}

const NAV_SECTIONS: NavSection[] = [
  {
    title: 'Overview',
    items: [{ to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard }],
  },
  {
    title: 'People',
    items: [
      { to: '/employees', label: 'Employees', icon: Users },
      { to: '/org-chart', label: 'Org Chart', icon: Network },
      { to: '/attendance', label: 'Attendance', icon: Clock },
      { to: '/leave', label: 'Leave', icon: CalendarDays },
    ],
  },
  {
    title: 'Finance',
    items: [{ to: '/payroll', label: 'Payroll', icon: Wallet }],
  },
  {
    title: 'Growth',
    items: [
      { to: '/performance', label: 'Performance', icon: Target },
      { to: '/recruitment', label: 'Recruitment', icon: Briefcase, roles: ['ADMIN', 'HR', 'MANAGER'] },
    ],
  },
  {
    title: 'Account',
    items: [{ to: '/security', label: 'Security', icon: ShieldCheck }],
  },
]

interface SidebarProps {
  open: boolean
  collapsed: boolean
  onToggleCollapse: () => void
}

export function Sidebar({ open, collapsed, onToggleCollapse }: SidebarProps) {
  const { user } = useAuth()

  return (
    <aside
      className={clsx(
        'fixed inset-y-0 left-0 z-30 flex transform flex-col overflow-y-auto overflow-x-hidden border-r border-gray-200 bg-white transition-all duration-200 dark:border-slate-900/50 dark:bg-[#030712]',
        'lg:translate-x-0',
        open ? 'translate-x-0' : '-translate-x-full',
        collapsed ? 'w-64 lg:w-20' : 'w-64',
      )}
    >
      <div
        className={clsx(
          'flex h-16 items-center gap-2 border-b border-gray-200 px-6 dark:border-slate-900/50',
          collapsed && 'lg:justify-center lg:px-0',
        )}
      >
        <div className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg bg-brand-600 text-sm font-bold text-white">
          H
        </div>
        <span
          className={clsx(
            'text-lg font-bold tracking-tight text-gray-900 dark:text-white',
            collapsed && 'lg:hidden',
          )}
        >
          HRMS
        </span>
      </div>
      <nav className="flex flex-1 flex-col gap-6 p-4">
        {NAV_SECTIONS.map((section) => {
          const items = section.items.filter((item) => !item.roles || (user && item.roles.includes(user.role)))
          if (items.length === 0) return null
          return (
            <div key={section.title} className="space-y-1">
              <p
                className={clsx(
                  'px-3 text-xs font-semibold uppercase tracking-wider text-gray-400 dark:text-slate-500',
                  collapsed && 'lg:hidden',
                )}
              >
                {section.title}
              </p>
              {items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  title={collapsed ? item.label : undefined}
                  className={({ isActive }) =>
                    clsx(
                      'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors',
                      collapsed && 'lg:justify-center',
                      isActive
                        ? 'bg-brand-50 text-brand-700 dark:bg-slate-800/60 dark:text-white'
                        : 'text-gray-700 hover:bg-gray-100 dark:text-slate-400 dark:hover:bg-slate-800/40 dark:hover:text-slate-200',
                    )
                  }
                >
                  <item.icon className="h-4 w-4 flex-shrink-0" />
                  <span className={clsx(collapsed && 'lg:hidden')}>{item.label}</span>
                </NavLink>
              ))}
            </div>
          )
        })}
      </nav>
      <button
        onClick={onToggleCollapse}
        aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
        className={clsx(
          'mx-4 mb-4 mt-auto hidden items-center gap-2 rounded-md border border-gray-200 px-3 py-2 text-sm font-medium text-gray-500 transition-colors hover:bg-gray-100 hover:text-gray-700 dark:border-slate-900/50 dark:text-slate-500 dark:hover:bg-slate-800/40 dark:hover:text-slate-200 lg:flex',
          collapsed && 'justify-center',
        )}
      >
        {collapsed ? <ChevronRight className="h-4 w-4 flex-shrink-0" /> : <ChevronLeft className="h-4 w-4 flex-shrink-0" />}
        {!collapsed && <span>Collapse</span>}
      </button>
    </aside>
  )
}
