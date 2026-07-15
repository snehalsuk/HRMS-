import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { leaveApi } from '../api/leaveApi'
import type { LeaveRequest } from '../../../types'

const STATUS_TONE: Record<LeaveRequest['status'], 'green' | 'yellow' | 'red' | 'gray'> = {
  APPROVED: 'green',
  PENDING: 'yellow',
  REJECTED: 'red',
  CANCELLED: 'gray',
}

export function MyLeaveRequestsTable() {
  const queryClient = useQueryClient()
  const { data, isLoading } = useQuery({ queryKey: ['leave', 'requests', 'me'], queryFn: () => leaveApi.myRequests() })

  const handleCancel = async (request: LeaveRequest) => {
    if (!window.confirm('Cancel this leave request?')) return
    await leaveApi.cancel(request.id)
    queryClient.invalidateQueries({ queryKey: ['leave'] })
  }

  const columns: Column<LeaveRequest>[] = [
    { header: 'Type', render: (r) => r.leaveTypeName },
    { header: 'Dates', render: (r) => `${new Date(r.startDate).toLocaleDateString()} – ${new Date(r.endDate).toLocaleDateString()}` },
    { header: 'Days', render: (r) => r.totalDays },
    { header: 'Reason', render: (r) => <span className="line-clamp-1 max-w-xs">{r.reason}</span> },
    { header: 'Status', render: (r) => <Badge tone={STATUS_TONE[r.status]}>{r.status}</Badge> },
    {
      header: 'Actions',
      render: (r) =>
        r.status === 'PENDING' ? (
          <Button variant="danger" onClick={() => handleCancel(r)}>
            Cancel
          </Button>
        ) : (
          <span className="text-xs text-gray-400">—</span>
        ),
    },
  ]

  if (isLoading) return <Spinner />

  return <Table columns={columns} data={data?.content ?? []} keyExtractor={(r) => r.id} emptyMessage="No leave requests yet" />
}
