import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { isAxiosError } from 'axios'
import { Card } from '../../../components/Card'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { useAuth } from '../../../hooks/useAuth'
import { authApi, type MfaSetupResult } from '../api/authApi'

const codeSchema = z.object({ code: z.string().min(6, 'Enter the 6-digit code').max(6, 'Enter the 6-digit code') })
type CodeFormValues = z.infer<typeof codeSchema>

export function SecuritySettingsPage() {
  const { user, refreshUser } = useAuth()
  const [setup, setSetup] = useState<MfaSetupResult | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [message, setMessage] = useState<string | null>(null)

  const enableForm = useForm<CodeFormValues>({ resolver: zodResolver(codeSchema) })
  const disableForm = useForm<CodeFormValues>({ resolver: zodResolver(codeSchema) })

  const startSetup = async () => {
    setError(null)
    setMessage(null)
    try {
      const result = await authApi.setupMfa()
      setSetup(result)
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Could not start MFA setup.')
    }
  }

  const onEnable = async (values: CodeFormValues) => {
    setError(null)
    try {
      await authApi.enableMfa(values.code)
      setSetup(null)
      setMessage('Two-factor authentication is now enabled on your account.')
      enableForm.reset()
      await refreshUser()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Invalid code. Please try again.')
    }
  }

  const onDisable = async (values: CodeFormValues) => {
    setError(null)
    try {
      await authApi.disableMfa(values.code)
      setMessage('Two-factor authentication has been disabled.')
      disableForm.reset()
      await refreshUser()
    } catch (err) {
      setError(isAxiosError(err) && err.response?.data?.message ? err.response.data.message : 'Invalid code. Please try again.')
    }
  }

  const mfaEnabled = user?.mfaEnabled ?? false

  return (
    <div className="max-w-xl space-y-6">
      <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Security Settings</h1>

      <Card className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Two-Factor Authentication (TOTP)</h2>
          <Badge tone={mfaEnabled ? 'green' : 'gray'}>{mfaEnabled ? 'Enabled' : 'Disabled'}</Badge>
        </div>
        <p className="text-sm text-gray-500 dark:text-gray-400">
          Protect your account with a time-based one-time code from an authenticator app like Google Authenticator or Authy.
        </p>

        {message && <p className="text-sm text-green-700 dark:text-green-400">{message}</p>}
        {error && (
          <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
            {error}
          </p>
        )}

        {!setup && !mfaEnabled && (
          <Button onClick={startSetup}>Set up two-factor authentication</Button>
        )}

        {setup && (
          <div className="space-y-3">
            <img src={setup.qrCodeDataUri} alt="MFA QR code" className="h-48 w-48 rounded-md border border-gray-200 dark:border-gray-800" />
            <p className="text-xs text-gray-500 dark:text-gray-400">
              Can't scan? Enter this code manually: <code className="font-mono">{setup.secret}</code>
            </p>
            <form onSubmit={enableForm.handleSubmit(onEnable)} noValidate className="flex items-end gap-2">
              <Input
                label="Enter the code from your app"
                inputMode="numeric"
                error={enableForm.formState.errors.code?.message}
                {...enableForm.register('code')}
              />
              <Button type="submit" isLoading={enableForm.formState.isSubmitting}>
                Confirm & Enable
              </Button>
            </form>
          </div>
        )}

        {mfaEnabled && (
          <form onSubmit={disableForm.handleSubmit(onDisable)} noValidate className="flex items-end gap-2">
            <Input
              label="Enter your current code to disable"
              inputMode="numeric"
              error={disableForm.formState.errors.code?.message}
              {...disableForm.register('code')}
            />
            <Button type="submit" variant="danger" isLoading={disableForm.formState.isSubmitting}>
              Disable
            </Button>
          </form>
        )}
      </Card>
    </div>
  )
}
