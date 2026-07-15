import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Card } from '../../../components/Card'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Table, type Column } from '../../../components/Table'
import { Spinner } from '../../../components/Spinner'
import { pmsApi } from '../api/pmsApi'
import type { AppraisalCycle, CycleStatus } from '../../../types'

const STATUS_TONE: Record<CycleStatus, 'gray' | 'green' | 'blue'> = {
  DRAFT: 'gray',
  ACTIVE: 'green',
  CLOSED: 'blue',
}

export function CyclesSection() {
  const queryClient = useQueryClient()
  const [name, setName] = useState('')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const { data: cycles, isLoading } = useQuery({ queryKey: ['pms', 'cycles'], queryFn: pmsApi.cycles })

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['pms', 'cycles'] })

  const handleCreate = async () => {
    if (!name || !startDate || !endDate) {
      setError('All fields are required')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await pmsApi.createCycle({ name, startDate, endDate })
      setName('')
      setStartDate('')
      setEndDate('')
      invalidate()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not create cycle.')
    } finally {
      setSubmitting(false)
    }
  }

  const activate = async (cycle: AppraisalCycle) => {
    await pmsApi.activateCycle(cycle.id)
    invalidate()
  }

  const close = async (cycle: AppraisalCycle) => {
    await pmsApi.closeCycle(cycle.id)
    invalidate()
  }

  const columns: Column<AppraisalCycle>[] = [
    { header: 'Name', render: (c) => c.name },
    { header: 'Start', render: (c) => new Date(c.startDate).toLocaleDateString() },
    { header: 'End', render: (c) => new Date(c.endDate).toLocaleDateString() },
    { header: 'Status', render: (c) => <Badge tone={STATUS_TONE[c.status]}>{c.status}</Badge> },
    {
      header: 'Actions',
      render: (c) => (
        <div className="flex gap-2">
          {c.status === 'DRAFT' && <Button onClick={() => activate(c)}>Activate</Button>}
          {c.status === 'ACTIVE' && (
            <Button variant="danger" onClick={() => close(c)}>
              Close
            </Button>
          )}
        </div>
      ),
    },
  ]

  return (
    <div className="space-y-4">
      <Card className="flex flex-wrap items-end gap-4 p-4">
        <Input label="Cycle Name" value={name} onChange={(e) => setName(e.target.value)} />
        <Input label="Start Date" type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
        <Input label="End Date" type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
        <Button isLoading={submitting} onClick={handleCreate}>
          Create Cycle
        </Button>
      </Card>

      {error && (
        <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
          {error}
        </p>
      )}

      {isLoading ? <Spinner /> : <Table columns={columns} data={cycles ?? []} keyExtractor={(c) => c.id} />}
    </div>
  )
}
