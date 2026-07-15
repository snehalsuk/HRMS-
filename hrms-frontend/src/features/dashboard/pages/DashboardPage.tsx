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
        <h1 className="text-2xl font-bold tracking-tight text-white">
          Welcome back, {user?.fullName?.split(' ')[0]?.toLowerCase()}
        </h1>
        <p className="mt-1 text-sm text-slate-400">Here's what's happening today.</p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <Card className="flex items-center gap-4">
          <div className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-full bg-blue-950/40 text-blue-400 border border-blue-900/30">
            <ShieldCheck className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-sm font-medium text-slate-400">Your role</h2>
            <p className="mt-1 text-lg font-bold text-white tracking-wide">{user?.role}</p>
          </div>
        </Card>

        <Card className="flex items-center gap-4">
          <div className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-full bg-blue-950/40 text-blue-400 border border-blue-900/30">
            <Clock className="h-5 w-5" />
          </div>
          <div className="flex-1">
            <h2 className="text-sm font-medium text-slate-400">Today's attendance</h2>
            {isLoadingToday ? (
              <Spinner />
            ) : today ? (
              <div className="mt-1 space-y-1">
                <Badge tone={today.status === 'LATE' ? 'yellow' : today.status === 'HALF_DAY' ? 'red' : 'green'}>
                  {today.status}
                </Badge>
                <p className="text-sm text-slate-300">
                  In: {formatTime(today.clockIn)} · Out: {formatTime(today.clockOut)}
                </p>
              </div>
            ) : (
              <p className="mt-1 text-sm text-slate-400">You haven't clocked in yet.</p>
            )}
          </div>
        </Card>

        <Card className="flex items-center gap-4">
          <div className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-full bg-blue-950/40 text-blue-400 border border-blue-900/30">
            <IdCard className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-sm font-medium text-slate-400">Your profile</h2>
            {isLoadingProfile ? (
              <Spinner />
            ) : profile ? (
              <div className="mt-1 space-y-0.5 text-sm text-slate-300">
                <p>{profile.designation?.toLowerCase() ?? 'No designation set'}</p>
                <p className="text-xs text-slate-400">{profile.departmentName ?? 'No department'}</p>
              </div>
            ) : (
              <p className="mt-1 text-sm text-slate-400">No employee profile linked.</p>
            )}
          </div>
        </Card>
      </div>

      {canViewOrgAnalytics && <OrgAnalyticsSection />}
    </div>
  )
}
