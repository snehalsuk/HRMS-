import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Modal } from '../../../components/Modal'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { leaveApi } from '../api/leaveApi'

const schema = z
  .object({
    leaveTypeId: z.string().min(1, 'Leave type is required'),
    startDate: z.string().min(1, 'Start date is required'),
    endDate: z.string().min(1, 'End date is required'),
    reason: z.string().min(1, 'Reason is required'),
  })
  .refine((v) => v.endDate >= v.startDate, { message: 'End date cannot be before start date', path: ['endDate'] })

type FormValues = z.infer<typeof schema>

interface LeaveApplyModalProps {
  open: boolean
  onClose: () => void
  onSuccess: () => void
}

export function LeaveApplyModal({ open, onClose, onSuccess }: LeaveApplyModalProps) {
  const [serverError, setServerError] = useState<string | null>(null)
  const [document, setDocument] = useState<File | null>(null)

  const { data: leaveTypes } = useQuery({ queryKey: ['leave-types'], queryFn: leaveApi.activeTypes })

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) })

  const selectedTypeId = watch('leaveTypeId')
  const selectedType = leaveTypes?.find((t) => String(t.id) === selectedTypeId)

  const onSubmit = async (values: FormValues) => {
    setServerError(null)
    try {
      await leaveApi.apply({
        leaveTypeId: Number(values.leaveTypeId),
        startDate: values.startDate,
        endDate: values.endDate,
        reason: values.reason,
        document: document ?? undefined,
      })
      onSuccess()
    } catch (err) {
      setServerError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not submit leave request.')
    }
  }

  return (
    <Modal open={open} onClose={onClose} title="Apply for Leave">
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Leave type</label>
          <select
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            {...register('leaveTypeId')}
          >
            <option value="">Select a leave type…</option>
            {leaveTypes?.map((type) => (
              <option key={type.id} value={type.id}>
                {type.name}
              </option>
            ))}
          </select>
          {errors.leaveTypeId && <p className="text-xs text-red-600 dark:text-red-400">{errors.leaveTypeId.message}</p>}
        </div>

        <div className="grid grid-cols-2 gap-4">
          <Input label="Start date" type="date" error={errors.startDate?.message} {...register('startDate')} />
          <Input label="End date" type="date" error={errors.endDate?.message} {...register('endDate')} />
        </div>

        <div className="flex flex-col gap-1">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Reason</label>
          <textarea
            rows={3}
            className="rounded-md border border-gray-300 px-3 py-2 text-sm dark:border-gray-700 dark:bg-gray-900"
            {...register('reason')}
          />
          {errors.reason && <p className="text-xs text-red-600 dark:text-red-400">{errors.reason.message}</p>}
        </div>

        {selectedType?.requiresDocument && (
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-gray-700 dark:text-gray-300">
              Supporting document <span className="text-red-500">(required)</span>
            </label>
            <input type="file" onChange={(e) => setDocument(e.target.files?.[0] ?? null)} />
          </div>
        )}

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
            Submit request
          </Button>
        </div>
      </form>
    </Modal>
  )
}
