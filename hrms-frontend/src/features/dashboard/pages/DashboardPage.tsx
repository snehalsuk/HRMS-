import { useQuery } from '@tanstack/react-query'
import { Clock, IdCard, ShieldCheck } from 'lucide-react'
import { useAuth } from '../../../hooks/useAuth'
import { Card } from '../../../components/Card'
import { Badge } from '../../../components/Badge'
import { Spinner } from '../../../components/Spinner'
import { attendanceApi } from '../../attendance/api/attendanceApi'
import { employeeApi } from '../../employees/api/employeeApi'
import { OrgAnalyticsSection } from '../../analytics/components/OrgAnalyticsSection'

function formatTime(value: string | null) {
  if (!value) return '—'
  return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

export function DashboardPage() {
  const { user } = useAuth()
  const canViewOrgAnalytics = user?.role === 'ADMIN' || user?.role === 'HR'

  const { data: today, isLoading: isLoadingToday } = useQuery({
    queryKey: ['attendance', 'today'],
    queryFn: attendanceApi.today,
  })

  const { data: profile, isLoading: isLoadingProfile } = useQuery({
    queryKey: ['employees', 'me'],
    queryFn: employeeApi.getMe,
    enabled: !!user?.employeeId,
  })

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-gray-900 dark:text-gray-100">
          Welcome back, {user?.fullName?.split(' ')[0]}
        </h1>
        <p className="text-sm text-gray-500 dark:text-gray-400">Here's what's happening today.</p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <Card className="flex items-start gap-3">
          <div className="rounded-lg bg-brand-50 p-2 text-brand-600 dark:bg-brand-900/30 dark:text-brand-400">
            <ShieldCheck className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Your role</h2>
            <p className="mt-1 text-lg font-semibold text-gray-900 dark:text-gray-100">{user?.role}</p>
          </div>
        </Card>

        <Card className="flex items-start gap-3">
          <div className="rounded-lg bg-brand-50 p-2 text-brand-600 dark:bg-brand-900/30 dark:text-brand-400">
            <Clock className="h-5 w-5" />
          </div>
          <div className="flex-1">
            <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Today's attendance</h2>
            {isLoadingToday ? (
              <Spinner />
            ) : today ? (
              <div className="mt-1 space-y-1">
                <Badge tone={today.status === 'LATE' ? 'yellow' : today.status === 'HALF_DAY' ? 'red' : 'green'}>
                  {today.status}
                </Badge>
                <p className="text-sm text-gray-600 dark:text-gray-400">
                  In: {formatTime(today.clockIn)} · Out: {formatTime(today.clockOut)}
                </p>
              </div>
            ) : (
              <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">You haven't clocked in yet.</p>
            )}
          </div>
        </Card>

        <Card className="flex items-start gap-3">
          <div className="rounded-lg bg-brand-50 p-2 text-brand-600 dark:bg-brand-900/30 dark:text-brand-400">
            <IdCard className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Your profile</h2>
            {isLoadingProfile ? (
              <Spinner />
            ) : profile ? (
              <div className="mt-1 space-y-0.5 text-sm text-gray-700 dark:text-gray-300">
                <p>{profile.designation ?? 'No designation set'}</p>
                <p className="text-gray-500 dark:text-gray-400">{profile.departmentName ?? 'No department'}</p>
              </div>
            ) : (
              <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">No employee profile linked.</p>
            )}
          </div>
        </Card>
      </div>

      {canViewOrgAnalytics && <OrgAnalyticsSection />}
    </div>
  )
}
