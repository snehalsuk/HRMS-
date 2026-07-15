import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import clsx from 'clsx'
import { Sidebar } from './Sidebar'
import { Navbar } from './Navbar'

const COLLAPSE_STORAGE_KEY = 'hrms-sidebar-collapsed'

function getInitialCollapsed() {
  if (typeof window === 'undefined') return false
  return window.localStorage.getItem(COLLAPSE_STORAGE_KEY) === 'true'
}

export function SidebarLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [collapsed, setCollapsed] = useState(getInitialCollapsed)

  const toggleCollapsed = () => {
    setCollapsed((prev) => {
      const next = !prev
      window.localStorage.setItem(COLLAPSE_STORAGE_KEY, String(next))
      return next
    })
  }

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-[#020617]">
      <Sidebar open={sidebarOpen} collapsed={collapsed} onToggleCollapse={toggleCollapsed} />

      {sidebarOpen && (
        <div
          className="fixed inset-0 z-20 bg-black/30 lg:hidden"
          onClick={() => setSidebarOpen(false)}
          aria-hidden="true"
        />
      )}

      <div className={clsx('transition-all duration-200', collapsed ? 'lg:pl-20' : 'lg:pl-64')}>
        <Navbar onMenuClick={() => setSidebarOpen((prev) => !prev)} />
        <main className="mx-auto max-w-7xl p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
