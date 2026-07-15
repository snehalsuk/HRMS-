import { useState } from 'react'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { atsApi } from '../api/atsApi'

interface AddCandidateModalProps {
  open: boolean
  jobPostingId: number | null
  onClose: () => void
  onSuccess: () => void
}

export function AddCandidateModal({ open, jobPostingId, onClose, onSuccess }: AddCandidateModalProps) {
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [source, setSource] = useState('')
  const [resume, setResume] = useState<File | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const reset = () => {
    setFullName('')
    setEmail('')
    setPhone('')
    setSource('')
    setResume(null)
    setError(null)
  }

  const handleSubmit = async () => {
    if (!jobPostingId || !fullName.trim() || !email.trim()) {
      setError('Name and email are required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await atsApi.addCandidate(jobPostingId, { fullName, email, phone: phone || undefined, source: source || undefined, resume: resume ?? undefined })
      reset()
      onSuccess()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not add candidate.')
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
      title="Add Candidate"
    >
      <div className="space-y-4">
        <Input label="Full name" value={fullName} onChange={(e) => setFullName(e.target.value)} />
        <Input label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <Input label="Phone" value={phone} onChange={(e) => setPhone(e.target.value)} />
        <Input label="Source (e.g. LinkedIn, Referral)" value={source} onChange={(e) => setSource(e.target.value)} />
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Resume</label>
          <input type="file" onChange={(e) => setResume(e.target.files?.[0] ?? null)} />
        </div>

        {error && <p className="text-sm text-red-600 dark:text-red-400">{error}</p>}

        <div className="flex justify-end gap-2 pt-2">
          <Button variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button isLoading={submitting} onClick={handleSubmit}>
            Add Candidate
          </Button>
        </div>
      </div>
    </Modal>
  )
}
