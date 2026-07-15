import { useEffect, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { atsApi } from '../api/atsApi'
import { departmentApi } from '../../employees/api/employeeApi'
import type { JobPosting } from '../../../types'

interface JobPostingModalProps {
  open: boolean
  jobPosting: JobPosting | null
  onClose: () => void
  onSuccess: () => void
}

export function JobPostingModal({ open, jobPosting, onClose, onSuccess }: JobPostingModalProps) {
  const isEdit = !!jobPosting
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [requirements, setRequirements] = useState('')
  const [departmentId, setDepartmentId] = useState('')
  const [screeningQuestions, setScreeningQuestions] = useState('')
  const [status, setStatus] = useState('DRAFT')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const { data: departments } = useQuery({ queryKey: ['departments'], queryFn: departmentApi.findAll })

  useEffect(() => {
    if (!open) return
    setTitle(jobPosting?.title ?? '')
    setDescription(jobPosting?.description ?? '')
    setRequirements(jobPosting?.requirements ?? '')
    setDepartmentId(jobPosting?.departmentId ? String(jobPosting.departmentId) : '')
    setScreeningQuestions(jobPosting?.screeningQuestions ?? '')
    setStatus(jobPosting?.status ?? 'DRAFT')
    setError(null)
  }, [open, jobPosting])

  const handleSubmit = async () => {
    if (!title.trim() || !description.trim()) {
      setError('Title and description are required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      const payload = {
        title,
        description,
        requirements: requirements || undefined,
        departmentId: departmentId ? Number(departmentId) : undefined,
        screeningQuestions: screeningQuestions || undefined,
        status,
      }
      if (isEdit && jobPosting) {
        await atsApi.updateJobPosting(jobPosting.id, payload)
      } else {
        await atsApi.createJobPosting(payload)
      }
      onSuccess()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not save job posting.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Modal open={open} onClose={onClose} title={isEdit ? 'Edit Job Posting' : 'New Job Posting'}>
      <div className="space-y-4">
        <Input label="Title" value={title} onChange={(e) => setTitle(e.target.value)} />
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Description</label>
          <textarea
            rows={3}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
        </div>
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Requirements</label>
          <textarea
            rows={2}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={requirements}
            onChange={(e) => setRequirements(e.target.value)}
          />
        </div>
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Screening Questions</label>
          <textarea
            rows={2}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            placeholder="One per line…"
            value={screeningQuestions}
            onChange={(e) => setScreeningQuestions(e.target.value)}
          />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Department</label>
            <select
              className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
              value={departmentId}
              onChange={(e) => setDepartmentId(e.target.value)}
            >
              <option value="">— None —</option>
              {departments?.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.name}
                </option>
              ))}
            </select>
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Status</label>
            <select
              className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
              value={status}
              onChange={(e) => setStatus(e.target.value)}
            >
              <option value="DRAFT">Draft</option>
              <option value="OPEN">Open</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>
        </div>

        {error && <p className="text-sm text-red-600 dark:text-red-400">{error}</p>}

        <div className="flex justify-end gap-2 pt-2">
          <Button variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button isLoading={submitting} onClick={handleSubmit}>
            {isEdit ? 'Save changes' : 'Create posting'}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
