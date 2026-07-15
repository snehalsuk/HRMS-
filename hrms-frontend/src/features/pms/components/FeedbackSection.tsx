import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Card } from '../../../components/Card'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import { employeeApi } from '../../employees/api/employeeApi'

export function FeedbackSection() {
  const queryClient = useQueryClient()
  const [toEmployeeId, setToEmployeeId] = useState('')
  const [type, setType] = useState('PEER')
  const [message, setMessage] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const { data: employees } = useQuery({ queryKey: ['employees', 'org-chart'], queryFn: employeeApi.orgChart })
  const { data: received, isLoading } = useQuery({ queryKey: ['pms', 'feedback', 'received'], queryFn: pmsApi.receivedFeedback })

  const handleSubmit = async () => {
    if (!toEmployeeId || !message.trim()) {
      setError('Recipient and message are required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await pmsApi.giveFeedback({ toEmployeeId: Number(toEmployeeId), type, message })
      setMessage('')
      queryClient.invalidateQueries({ queryKey: ['pms', 'feedback'] })
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not share feedback.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="space-y-6">
      <Card className="space-y-3">
        <h3 className="font-medium text-gray-900 dark:text-gray-100">Give Feedback</h3>
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
          <select
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={toEmployeeId}
            onChange={(e) => setToEmployeeId(e.target.value)}
          >
            <option value="">Select recipient…</option>
            {employees?.map((e) => (
              <option key={e.id} value={e.id}>
                {e.fullName}
              </option>
            ))}
          </select>
          <select
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            value={type}
            onChange={(e) => setType(e.target.value)}
          >
            <option value="PEER">Peer Feedback</option>
            <option value="MANAGER_1ON1">Manager 1-on-1 Note</option>
          </select>
        </div>
        <textarea
          rows={3}
          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
          placeholder="Write your feedback…"
          value={message}
          onChange={(e) => setMessage(e.target.value)}
        />
        {error && <p className="text-sm text-red-600 dark:text-red-400">{error}</p>}
        <Button isLoading={submitting} onClick={handleSubmit}>
          Share Feedback
        </Button>
      </Card>

      <div className="space-y-3">
        <h3 className="font-medium text-gray-900 dark:text-gray-100">Received Feedback</h3>
        {isLoading ? (
          <Spinner />
        ) : (
          received?.map((f) => (
            <Card key={f.id}>
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-gray-900 dark:text-gray-100">{f.fromEmployeeName}</span>
                <Badge tone={f.type === 'PEER' ? 'blue' : 'gray'}>{f.type === 'PEER' ? 'Peer' : '1-on-1'}</Badge>
              </div>
              <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">{f.message}</p>
              <p className="mt-1 text-xs text-gray-400">{new Date(f.createdAt).toLocaleString()}</p>
            </Card>
          ))
        )}
        {received?.length === 0 && <p className="text-sm text-gray-500 dark:text-gray-400">No feedback received yet.</p>}
      </div>
    </div>
  )
}
