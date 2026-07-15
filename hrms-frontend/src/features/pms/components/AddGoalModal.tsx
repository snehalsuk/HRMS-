import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { pmsApi, type KeyResultPayload } from '../api/pmsApi'

interface AddGoalModalProps {
  open: boolean
  onClose: () => void
  onSuccess: () => void
}

export function AddGoalModal({ open, onClose, onSuccess }: AddGoalModalProps) {
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [weightage, setWeightage] = useState('')
  const [targetDate, setTargetDate] = useState('')
  const [cycleId, setCycleId] = useState('')
  const [keyResults, setKeyResults] = useState<KeyResultPayload[]>([])
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const { data: cycles } = useQuery({ queryKey: ['pms', 'cycles'], queryFn: pmsApi.cycles })

  const addKeyResult = () => setKeyResults((prev) => [...prev, { description: '', targetValue: 0, currentValue: 0 }])
  const updateKeyResult = (index: number, patch: Partial<KeyResultPayload>) =>
    setKeyResults((prev) => prev.map((kr, i) => (i === index ? { ...kr, ...patch } : kr)))
  const removeKeyResult = (index: number) => setKeyResults((prev) => prev.filter((_, i) => i !== index))

  const reset = () => {
    setTitle('')
    setDescription('')
    setWeightage('')
    setTargetDate('')
    setCycleId('')
    setKeyResults([])
    setError(null)
  }

  const handleSubmit = async () => {
    if (!title.trim()) {
      setError('Title is required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await pmsApi.createGoal({
        title,
        description: description || undefined,
        weightage: weightage ? Number(weightage) : undefined,
        targetDate: targetDate || undefined,
        cycleId: cycleId ? Number(cycleId) : undefined,
        keyResults: keyResults.filter((kr) => kr.description.trim().length > 0),
      })
      reset()
      onSuccess()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not create goal.')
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
      title="Add Goal / OKR"
    >
      <div className="space-y-4">
        <Input label="Title" value={title} onChange={(e) => setTitle(e.target.value)} />
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Description</label>
          <textarea
            rows={2}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
        </div>

        <div className="grid grid-cols-3 gap-4">
          <Input label="Weightage %" type="number" value={weightage} onChange={(e) => setWeightage(e.target.value)} />
          <Input label="Target Date" type="date" value={targetDate} onChange={(e) => setTargetDate(e.target.value)} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Cycle</label>
            <select
              className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
              value={cycleId}
              onChange={(e) => setCycleId(e.target.value)}
            >
              <option value="">None</option>
              {cycles?.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Key Results</label>
            <Button type="button" variant="secondary" onClick={addKeyResult}>
              + Add Key Result
            </Button>
          </div>
          {keyResults.map((kr, index) => (
            <div key={index} className="grid grid-cols-[2fr_1fr_1fr_1fr_auto] gap-2">
              <input
                className="rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
                placeholder="Description"
                value={kr.description}
                onChange={(e) => updateKeyResult(index, { description: e.target.value })}
              />
              <input
                className="rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
                placeholder="Metric (e.g. %)"
                value={kr.metric ?? ''}
                onChange={(e) => updateKeyResult(index, { metric: e.target.value })}
              />
              <input
                type="number"
                className="rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
                placeholder="Target"
                value={kr.targetValue}
                onChange={(e) => updateKeyResult(index, { targetValue: Number(e.target.value) })}
              />
              <input
                type="number"
                className="rounded-md border border-gray-300 px-2 py-1 text-sm dark:border-gray-700 dark:bg-gray-900"
                placeholder="Current"
                value={kr.currentValue}
                onChange={(e) => updateKeyResult(index, { currentValue: Number(e.target.value) })}
              />
              <Button type="button" variant="danger" onClick={() => removeKeyResult(index)}>
                ✕
              </Button>
            </div>
          ))}
        </div>

        {error && (
          <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
            {error}
          </p>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <Button variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button isLoading={submitting} onClick={handleSubmit}>
            Create Goal
          </Button>
        </div>
      </div>
    </Modal>
  )
}
