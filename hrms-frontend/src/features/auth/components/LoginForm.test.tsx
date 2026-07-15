import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import { LoginForm } from './LoginForm'
import { AuthProvider } from '../../../hooks/useAuth'
import { authApi } from '../api/authApi'

vi.mock('../api/authApi', () => ({
  authApi: {
    login: vi.fn(),
    verifyMfaLogin: vi.fn(),
    refresh: vi.fn(),
    logout: vi.fn(),
    me: vi.fn(),
  },
}))

function renderLoginForm() {
  return render(
    <MemoryRouter initialEntries={['/login']}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginForm />} />
          <Route path="/dashboard" element={<div>Dashboard Home</div>} />
        </Routes>
      </AuthProvider>
    </MemoryRouter>,
  )
}

describe('LoginForm', () => {
  beforeEach(() => {
    vi.mocked(authApi.refresh).mockRejectedValue(new Error('no session'))
  })

  it('renders username and password fields', async () => {
    renderLoginForm()
    expect(await screen.findByLabelText(/username or email/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /sign in/i })).toBeInTheDocument()
  })

  it('shows validation errors when submitted empty', async () => {
    const user = userEvent.setup()
    renderLoginForm()
    await screen.findByLabelText(/username or email/i)

    await user.click(screen.getByRole('button', { name: /sign in/i }))

    expect(await screen.findByText(/username or email is required/i)).toBeInTheDocument()
    expect(screen.getByText(/password is required/i)).toBeInTheDocument()
    expect(authApi.login).not.toHaveBeenCalled()
  })

  it('logs in successfully and navigates to the dashboard', async () => {
    vi.mocked(authApi.login).mockResolvedValue({
      mfaRequired: false,
      mfaToken: null,
      tokens: {
        accessToken: 'fake-access-token',
        tokenType: 'Bearer',
        expiresInMs: 900_000,
        user: { id: 1, username: 'jsmith', email: 'employee@hrms.local', role: 'EMPLOYEE', employeeId: 3, fullName: 'John Smith', mfaEnabled: false },
      },
    })

    const user = userEvent.setup()
    renderLoginForm()
    await screen.findByLabelText(/username or email/i)

    await user.type(screen.getByLabelText(/username or email/i), 'jsmith')
    await user.type(screen.getByLabelText(/password/i), 'Password@123')
    await user.click(screen.getByRole('button', { name: /sign in/i }))

    await waitFor(() => {
      expect(authApi.login).toHaveBeenCalledWith({ usernameOrEmail: 'jsmith', password: 'Password@123' })
    })
    expect(await screen.findByText('Dashboard Home')).toBeInTheDocument()
  })

  it('prompts for an MFA code when required, then logs in after verification', async () => {
    vi.mocked(authApi.login).mockResolvedValue({ mfaRequired: true, mfaToken: 'challenge-token', tokens: null })
    vi.mocked(authApi.verifyMfaLogin).mockResolvedValue({
      accessToken: 'fake-access-token',
      tokenType: 'Bearer',
      expiresInMs: 900_000,
      user: { id: 1, username: 'admin', email: 'admin@hrms.local', role: 'ADMIN', employeeId: null, fullName: 'admin', mfaEnabled: true },
    })

    const user = userEvent.setup()
    renderLoginForm()
    await screen.findByLabelText(/username or email/i)

    await user.type(screen.getByLabelText(/username or email/i), 'admin')
    await user.type(screen.getByLabelText(/password/i), 'Admin@123')
    await user.click(screen.getByRole('button', { name: /sign in/i }))

    const codeInput = await screen.findByLabelText(/authentication code/i)
    await user.type(codeInput, '123456')
    await user.click(screen.getByRole('button', { name: /verify/i }))

    await waitFor(() => {
      expect(authApi.verifyMfaLogin).toHaveBeenCalledWith('challenge-token', '123456')
    })
    expect(await screen.findByText('Dashboard Home')).toBeInTheDocument()
  })

  it('shows a server error message when login fails', async () => {
    const axiosError = {
      isAxiosError: true,
      response: { data: { message: 'Invalid username or password' } },
    }
    vi.mocked(authApi.login).mockRejectedValue(axiosError)

    const user = userEvent.setup()
    renderLoginForm()
    await screen.findByLabelText(/username or email/i)

    await user.type(screen.getByLabelText(/username or email/i), 'jsmith')
    await user.type(screen.getByLabelText(/password/i), 'wrong-password')
    await user.click(screen.getByRole('button', { name: /sign in/i }))

    expect(await screen.findByRole('alert')).toHaveTextContent(/invalid username or password/i)
  })
})
