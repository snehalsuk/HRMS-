import { Outlet } from 'react-router-dom'

export function AuthLayout() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-gray-50 px-4 dark:bg-gray-950">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-gray-100">HRMS</h1>
          <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">Human Resource Management System</p>
        </div>
        <Outlet />
      </div>
    </div>
  )
}
