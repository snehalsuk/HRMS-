import { useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../../../hooks/useAuth'
import { Button } from '../../../components/Button'
import { LeaveBalanceCards } from '../components/LeaveBalanceCards'
import { MyLeaveRequestsTable } from '../components/MyLeaveRequestsTable'
import { LeaveApprovalQueue } from '../components/LeaveApprovalQueue'
import { TeamCalendar } from '../components/TeamCalendar'
import { LeaveApplyModal } from '../components/LeaveApplyModal'

export function LeavePage() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const [applyOpen, setApplyOpen] = useState(false)
  const canApprove = user?.role === 'ADMIN' || user?.role === 'HR' || user?.role === 'MANAGER'

  return (
    <div className="space-y-8">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Leave & Time-Off</h1>
        <Button onClick={() => setApplyOpen(true)}>Apply for Leave</Button>
      </div>

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Your Balances</h2>
        <LeaveBalanceCards />
      </section>

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Your Requests</h2>
        <MyLeaveRequestsTable />
      </section>

      {canApprove && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Team Approvals</h2>
          <LeaveApprovalQueue />
        </section>
      )}

      {canApprove && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Team Calendar</h2>
          <TeamCalendar />
        </section>
      )}

      <LeaveApplyModal
        open={applyOpen}
        onClose={() => setApplyOpen(false)}
        onSuccess={() => {
          setApplyOpen(false)
          queryClient.invalidateQueries({ queryKey: ['leave'] })
        }}
      />
    </div>
  )
}
