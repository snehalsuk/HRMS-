import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { atsApi } from '../api/atsApi'
import { employeeApi } from '../../employees/api/employeeApi'
import type { Candidate } from '../../../types'

interface ScheduleInterviewModalProps {
  open: boolean
  candidate: Candidate | null
  onClose: () => void
  onSuccess: () => void
}

export function ScheduleInterviewModal({ open, candidate, onClose, onSuccess }: ScheduleInterviewModalProps) {
  const [interviewerId, setInterviewerId] = useState('')
  const [scheduledAt, setScheduledAt] = useState('')
  const [mode, setMode] = useState('VIDEO')
  const [notes, setNotes] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const { data: employees } = useQuery({ queryKey: ['employees', 'org-chart'], queryFn: employeeApi.orgChart })

  if (!candidate) return null

  const reset = () => {
    setInterviewerId('')
    setScheduledAt('')
    setMode('VIDEO')
    setNotes('')
    setError(null)
  }

  const handleSubmit = async () => {
    if (!interviewerId || !scheduledAt) {
      setError('Interviewer and time are required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await atsApi.scheduleInterview({
        candidateId: candidate.id,
        interviewerId: Number(interviewerId),
        scheduledAt: new Date(scheduledAt).toISOString(),
        mode,
        notes: notes || undefined,
      })
      reset()
      onSuccess()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not schedule interview.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Modal
      open={open}
      onClose={() => {
        reset()
        onClose()
      }}
      title={`Schedule Interview — ${candidate.fullName}`}
    >
      <div className="space-y-4">
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Interviewer</label>
          <select
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={interviewerId}
            onChange={(e) => setInterviewerId(e.target.value)}
          >
            <option value="">Select an interviewer…</option>
            {employees?.map((e) => (
              <option key={e.id} value={e.id}>
                {e.fullName}
              </option>
            ))}
          </select>
        </div>
        <Input label="Date & time" type="datetime-local" value={scheduledAt} onChange={(e) => setScheduledAt(e.target.value)} />
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Mode</label>
          <select
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={mode}
            onChange={(e) => setMode(e.target.value)}
          >
            <option value="VIDEO">Video</option>
            <option value="ONSITE">Onsite</option>
            <option value="PHONE">Phone</option>
          </select>
        </div>
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Notes</label>
          <textarea
            rows={2}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
          />
        </div>

        {error && <p className="text-sm text-red-600 dark:text-red-400">{error}</p>}

        <div className="flex justify-end gap-2 pt-2">
          <Button variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button isLoading={submitting} onClick={handleSubmit}>
            Schedule
          </Button>
        </div>
      </div>
    </Modal>
  )
}
