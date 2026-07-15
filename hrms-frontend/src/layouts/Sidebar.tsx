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

export function Sidebar({ open }: { open: boolean }) {
  const { user } = useAuth()

  return (
    <aside
      className={clsx(
        'fixed inset-y-0 left-0 z-30 w-64 transform overflow-y-auto border-r border-gray-200 bg-white transition-transform dark:border-slate-900/50 dark:bg-[#030712]',
        'lg:translate-x-0',
        open ? 'translate-x-0' : '-translate-x-full',
      )}
    >
      <div className="flex h-16 items-center gap-2 border-b border-gray-200 px-6 dark:border-slate-900/50">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-brand-600 text-sm font-bold text-white">
          H
        </div>
        <span className="text-lg font-bold tracking-tight text-gray-900 dark:text-white">HRMS</span>
      </div>
      <nav className="flex flex-col gap-6 p-4">
        {NAV_SECTIONS.map((section) => {
          const items = section.items.filter((item) => !item.roles || (user && item.roles.includes(user.role)))
          if (items.length === 0) return null
          return (
            <div key={section.title} className="space-y-1">
              <p className="px-3 text-xs font-semibold uppercase tracking-wider text-gray-400 dark:text-slate-500">
                {section.title}
              </p>
              {items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) =>
                    clsx(
                      'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors',
                      isActive
                        ? 'bg-brand-50 text-brand-700 dark:bg-slate-800/60 dark:text-white'
                        : 'text-gray-700 hover:bg-gray-100 dark:text-slate-400 dark:hover:bg-slate-800/40 dark:hover:text-slate-200',
                    )
                  }
                >
                  <item.icon className="h-4 w-4 flex-shrink-0" />
                  {item.label}
                </NavLink>
              ))}
            </div>
          )
        })}
      </nav>
    </aside>
  )
}
