import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../../../hooks/useAuth'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Spinner } from '../../../components/Spinner'
import { atsApi } from '../api/atsApi'
import { JobPostingModal } from '../components/JobPostingModal'
import { CandidateKanbanBoard } from '../components/CandidateKanbanBoard'
import type { JobPosting, JobPostingStatus } from '../../../types'

const STATUS_TONE: Record<JobPostingStatus, 'gray' | 'green' | 'blue'> = {
  DRAFT: 'gray',
  OPEN: 'green',
  CLOSED: 'blue',
}

export function AtsPage() {
  const { user } = useAuth()
  const canManage = user?.role === 'ADMIN' || user?.role === 'HR'
  const queryClient = useQueryClient()

  const [selected, setSelected] = useState<JobPosting | null>(null)
  const [modalState, setModalState] = useState<{ open: boolean; jobPosting: JobPosting | null }>({
    open: false,
    jobPosting: null,
  })

  const { data: jobPostings, isLoading } = useQuery({ queryKey: ['ats', 'job-postings'], queryFn: atsApi.jobPostings })

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Recruitment</h1>
        {canManage && <Button onClick={() => setModalState({ open: true, jobPosting: null })}>New Job Posting</Button>}
      </div>

      {isLoading ? (
        <Spinner />
      ) : (
        <div className="flex flex-wrap gap-3">
          {jobPostings?.map((jp) => (
            <button
              key={jp.id}
              onClick={() => setSelected(jp)}
              className={`rounded-lg border px-4 py-3 text-left transition-colors ${
                selected?.id === jp.id
                  ? 'border-brand-500 bg-brand-50 dark:bg-brand-900/20'
                  : 'border-gray-200 bg-white hover:bg-gray-50 dark:border-gray-800 dark:bg-gray-900 dark:hover:bg-gray-800'
              }`}
            >
              <div className="flex items-center gap-2">
                <span className="text-sm font-medium text-gray-900 dark:text-gray-100">{jp.title}</span>
                <Badge tone={STATUS_TONE[jp.status]}>{jp.status}</Badge>
              </div>
              <p className="text-xs text-gray-500 dark:text-gray-400">{jp.departmentName ?? 'No department'}</p>
              {canManage && (
                <button
                  className="mt-1 text-xs text-brand-600 hover:underline"
                  onClick={(e) => {
                    e.stopPropagation()
                    setModalState({ open: true, jobPosting: jp })
                  }}
                >
                  Edit
                </button>
              )}
            </button>
          ))}
          {jobPostings?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No job postings yet.</p>}
        </div>
      )}

      {selected && (
        <div className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">{selected.title} — Pipeline</h2>
          <CandidateKanbanBoard jobPostingId={selected.id} />
        </div>
      )}

      <JobPostingModal
        open={modalState.open}
        jobPosting={modalState.jobPosting}
        onClose={() => setModalState({ open: false, jobPosting: null })}
        onSuccess={() => {
          setModalState({ open: false, jobPosting: null })
          queryClient.invalidateQueries({ queryKey: ['ats', 'job-postings'] })
        }}
      />
    </div>
  )
}
