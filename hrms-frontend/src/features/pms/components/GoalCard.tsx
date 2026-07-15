import { useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Badge } from '../../../components/Badge'
import { pmsApi } from '../api/pmsApi'
import type { Goal, GoalStatus } from '../../../types'

const STATUS_TONE: Record<GoalStatus, 'gray' | 'blue' | 'green' | 'red'> = {
  NOT_STARTED: 'gray',
  IN_PROGRESS: 'blue',
  COMPLETED: 'green',
  AT_RISK: 'red',
}

export function GoalCard({ goal, editable }: { goal: Goal; editable: boolean }) {
  const queryClient = useQueryClient()
  const [savingKeyResult, setSavingKeyResult] = useState<number | null>(null)

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['pms', 'goals'] })

  const handleStatusChange = async (status: GoalStatus) => {
    await pmsApi.updateGoalStatus(goal.id, status)
    invalidate()
  }

  const handleKeyResultChange = async (keyResultId: number, value: number) => {
    setSavingKeyResult(keyResultId)
    try {
      await pmsApi.updateKeyResultProgress(goal.id, keyResultId, value)
      invalidate()
    } finally {
      setSavingKeyResult(null)
    }
  }

  return (
    <Card>
      <div className="flex items-start justify-between">
        <div>
          <h3 className="font-medium text-gray-900 dark:text-gray-100">{goal.title}</h3>
          {goal.description && <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">{goal.description}</p>}
          <p className="mt-1 text-xs text-gray-400">
            {goal.weightage}% weight{goal.targetDate ? ` · Due ${new Date(goal.targetDate).toLocaleDateString()}` : ''}
          </p>
        </div>
        {editable ? (
          <select
            className="rounded-md border border-gray-300 px-2 py-1 text-xs dark:border-gray-700 dark:bg-gray-900"
            value={goal.status}
            onChange={(e) => handleStatusChange(e.target.value as GoalStatus)}
          >
            <option value="NOT_STARTED">Not Started</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="COMPLETED">Completed</option>
            <option value="AT_RISK">At Risk</option>
          </select>
        ) : (
          <Badge tone={STATUS_TONE[goal.status]}>{goal.status.replace('_', ' ')}</Badge>
        )}
      </div>

      {goal.keyResults.length > 0 && (
        <div className="mt-4 space-y-2 border-t border-gray-100 pt-3 dark:border-gray-800">
          {goal.keyResults.map((kr) => {
            const progress = kr.targetValue !== 0 ? Math.min(100, (kr.currentValue / kr.targetValue) * 100) : 0
            return (
              <div key={kr.id} className="text-sm">
                <div className="flex items-center justify-between">
                  <span className="text-gray-700 dark:text-gray-300">{kr.description}</span>
                  <span className="text-xs text-gray-400">
                    {kr.currentValue} / {kr.targetValue} {kr.metric ?? ''}
                  </span>
                </div>
                <div className="mt-1 h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
                  <div className="h-2 rounded-full bg-brand-500" style={{ width: `${progress}%` }} />
                </div>
                {editable && (
                  <input
                    type="number"
                    className="mt-1 w-24 rounded-md border border-gray-300 px-2 py-0.5 text-xs dark:border-gray-700 dark:bg-gray-900"
                    defaultValue={kr.currentValue}
                    disabled={savingKeyResult === kr.id}
                    onBlur={(e) => {
                      const value = Number(e.target.value)
                      if (value !== kr.currentValue) handleKeyResultChange(kr.id, value)
                    }}
                  />
                )}
              </div>
            )
          })}
        </div>
      )}
    </Card>
  )
}
