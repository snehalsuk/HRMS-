import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import type { Appraisal } from '../../../types'

function CalibrationForm({ appraisal }: { appraisal: Appraisal }) {
  const queryClient = useQueryClient()
  const [comments, setComments] = useState('')
  const [score, setScore] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async () => {
    setSubmitting(true)
    try {
      await pmsApi.submitHrCalibration(appraisal.id, comments, Number(score))
      queryClient.invalidateQueries({ queryKey: ['pms', 'appraisals'] })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="mt-3 space-y-2">
      <p className="text-sm text-gray-600 dark:text-gray-400">
        <span className="font-medium">Manager review: </span>
        {appraisal.managerReview} (score: {appraisal.managerScore})
      </p>
      <textarea
        rows={3}
        className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
        placeholder="HR calibration comments…"
        value={comments}
        onChange={(e) => setComments(e.target.value)}
      />
      <input
        type="number"
        step="0.1"
        min="1"
        max="5"
        placeholder="Final score (1-5)"
        className="w-36 rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
        value={score}
        onChange={(e) => setScore(e.target.value)}
      />
      <div>
        <Button isLoading={submitting} disabled={!comments.trim() || !score} onClick={handleSubmit}>
          Submit Calibration
        </Button>
      </div>
    </div>
  )
}

export function HrCalibrationSection() {
  const [cycleId, setCycleId] = useState('')
  const { data: cycles } = useQuery({ queryKey: ['pms', 'cycles'], queryFn: pmsApi.cycles })
  const { data: appraisals, isLoading } = useQuery({
    queryKey: ['pms', 'appraisals', 'cycle', cycleId],
    queryFn: () => pmsApi.cycleAppraisals(Number(cycleId)),
    enabled: !!cycleId,
  })

  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-1 sm:w-64">
        <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Cycle</label>
        <select
          className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
          value={cycleId}
          onChange={(e) => setCycleId(e.target.value)}
        >
          <option value="">Select a cycle…</option>
          {cycles?.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </div>

      {isLoading && <Spinner />}

      {appraisals?.map((a) => (
        <Card key={a.id}>
          <div className="flex items-center justify-between">
            <h3 className="font-medium text-gray-900 dark:text-gray-100">{a.employeeName}</h3>
            <Badge tone={a.status === 'HR_CALIBRATION' ? 'blue' : 'gray'}>{a.status.replace('_', ' ')}</Badge>
          </div>
          {a.status === 'HR_CALIBRATION' && <CalibrationForm appraisal={a} />}
        </Card>
      ))}
    </div>
  )
}
