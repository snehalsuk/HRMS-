import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { payrollApi } from '../api/payrollApi'
import type { EmployeeSummary } from '../../../types'

const schema = z.object({
  basicSalary: z.coerce.number().min(0, 'Must be zero or more'),
  hra: z.coerce.number().min(0),
  specialAllowance: z.coerce.number().min(0),
  conveyance: z.coerce.number().min(0),
  providentFund: z.coerce.number().min(0),
  professionalTax: z.coerce.number().min(0),
  healthInsurance: z.coerce.number().min(0),
  effectiveFrom: z.string().min(1, 'Effective date is required'),
})

type FormValues = z.infer<typeof schema>

interface SalaryStructureModalProps {
  open: boolean
  employee: EmployeeSummary | null
  onClose: () => void
  onSuccess: () => void
}

export function SalaryStructureModal({ open, employee, onClose, onSuccess }: SalaryStructureModalProps) {
  const [serverError, setServerError] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { basicSalary: 0, hra: 0, specialAllowance: 0, conveyance: 0, providentFund: 0, professionalTax: 0, healthInsurance: 0, effectiveFrom: new Date().toISOString().slice(0, 10) },
  })

  useEffect(() => {
    if (!open || !employee) return
    payrollApi
      .getSalaryStructure(employee.id)
      .then((s) =>
        reset({
          basicSalary: s.basicSalary,
          hra: s.hra,
          specialAllowance: s.specialAllowance,
          conveyance: s.conveyance,
          providentFund: s.providentFund,
          professionalTax: s.professionalTax,
          healthInsurance: s.healthInsurance,
          effectiveFrom: s.effectiveFrom,
        }),
      )
      .catch(() => {
        reset({ basicSalary: 0, hra: 0, specialAllowance: 0, conveyance: 0, providentFund: 0, professionalTax: 0, healthInsurance: 0, effectiveFrom: new Date().toISOString().slice(0, 10) })
      })
  }, [open, employee, reset])

  if (!employee) return null

  const onSubmit = async (values: FormValues) => {
    setServerError(null)
    try {
      await payrollApi.saveSalaryStructure(employee.id, values)
      onSuccess()
    } catch (err) {
      setServerError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not save salary structure.')
    }
  }

  return (
    <Modal open={open} onClose={onClose} title={`Salary Structure — ${employee.fullName}`}>
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <Input label="Basic Salary" type="number" step="0.01" error={errors.basicSalary?.message} {...register('basicSalary')} />
          <Input label="HRA" type="number" step="0.01" {...register('hra')} />
          <Input label="Special Allowance" type="number" step="0.01" {...register('specialAllowance')} />
          <Input label="Conveyance" type="number" step="0.01" {...register('conveyance')} />
          <Input label="Provident Fund" type="number" step="0.01" {...register('providentFund')} />
          <Input label="Professional Tax" type="number" step="0.01" {...register('professionalTax')} />
          <Input label="Health Insurance" type="number" step="0.01" {...register('healthInsurance')} />
          <Input label="Effective From" type="date" error={errors.effectiveFrom?.message} {...register('effectiveFrom')} />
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
          <Button type="submit" isLoading={isSubmitting}>
            Save
          </Button>
        </div>
      </form>
    </Modal>
  )
}
