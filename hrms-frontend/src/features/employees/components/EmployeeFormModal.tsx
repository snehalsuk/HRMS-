import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { departmentApi, employeeApi } from '../api/employeeApi'
import type { Employee } from '../../../types'

const baseSchema = {
  firstName: z.string().min(1, 'First name is required').max(50),
  lastName: z.string().min(1, 'Last name is required').max(50),
  gender: z.string().optional(),
  dateOfBirth: z.string().optional(),
  phone: z.string().optional(),
  designation: z.string().optional(),
  departmentId: z.string().optional(),
  managerId: z.string().optional(),
  bankAccountNo: z.string().optional(),
  bankIfsc: z.string().optional(),
  panOrSsn: z.string().optional(),
}

const createSchema = z.object({
  ...baseSchema,
  username: z.string().min(1, 'Username is required').max(50),
  email: z.string().min(1, 'Email is required').email('Must be a valid email'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
  role: z.enum(['ADMIN', 'HR', 'MANAGER', 'EMPLOYEE']),
  joiningDate: z.string().min(1, 'Joining date is required'),
})

const updateSchema = z.object({
  ...baseSchema,
  employmentStatus: z.enum(['ACTIVE', 'ON_LEAVE', 'TERMINATED']).optional(),
})

type CreateValues = z.infer<typeof createSchema>
type UpdateValues = z.infer<typeof updateSchema>

interface EmployeeFormModalProps {
  open: boolean
  onClose: () => void
  onSuccess: () => void
  employee?: Employee | null
}

export function EmployeeFormModal({ open, onClose, onSuccess, employee }: EmployeeFormModalProps) {
  const isEdit = !!employee
  const [serverError, setServerError] = useState<string | null>(null)

  const { data: departments } = useQuery({ queryKey: ['departments'], queryFn: departmentApi.findAll })
  const { data: orgChart } = useQuery({ queryKey: ['employees', 'org-chart'], queryFn: employeeApi.orgChart })

  const createForm = useForm<CreateValues>({
    resolver: zodResolver(createSchema),
    defaultValues: { role: 'EMPLOYEE' },
  })

  const updateForm = useForm<UpdateValues>({
    resolver: zodResolver(updateSchema),
    values: employee
      ? {
          firstName: employee.firstName,
          lastName: employee.lastName,
          gender: employee.gender ?? '',
          dateOfBirth: employee.dateOfBirth ?? '',
          phone: employee.phone ?? '',
          designation: employee.designation ?? '',
          departmentId: employee.departmentId ? String(employee.departmentId) : '',
          managerId: employee.managerId ? String(employee.managerId) : '',
          bankAccountNo: employee.bankAccountNo ?? '',
          bankIfsc: employee.bankIfsc ?? '',
          panOrSsn: employee.panOrSsn ?? '',
          employmentStatus: employee.employmentStatus,
        }
      : undefined,
  })

  const submitCreate = async (values: CreateValues) => {
    setServerError(null)
    try {
      await employeeApi.create({
        ...values,
        departmentId: values.departmentId ? Number(values.departmentId) : undefined,
        managerId: values.managerId ? Number(values.managerId) : undefined,
      })
      onSuccess()
    } catch (err) {
      setServerError(extractError(err))
    }
  }

  const submitUpdate = async (values: UpdateValues) => {
    if (!employee) return
    setServerError(null)
    try {
      await employeeApi.update(employee.id, {
        ...values,
        departmentId: values.departmentId ? Number(values.departmentId) : undefined,
        managerId: values.managerId ? Number(values.managerId) : undefined,
      })
      onSuccess()
    } catch (err) {
      setServerError(extractError(err))
    }
  }

  return (
    <Modal open={open} onClose={onClose} title={isEdit ? 'Edit Employee' : 'Add Employee'}>
      <form
        onSubmit={isEdit ? updateForm.handleSubmit(submitUpdate) : createForm.handleSubmit(submitCreate)}
        noValidate
        className="max-h-[70vh] space-y-4 overflow-y-auto pr-1"
      >
        {!isEdit && (
          <div className="grid grid-cols-2 gap-4">
            <Input label="Username" error={createForm.formState.errors.username?.message} {...createForm.register('username')} />
            <Input label="Email" type="email" error={createForm.formState.errors.email?.message} {...createForm.register('email')} />
            <Input
              label="Password"
              type="password"
              error={createForm.formState.errors.password?.message}
              {...createForm.register('password')}
            />
            <div className="flex flex-col gap-1">
              <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Role</label>
              <select
                className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
                {...createForm.register('role')}
              >
                <option value="EMPLOYEE">Employee</option>
                <option value="MANAGER">Manager</option>
                <option value="HR">HR</option>
                <option value="ADMIN">Admin</option>
              </select>
            </div>
          </div>
        )}

        <div className="grid grid-cols-2 gap-4">
          {isEdit ? (
            <>
              <Input label="First name" error={updateForm.formState.errors.firstName?.message} {...updateForm.register('firstName')} />
              <Input label="Last name" error={updateForm.formState.errors.lastName?.message} {...updateForm.register('lastName')} />
              <Input label="Gender" {...updateForm.register('gender')} />
              <Input label="Date of birth" type="date" {...updateForm.register('dateOfBirth')} />
              <Input label="Phone" {...updateForm.register('phone')} />
              <Input label="Designation" {...updateForm.register('designation')} />
            </>
          ) : (
            <>
              <Input label="First name" error={createForm.formState.errors.firstName?.message} {...createForm.register('firstName')} />
              <Input label="Last name" error={createForm.formState.errors.lastName?.message} {...createForm.register('lastName')} />
              <Input label="Gender" {...createForm.register('gender')} />
              <Input label="Date of birth" type="date" {...createForm.register('dateOfBirth')} />
              <Input label="Phone" {...createForm.register('phone')} />
              <Input label="Designation" {...createForm.register('designation')} />
              <Input
                label="Joining date"
                type="date"
                error={createForm.formState.errors.joiningDate?.message}
                {...createForm.register('joiningDate')}
              />
            </>
          )}

          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Department</label>
            <select
              className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
              {...(isEdit ? updateForm.register('departmentId') : createForm.register('departmentId'))}
            >
              <option value="">— None —</option>
              {departments?.map((dept) => (
                <option key={dept.id} value={dept.id}>
                  {dept.name}
                </option>
              ))}
            </select>
          </div>

          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Manager</label>
            <select
              className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
              {...(isEdit ? updateForm.register('managerId') : createForm.register('managerId'))}
            >
              <option value="">— None —</option>
              {orgChart
                ?.filter((e) => e.id !== employee?.id)
                .map((emp) => (
                  <option key={emp.id} value={emp.id}>
                    {emp.fullName}
                  </option>
                ))}
            </select>
          </div>

          {isEdit && (
            <div className="flex flex-col gap-1">
              <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Status</label>
              <select
                className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
                {...updateForm.register('employmentStatus')}
              >
                <option value="ACTIVE">Active</option>
                <option value="ON_LEAVE">On Leave</option>
                <option value="TERMINATED">Terminated</option>
              </select>
            </div>
          )}

          {isEdit ? (
            <>
              <Input label="Bank account no." {...updateForm.register('bankAccountNo')} />
              <Input label="Bank IFSC" {...updateForm.register('bankIfsc')} />
              <Input label="PAN / SSN" {...updateForm.register('panOrSsn')} />
            </>
          ) : (
            <>
              <Input label="Bank account no." {...createForm.register('bankAccountNo')} />
              <Input label="Bank IFSC" {...createForm.register('bankIfsc')} />
              <Input label="PAN / SSN" {...createForm.register('panOrSsn')} />
            </>
          )}
        </div>

        {serverError && (
          <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
            {serverError}
          </p>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" isLoading={isEdit ? updateForm.formState.isSubmitting : createForm.formState.isSubmitting}>
            {isEdit ? 'Save changes' : 'Create employee'}
          </Button>
        </div>
      </form>
    </Modal>
  )
}

function extractError(err: unknown): string {
  if (isAxiosError(err) && err.response?.data?.message) {
    return err.response.data.message
  }
  return 'Something went wrong. Please try again.'
}
