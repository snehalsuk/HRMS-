import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import type { Appraisal, AppraisalStatus } from '../../../types'

const STATUS_TONE: Record<AppraisalStatus, 'yellow' | 'blue' | 'gray' | 'green'> = {
  SELF_ASSESSMENT: 'yellow',
  MANAGER_REVIEW: 'blue',
  HR_CALIBRATION: 'gray',
  COMPLETED: 'green',
}

function AppraisalItem({ appraisal }: { appraisal: Appraisal }) {
  const queryClient = useQueryClient()
  const [text, setText] = useState(appraisal.selfAssessment ?? '')
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async () => {
    setSubmitting(true)
    try {
      await pmsApi.submitSelfAssessment(appraisal.id, text)
      queryClient.invalidateQueries({ queryKey: ['pms', 'appraisals'] })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Card>
      <div className="flex items-center justify-between">
        <h3 className="font-medium text-gray-900 dark:text-gray-100">{appraisal.cycleName}</h3>
        <Badge tone={STATUS_TONE[appraisal.status]}>{appraisal.status.replace('_', ' ')}</Badge>
      </div>

      {appraisal.status === 'SELF_ASSESSMENT' ? (
        <div className="mt-3 space-y-2">
          <textarea
            rows={4}
            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            placeholder="Share your self-assessment for this cycle…"
            value={text}
            onChange={(e) => setText(e.target.value)}
          />
          <Button isLoading={submitting} disabled={!text.trim()} onClick={handleSubmit}>
            Submit Self-Assessment
          </Button>
        </div>
      ) : (
        <div className="mt-3 space-y-2 text-sm">
          <p>
            <span className="font-medium text-gray-700 dark:text-gray-300">Self-assessment: </span>
            {appraisal.selfAssessment}
          </p>
          {appraisal.managerReview && (
            <p>
              <span className="font-medium text-gray-700 dark:text-gray-300">Manager review: </span>
              {appraisal.managerReview} {appraisal.managerScore != null && `(score: ${appraisal.managerScore})`}
            </p>
          )}
          {appraisal.hrCalibrationComments && (
            <p>
              <span className="font-medium text-gray-700 dark:text-gray-300">HR calibration: </span>
              {appraisal.hrCalibrationComments} {appraisal.hrScore != null && `(final score: ${appraisal.hrScore})`}
            </p>
          )}
        </div>
      )}
    </Card>
  )
}

export function MyAppraisalsSection() {
  const { data: appraisals, isLoading } = useQuery({ queryKey: ['pms', 'appraisals', 'me'], queryFn: pmsApi.myAppraisals })

  if (isLoading) return <Spinner />

  return (
    <div className="space-y-4">
      {appraisals?.map((a) => (
        <AppraisalItem key={a.id} appraisal={a} />
      ))}
      {appraisals?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No appraisals yet.</p>}
    </div>
  )
}
