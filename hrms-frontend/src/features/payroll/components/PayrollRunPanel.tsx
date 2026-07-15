import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Card } from '../../../components/Card'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Table, type Column } from '../../../components/Table'
import { payrollApi } from '../api/payrollApi'
import type { PayrollRecord } from '../../../types'

const STATUS_TONE: Record<PayrollRecord['status'], 'green' | 'yellow' | 'red'> = {
  PAID: 'green',
  DRAFT: 'yellow',
  REJECTED: 'red',
}

function currentPeriod() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

export function PayrollRunPanel() {
  const queryClient = useQueryClient()
  const [payPeriod, setPayPeriod] = useState(currentPeriod())
  const [error, setError] = useState<string | null>(null)

  const { data: records, refetch, isFetching } = useQuery({
    queryKey: ['payroll', 'period', payPeriod],
    queryFn: () => payrollApi.byPeriod(payPeriod),
  })

  const runMutation = useMutation({
    mutationFn: () => payrollApi.run(payPeriod),
    onSuccess: () => {
      setError(null)
      refetch()
    },
    onError: (err) =>
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Payroll run failed.'),
  })

  const markPaid = async (record: PayrollRecord) => {
    await payrollApi.markPaid(record.id)
    refetch()
    queryClient.invalidateQueries({ queryKey: ['payroll'] })
  }

  const reject = async (record: PayrollRecord) => {
    await payrollApi.reject(record.id)
    refetch()
  }

  const columns: Column<PayrollRecord>[] = [
    { header: 'Employee', render: (p) => p.employeeName },
    { header: 'Gross', render: (p) => (p.basicSalary + p.allowances).toFixed(2) },
    { header: 'Net Pay', render: (p) => p.netPay.toFixed(2) },
    { header: 'Status', render: (p) => <Badge tone={STATUS_TONE[p.status]}>{p.status}</Badge> },
    {
      header: 'Actions',
      render: (p) =>
        p.status === 'DRAFT' ? (
          <div className="flex gap-2">
            <Button onClick={() => markPaid(p)}>Mark Paid</Button>
            <Button variant="danger" onClick={() => reject(p)}>
              Reject
            </Button>
          </div>
        ) : (
          <span className="text-xs text-gray-400">—</span>
        ),
    },
  ]

  return (
    <div className="space-y-4">
      <Card className="flex flex-wrap items-end gap-4 p-4">
        <Input label="Pay Period" type="month" value={payPeriod} onChange={(e) => setPayPeriod(e.target.value)} />
        <Button isLoading={runMutation.isPending} onClick={() => runMutation.mutate()}>
          Run Payroll
        </Button>
        {isFetching && <span className="text-xs text-gray-400">Refreshing…</span>}
      </Card>

      {error && (
        <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
          {error}
        </p>
      )}

      <Table columns={columns} data={records ?? []} keyExtractor={(p) => p.id} emptyMessage="No payroll run yet for this period" />
    </div>
  )
}
