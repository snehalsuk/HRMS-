import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Table, type Column } from '../../../components/Table'
import { Button } from '../../../components/Button'
import { Spinner } from '../../../components/Spinner'
import { employeeApi } from '../../employees/api/employeeApi'
import { SalaryStructureModal } from './SalaryStructureModal'
import type { EmployeeSummary } from '../../../types'

export function SalaryStructuresSection() {
  const [selected, setSelected] = useState<EmployeeSummary | null>(null)
  const { data: employees, isLoading } = useQuery({ queryKey: ['employees', 'org-chart'], queryFn: employeeApi.orgChart })

  const columns: Column<EmployeeSummary>[] = [
    { header: 'Employee', render: (e) => e.fullName },
    { header: 'Department', render: (e) => e.departmentName ?? '—' },
    { header: 'Designation', render: (e) => e.designation ?? '—' },
    {
      header: 'Actions',
      render: (e) => (
        <Button variant="secondary" onClick={() => setSelected(e)}>
          Manage Salary
        </Button>
      ),
    },
  ]

  if (isLoading) return <Spinner />

  return (
    <>
      <Table columns={columns} data={employees ?? []} keyExtractor={(e) => e.id} />
      <SalaryStructureModal open={!!selected} employee={selected} onClose={() => setSelected(null)} onSuccess={() => setSelected(null)} />
    </>
  )
}
