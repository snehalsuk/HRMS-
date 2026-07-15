import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useNavigate, useLocation } from 'react-router-dom'
import { Input } from '../../../components/Input'
import { Button } from '../../../components/Button'
import { useAuth } from '../../../hooks/useAuth'
import { isAxiosError } from 'axios'

const loginSchema = z.object({
  usernameOrEmail: z.string().min(1, 'Username or email is required'),
  password: z.string().min(1, 'Password is required'),
})

export type LoginFormValues = z.infer<typeof loginSchema>

const mfaSchema = z.object({
  code: z.string().min(6, 'Enter the 6-digit code').max(6, 'Enter the 6-digit code'),
})

type MfaFormValues = z.infer<typeof mfaSchema>

export function LoginForm() {
  const { login, verifyMfa } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [serverError, setServerError] = useState<string | null>(null)
  const [mfaToken, setMfaToken] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({ resolver: zodResolver(loginSchema) })

  const mfaForm = useForm<MfaFormValues>({ resolver: zodResolver(mfaSchema) })

  const redirectAfterLogin = () => {
    const redirectTo = (location.state as { from?: Location })?.from?.pathname ?? '/dashboard'
    navigate(redirectTo, { replace: true })
  }

  const onSubmit = async (values: LoginFormValues) => {
    setServerError(null)
    try {
      const outcome = await login(values)
      if (outcome.mfaRequired) {
        setMfaToken(outcome.mfaToken)
        return
      }
      redirectAfterLogin()
    } catch (err) {
      if (isAxiosError(err) && err.response?.data?.message) {
        setServerError(err.response.data.message)
      } else {
        setServerError('Unable to sign in. Please try again.')
      }
    }
  }

  const onSubmitMfa = async (values: MfaFormValues) => {
    if (!mfaToken) return
    setServerError(null)
    try {
      await verifyMfa(mfaToken, values.code)
      redirectAfterLogin()
    } catch (err) {
      if (isAxiosError(err) && err.response?.data?.message) {
        setServerError(err.response.data.message)
      } else {
        setServerError('Invalid or expired code. Please try again.')
      }
    }
  }

  if (mfaToken) {
    return (
      <form key="mfa-step" onSubmit={mfaForm.handleSubmit(onSubmitMfa)} noValidate className="space-y-4">
        <p className="text-sm text-gray-600 dark:text-gray-400">
          Enter the 6-digit code from your authenticator app.
        </p>
        <Input
          label="Authentication code"
          inputMode="numeric"
          autoComplete="one-time-code"
          error={mfaForm.formState.errors.code?.message}
          {...mfaForm.register('code')}
        />

        {serverError && (
          <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
            {serverError}
          </p>
        )}

        <Button type="submit" isLoading={mfaForm.formState.isSubmitting} className="w-full">
          Verify
        </Button>
        <Button type="button" variant="ghost" className="w-full" onClick={() => setMfaToken(null)}>
          Back to sign in
        </Button>
      </form>
    )
  }

  return (
    <form key="credentials-step" onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
      <Input
        label="Username or email"
        autoComplete="username"
        error={errors.usernameOrEmail?.message}
        {...register('usernameOrEmail')}
      />
      <Input
        label="Password"
        type="password"
        autoComplete="current-password"
        error={errors.password?.message}
        {...register('password')}
      />

      {serverError && (
        <p role="alert" className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-900/30 dark:text-red-300">
          {serverError}
        </p>
      )}

      <Button type="submit" isLoading={isSubmitting} className="w-full">
        Sign in
      </Button>
    </form>
  )
}
