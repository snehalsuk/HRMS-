import { Navigate, Route, Routes } from 'react-router-dom'
import { AuthLayout } from '../layouts/AuthLayout'
import { SidebarLayout } from '../layouts/SidebarLayout'
import { LoginPage } from '../features/auth/pages/LoginPage'
import { DashboardPage } from '../features/dashboard/pages/DashboardPage'
import { EmployeeListPage } from '../features/employees/pages/EmployeeListPage'
import { OrgChartPage } from '../features/orgchart/pages/OrgChartPage'
import { AttendancePage } from '../features/attendance/pages/AttendancePage'
import { LeavePage } from '../features/leave/pages/LeavePage'
import { PayrollPage } from '../features/payroll/pages/PayrollPage'
import { PmsPage } from '../features/pms/pages/PmsPage'
import { AtsPage } from '../features/ats/pages/AtsPage'
import { SecuritySettingsPage } from '../features/auth/pages/SecuritySettingsPage'
import { ProtectedRoute } from './ProtectedRoute'

export function AppRoutes() {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
      </Route>

      <Route element={<ProtectedRoute />}>
        <Route element={<SidebarLayout />}>
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/employees" element={<EmployeeListPage />} />
          <Route path="/org-chart" element={<OrgChartPage />} />
          <Route path="/attendance" element={<AttendancePage />} />
          <Route path="/leave" element={<LeavePage />} />
          <Route path="/payroll" element={<PayrollPage />} />
          <Route path="/performance" element={<PmsPage />} />
          <Route path="/recruitment" element={<AtsPage />} />
          <Route path="/security" element={<SecuritySettingsPage />} />
        </Route>
      </Route>

      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
