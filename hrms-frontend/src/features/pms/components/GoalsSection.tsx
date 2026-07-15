import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import { GoalCard } from './GoalCard'
import { AddGoalModal } from './AddGoalModal'

export function GoalsSection() {
  const queryClient = useQueryClient()
  const [open, setOpen] = useState(false)
  const { data: goals, isLoading } = useQuery({ queryKey: ['pms', 'goals', 'me'], queryFn: pmsApi.myGoals })

  if (isLoading) return <Spinner />

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <Button onClick={() => setOpen(true)}>Add Goal</Button>
      </div>
      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        {goals?.map((goal) => (
          <GoalCard key={goal.id} goal={goal} editable />
        ))}
      </div>
      {goals?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No goals yet — add your first one.</p>}

      <AddGoalModal
        open={open}
        onClose={() => setOpen(false)}
        onSuccess={() => {
          setOpen(false)
          queryClient.invalidateQueries({ queryKey: ['pms', 'goals'] })
        }}
      />
    </div>
  )
}
