import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { leaveApi } from '../api/leaveApi'
import type { LeaveRequest } from '../../../types'

export function LeaveApprovalQueue() {
  const queryClient = useQueryClient()
  const { data, isLoading } = useQuery({ queryKey: ['leave', 'requests', 'pending-team'], queryFn: leaveApi.pendingForTeam })

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['leave'] })

  const handleApprove = async (request: LeaveRequest) => {
    await leaveApi.approve(request.id)
    invalidate()
  }

  const handleReject = async (request: LeaveRequest) => {
    const comments = window.prompt('Reason for rejecting (optional):') ?? undefined
    await leaveApi.reject(request.id, comments)
    invalidate()
  }

  const columns: Column<LeaveRequest>[] = [
    { header: 'Employee', render: (r) => r.employeeName },
    { header: 'Type', render: (r) => r.leaveTypeName },
    { header: 'Dates', render: (r) => `${new Date(r.startDate).toLocaleDateString()} – ${new Date(r.endDate).toLocaleDateString()}` },
    { header: 'Days', render: (r) => r.totalDays },
    { header: 'Reason', render: (r) => <span className="line-clamp-1 max-w-xs">{r.reason}</span> },
    {
      header: 'Actions',
      render: (r) => (
        <div className="flex gap-2">
          <Button onClick={() => handleApprove(r)}>Approve</Button>
          <Button variant="danger" onClick={() => handleReject(r)}>
            Reject
          </Button>
        </div>
      ),
    },
  ]

  if (isLoading) return <Spinner />

  return <Table columns={columns} data={data ?? []} keyExtractor={(r) => r.id} emptyMessage="No pending requests from your team" />
}
