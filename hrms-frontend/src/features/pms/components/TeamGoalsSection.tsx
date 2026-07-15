import { useQuery } from '@tanstack/react-query'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import { GoalCard } from './GoalCard'

export function TeamGoalsSection() {
  const { data: goals, isLoading } = useQuery({ queryKey: ['pms', 'goals', 'team'], queryFn: pmsApi.teamGoals })

  if (isLoading) return <Spinner />

  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
      {goals?.map((goal) => (
        <div key={goal.id}>
          <p className="mb-1 text-xs font-medium text-gray-500 dark:text-gray-400">{goal.employeeName}</p>
          <GoalCard goal={goal} editable={false} />
        </div>
      ))}
      {goals?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No team goals yet.</p>}
    </div>
  )
}
