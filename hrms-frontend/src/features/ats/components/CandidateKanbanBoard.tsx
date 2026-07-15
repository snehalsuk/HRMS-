import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Card } from '../../../components/Card'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { atsApi } from '../api/atsApi'
import { AddCandidateModal } from './AddCandidateModal'
import { ScheduleInterviewModal } from './ScheduleInterviewModal'
import type { Candidate, CandidateStage } from '../../../types'

const STAGES: { key: CandidateStage; label: string }[] = [
  { key: 'APPLIED', label: 'Applied' },
  { key: 'PHONE_SCREEN', label: 'Phone Screen' },
  { key: 'TECHNICAL_INTERVIEW', label: 'Technical Interview' },
  { key: 'MANAGER_FIT', label: 'Manager Fit' },
  { key: 'OFFER', label: 'Offer' },
  { key: 'HIRED', label: 'Hired' },
  { key: 'REJECTED', label: 'Rejected' },
]

function CandidateCard({ candidate, onSchedule }: { candidate: Candidate; onSchedule: (c: Candidate) => void }) {
  const queryClient = useQueryClient()

  const moveTo = async (stage: CandidateStage) => {
    await atsApi.updateCandidateStage(candidate.id, stage)
    queryClient.invalidateQueries({ queryKey: ['ats', 'candidates'] })
  }

  const currentIndex = STAGES.findIndex((s) => s.key === candidate.stage)

  return (
    <Card className="space-y-2 p-3">
      <p className="text-sm font-medium text-gray-900 dark:text-gray-100">{candidate.fullName}</p>
      <p className="text-xs text-gray-500 dark:text-gray-400">{candidate.email}</p>
      {candidate.source && <p className="text-xs text-gray-400">via {candidate.source}</p>}

      <div className="flex flex-wrap gap-1 pt-1">
        {candidate.resumePath && (
          <Button variant="secondary" onClick={() => atsApi.downloadResume(candidate.id, `${candidate.fullName}_resume.pdf`)}>
            Resume
          </Button>
        )}
        <Button variant="secondary" onClick={() => onSchedule(candidate)}>
          Interview
        </Button>
      </div>

      <div className="flex flex-wrap gap-1 pt-1">
        {currentIndex > 0 && candidate.stage !== 'REJECTED' && (
          <Button variant="secondary" onClick={() => moveTo(STAGES[currentIndex - 1].key)}>
            ← Back
          </Button>
        )}
        {currentIndex < STAGES.length - 2 && candidate.stage !== 'REJECTED' && (
          <Button onClick={() => moveTo(STAGES[currentIndex + 1].key)}>Advance →</Button>
        )}
        {candidate.stage !== 'REJECTED' && candidate.stage !== 'HIRED' && (
          <Button variant="danger" onClick={() => moveTo('REJECTED')}>
            Reject
          </Button>
        )}
      </div>
    </Card>
  )
}

export function CandidateKanbanBoard({ jobPostingId }: { jobPostingId: number }) {
  const [addOpen, setAddOpen] = useState(false)
  const [scheduling, setScheduling] = useState<Candidate | null>(null)
  const queryClient = useQueryClient()

  const { data: candidates, isLoading } = useQuery({
    queryKey: ['ats', 'candidates', jobPostingId],
    queryFn: () => atsApi.candidates(jobPostingId),
  })

  if (isLoading) return <Spinner />

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <Button onClick={() => setAddOpen(true)}>Add Candidate</Button>
      </div>

      <div className="flex gap-4 overflow-x-auto pb-2">
        {STAGES.map((stage) => (
          <div key={stage.key} className="w-64 flex-shrink-0 space-y-2">
            <h3 className="text-sm font-semibold text-gray-700 dark:text-gray-300">
              {stage.label} ({candidates?.filter((c) => c.stage === stage.key).length ?? 0})
            </h3>
            <div className="space-y-2">
              {candidates
                ?.filter((c) => c.stage === stage.key)
                .map((c) => (
                  <CandidateCard key={c.id} candidate={c} onSchedule={setScheduling} />
                ))}
            </div>
          </div>
        ))}
      </div>

      <AddCandidateModal
        open={addOpen}
        jobPostingId={jobPostingId}
        onClose={() => setAddOpen(false)}
        onSuccess={() => {
          setAddOpen(false)
          queryClient.invalidateQueries({ queryKey: ['ats', 'candidates'] })
        }}
      />

      <ScheduleInterviewModal
        open={!!scheduling}
        candidate={scheduling}
        onClose={() => setScheduling(null)}
        onSuccess={() => setScheduling(null)}
      />
    </div>
  )
}
