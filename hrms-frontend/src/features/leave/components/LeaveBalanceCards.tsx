import { useQuery } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Spinner } from '../../../components/Spinner'
import { leaveApi } from '../api/leaveApi'

export function LeaveBalanceCards() {
  const { data: balances, isLoading } = useQuery({ queryKey: ['leave', 'balances'], queryFn: () => leaveApi.myBalances() })

  if (isLoading) return <Spinner />

  return (
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
      {balances?.map((balance) => (
        <Card key={balance.id}>
          <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400">{balance.leaveTypeName}</h3>
          <p className="mt-2 text-2xl font-semibold text-gray-900 dark:text-gray-100">{balance.available} days</p>
          <p className="text-xs text-gray-500 dark:text-gray-400">
            {balance.allocated} allocated · {balance.used} used
            {balance.carriedForward > 0 ? ` · ${balance.carriedForward} carried forward` : ''}
          </p>
        </Card>
      ))}
      {balances?.length === 0 && (
        <p className="text-sm text-gray-500 dark:text-gray-400">No leave balances found for this year.</p>
      )}
    </div>
  )
}
