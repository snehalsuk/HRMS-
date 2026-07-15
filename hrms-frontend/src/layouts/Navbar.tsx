import { useNavigate } from 'react-router-dom'
import { Menu, Moon, Sun, LogOut } from 'lucide-react'
import { useAuth } from '../hooks/useAuth'
import { useTheme } from '../hooks/useTheme'
import { NotificationBell } from '../features/notifications/components/NotificationBell'

function initials(name?: string) {
  if (!name) return '?'
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('')
}

export function Navbar({ onMenuClick }: { onMenuClick: () => void }) {
  const { user, logout } = useAuth()
  const { theme, toggleTheme } = useTheme()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-gray-200 bg-white/80 px-4 backdrop-blur-sm dark:border-slate-900/50 dark:bg-[#020617]/80 sm:px-6">
      <button
        onClick={onMenuClick}
        aria-label="Toggle navigation"
        className="rounded-md p-2 text-gray-500 hover:bg-gray-100 dark:text-slate-400 dark:hover:bg-slate-800/40 lg:hidden"
      >
        <Menu className="h-5 w-5" />
      </button>

      <div className="flex flex-1 justify-end items-center gap-2 sm:gap-4">
        <NotificationBell />

        <button
          onClick={toggleTheme}
          aria-label="Toggle dark mode"
          className="rounded-md p-2 text-gray-500 hover:bg-gray-100 dark:text-slate-400 dark:hover:bg-slate-800/40"
        >
          {theme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
        </button>

        <div className="flex items-center gap-3 pl-2 sm:pl-4">
          <div className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-800 text-sm font-bold text-blue-400 border border-slate-700/50">
            {initials(user?.fullName)}
          </div>
          <div className="hidden text-right sm:block">
            <p className="text-sm font-medium leading-none text-gray-900 dark:text-white">
              {user?.fullName?.toLowerCase()}
            </p>
            <p className="mt-0.5 text-[10px] font-semibold leading-none tracking-wider text-gray-500 dark:text-slate-400 uppercase">
              {user?.role}
            </p>
          </div>
        </div>

        <button
          onClick={handleLogout}
          aria-label="Logout"
          className="inline-flex items-center gap-2 rounded-lg border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-900 shadow-sm transition-all hover:bg-gray-50 dark:border-slate-700 dark:bg-transparent dark:text-white dark:hover:bg-slate-800/80"
        >
          <LogOut className="h-4 w-4 text-gray-500 dark:text-slate-400" />
          <span>Logout</span>
        </button>
      </div>
    </header>
  )
}
