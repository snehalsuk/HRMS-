import { useQuery } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Spinner } from '../../../components/Spinner'
import { leaveApi } from '../api/leaveApi'
import type { LeaveRequest } from '../../../types'

function toIso(date: Date) {
  return date.toISOString().slice(0, 10)
}

export function TeamCalendar() {
  const today = new Date()
  const start = toIso(today)
  const end = toIso(new Date(today.getFullYear(), today.getMonth() + 2, today.getDate()))

  const { data, isLoading } = useQuery({
    queryKey: ['leave', 'team-calendar', start, end],
    queryFn: () => leaveApi.teamCalendar(start, end),
  })

  const columns: Column<LeaveRequest>[] = [
    { header: 'Employee', render: (r) => r.employeeName },
    { header: 'Type', render: (r) => r.leaveTypeName },
    { header: 'Dates', render: (r) => `${new Date(r.startDate).toLocaleDateString()} – ${new Date(r.endDate).toLocaleDateString()}` },
    { header: 'Days', render: (r) => r.totalDays },
  ]

  if (isLoading) return <Spinner />

  return (
    <div className="space-y-2">
      <p className="text-sm text-gray-500 dark:text-gray-400">Approved team leave over the next ~2 months</p>
      <Table columns={columns} data={data ?? []} keyExtractor={(r) => r.id} emptyMessage="No upcoming approved leave for your team" />
    </div>
  )
}
