import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../../../hooks/useAuth'
import { Card } from '../../../components/Card'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Table, type Column } from '../../../components/Table'
import { Spinner } from '../../../components/Spinner'
import { employeeApi } from '../api/employeeApi'
import { EmployeeFormModal } from '../components/EmployeeFormModal'
import type { Employee } from '../../../types'

const STATUS_TONE: Record<Employee['employmentStatus'], 'green' | 'yellow' | 'red'> = {
  ACTIVE: 'green',
  ON_LEAVE: 'yellow',
  TERMINATED: 'red',
}

export function EmployeeListPage() {
  const { user } = useAuth()
  const canManage = user?.role === 'ADMIN' || user?.role === 'HR'
  const queryClient = useQueryClient()

  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const [modalState, setModalState] = useState<{ open: boolean; employee: Employee | null }>({
    open: false,
    employee: null,
  })

  const { data, isLoading } = useQuery({
    queryKey: ['employees', 'search', { search, page }],
    queryFn: () => employeeApi.search({ search: search || undefined, page, size: 10 }),
  })

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['employees'] })

  const handleDelete = async (employee: Employee) => {
    if (!window.confirm(`Remove ${employee.fullName} from the directory?`)) return
    await employeeApi.remove(employee.id)
    invalidate()
  }

  const columns: Column<Employee>[] = [
    { header: 'Code', render: (e) => e.employeeCode },
    { header: 'Name', render: (e) => e.fullName },
    { header: 'Department', render: (e) => e.departmentName ?? '—' },
    { header: 'Designation', render: (e) => e.designation ?? '—' },
    { header: 'Joined', render: (e) => new Date(e.joiningDate).toLocaleDateString() },
    {
      header: 'Status',
      render: (e) => <Badge tone={STATUS_TONE[e.employmentStatus]}>{e.employmentStatus}</Badge>,
    },
    ...(canManage
      ? [
          {
            header: 'Actions',
            render: (e: Employee) => (
              <div className="flex gap-2">
                <Button variant="secondary" onClick={() => setModalState({ open: true, employee: e })}>
                  Edit
                </Button>
                <Button variant="danger" onClick={() => handleDelete(e)}>
                  Delete
                </Button>
              </div>
            ),
          },
        ]
      : []),
  ]

  return (
    <div className="space-y-4">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Employee Directory</h1>
        {canManage && (
          <Button onClick={() => setModalState({ open: true, employee: null })}>Add Employee</Button>
        )}
      </div>

      <Card className="p-4">
        <Input
          placeholder="Search by name or employee code…"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value)
            setPage(0)
          }}
        />
      </Card>

      {isLoading ? (
        <Spinner />
      ) : (
        <>
          <Table columns={columns} data={data?.content ?? []} keyExtractor={(e) => e.id} />

          <div className="flex items-center justify-between">
            <p className="text-sm text-gray-500 dark:text-gray-400">
              Page {(data?.page ?? 0) + 1} of {Math.max(data?.totalPages ?? 1, 1)} · {data?.totalElements ?? 0} employees
            </p>
            <div className="flex gap-2">
              <Button variant="secondary" disabled={page === 0} onClick={() => setPage((p) => Math.max(0, p - 1))}>
                Previous
              </Button>
              <Button
                variant="secondary"
                disabled={data?.last ?? true}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}

      {canManage && (
        <EmployeeFormModal
          open={modalState.open}
          employee={modalState.employee}
          onClose={() => setModalState({ open: false, employee: null })}
          onSuccess={() => {
            setModalState({ open: false, employee: null })
            invalidate()
          }}
        />
      )}
    </div>
  )
}
