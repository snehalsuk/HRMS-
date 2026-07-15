import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import type { Appraisal } from '../../../types'

function ReviewForm({ appraisal }: { appraisal: Appraisal }) {
  const queryClient = useQueryClient()
  const [review, setReview] = useState('')
  const [score, setScore] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async () => {
    setSubmitting(true)
    try {
      await pmsApi.submitManagerReview(appraisal.id, review, Number(score))
      queryClient.invalidateQueries({ queryKey: ['pms', 'appraisals'] })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="mt-3 space-y-2">
      <p className="text-sm text-gray-600 dark:text-gray-400">
        <span className="font-medium">Self-assessment: </span>
        {appraisal.selfAssessment}
      </p>
      <textarea
        rows={3}
        className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
        placeholder="Manager review…"
        value={review}
        onChange={(e) => setReview(e.target.value)}
      />
      <input
        type="number"
        step="0.1"
        min="1"
        max="5"
        placeholder="Score (1-5)"
        className="w-32 rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
        value={score}
        onChange={(e) => setScore(e.target.value)}
      />
      <div>
        <Button isLoading={submitting} disabled={!review.trim() || !score} onClick={handleSubmit}>
          Submit Review
        </Button>
      </div>
    </div>
  )
}

export function TeamAppraisalsSection() {
  const { data: appraisals, isLoading } = useQuery({ queryKey: ['pms', 'appraisals', 'team'], queryFn: pmsApi.teamAppraisals })

  if (isLoading) return <Spinner />

  const actionable = appraisals?.filter((a) => a.status === 'MANAGER_REVIEW') ?? []
  const others = appraisals?.filter((a) => a.status !== 'MANAGER_REVIEW') ?? []

  return (
    <div className="space-y-4">
      {actionable.map((a) => (
        <Card key={a.id}>
          <div className="flex items-center justify-between">
            <h3 className="font-medium text-gray-900 dark:text-gray-100">
              {a.employeeName} — {a.cycleName}
            </h3>
            <Badge tone="blue">Awaiting your review</Badge>
          </div>
          <ReviewForm appraisal={a} />
        </Card>
      ))}

      {others.map((a) => (
        <Card key={a.id}>
          <div className="flex items-center justify-between">
            <h3 className="font-medium text-gray-900 dark:text-gray-100">
              {a.employeeName} — {a.cycleName}
            </h3>
            <Badge tone="gray">{a.status.replace('_', ' ')}</Badge>
          </div>
        </Card>
      ))}

      {appraisals?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No team appraisals yet.</p>}
    </div>
  )
}
