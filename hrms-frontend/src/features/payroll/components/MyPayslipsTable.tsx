import { useQuery } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Badge } from '../../../components/Badge'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { payrollApi } from '../api/payrollApi'
import type { PayrollRecord } from '../../../types'

const STATUS_TONE: Record<PayrollRecord['status'], 'green' | 'yellow' | 'red'> = {
  PAID: 'green',
  DRAFT: 'yellow',
  REJECTED: 'red',
}

export function MyPayslipsTable() {
  const { data, isLoading } = useQuery({ queryKey: ['payroll', 'mine'], queryFn: () => payrollApi.mine() })

  const columns: Column<PayrollRecord>[] = [
    { header: 'Period', render: (p) => p.payPeriod },
    { header: 'Gross', render: (p) => (p.basicSalary + p.allowances).toFixed(2) },
    { header: 'Deductions', render: (p) => (p.deductions + p.tdsAmount + p.unpaidLeaveDeduction).toFixed(2) },
    { header: 'Net Pay', render: (p) => p.netPay.toFixed(2) },
    { header: 'Status', render: (p) => <Badge tone={STATUS_TONE[p.status]}>{p.status}</Badge> },
    {
      header: 'Payslip',
      render: (p) =>
        p.payslipAvailable ? (
          <Button variant="secondary" onClick={() => payrollApi.downloadPayslip(p.id, `payslip_${p.payPeriod}.pdf`)}>
            Download
          </Button>
        ) : (
          <span className="text-xs text-gray-400">Not yet available</span>
        ),
    },
  ]

  if (isLoading) return <Spinner />

  return <Table columns={columns} data={data?.content ?? []} keyExtractor={(p) => p.id} emptyMessage="No payslips yet" />
}
