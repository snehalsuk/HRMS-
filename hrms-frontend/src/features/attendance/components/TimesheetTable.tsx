import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { attendanceApi } from '../api/attendanceApi'
import type { Attendance } from '../../../types'

const STATUS_TONE: Record<Attendance['status'], 'green' | 'yellow' | 'red' | 'gray'> = {
  PRESENT: 'green',
  LATE: 'yellow',
  HALF_DAY: 'red',
  ABSENT: 'gray',
}

function formatTime(value: string | null) {
  if (!value) return '—'
  return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

function formatMinutes(minutes: number | null) {
  if (minutes == null) return '—'
  const hours = Math.floor(minutes / 60)
  const remaining = minutes % 60
  return `${hours}h ${remaining}m`
}

export function TimesheetTable() {
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['attendance', 'history', page],
    queryFn: () => attendanceApi.history(page, 15),
  })

  const columns: Column<Attendance>[] = [
    { header: 'Date', render: (a) => new Date(a.workDate).toLocaleDateString() },
    { header: 'Clock In', render: (a) => formatTime(a.clockIn) },
    { header: 'Clock Out', render: (a) => formatTime(a.clockOut) },
    { header: 'Net Hours', render: (a) => formatMinutes(a.netMinutes) },
    { header: 'Overtime', render: (a) => formatMinutes(a.overtimeMinutes) },
    { header: 'Status', render: (a) => <Badge tone={STATUS_TONE[a.status]}>{a.status}</Badge> },
  ]

  if (isLoading) return <Spinner />

  return (
    <div className="space-y-4">
      <Table columns={columns} data={data?.content ?? []} keyExtractor={(a) => a.id} emptyMessage="No attendance records yet" />

      <div className="flex items-center justify-between">
        <p className="text-sm text-gray-500 dark:text-gray-400">
          Page {(data?.page ?? 0) + 1} of {Math.max(data?.totalPages ?? 1, 1)}
        </p>
        <div className="flex gap-2">
          <Button variant="secondary" disabled={page === 0} onClick={() => setPage((p) => Math.max(0, p - 1))}>
            Previous
          </Button>
          <Button variant="secondary" disabled={data?.last ?? true} onClick={() => setPage((p) => p + 1)}>
            Next
          </Button>
        </div>
      </div>
    </div>
  )
}
