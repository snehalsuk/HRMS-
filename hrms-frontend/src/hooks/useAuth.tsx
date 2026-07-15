import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi, type LoginPayload } from '../features/auth/api/authApi'
import { tokenStore } from '../utils/tokenStore'
import type { UserSummary } from '../types'

export type LoginOutcome = { mfaRequired: true; mfaToken: string } | { mfaRequired: false }

interface AuthContextValue {
  user: UserSummary | null
  isAuthenticated: boolean
  isBootstrapping: boolean
  login: (payload: LoginPayload) => Promise<LoginOutcome>
  verifyMfa: (mfaToken: string, code: string) => Promise<void>
  logout: () => Promise<void>
  refreshUser: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(null)
  const [isBootstrapping, setIsBootstrapping] = useState(true)

  useEffect(() => {
    tokenStore.registerUnauthorizedHandler(() => {
      tokenStore.setAccessToken(null)
      setUser(null)
    })
  }, [])

  useEffect(() => {
    authApi
      .refresh()
      .then((result) => {
        tokenStore.setAccessToken(result.accessToken)
        setUser(result.user)
      })
      .catch(() => {
        tokenStore.setAccessToken(null)
        setUser(null)
      })
      .finally(() => setIsBootstrapping(false))
  }, [])

  const login = useCallback(async (payload: LoginPayload): Promise<LoginOutcome> => {
    const result = await authApi.login(payload)
    if (result.mfaRequired && result.mfaToken) {
      return { mfaRequired: true, mfaToken: result.mfaToken }
    }
    if (result.tokens) {
      tokenStore.setAccessToken(result.tokens.accessToken)
      setUser(result.tokens.user)
    }
    return { mfaRequired: false }
  }, [])

  const verifyMfa = useCallback(async (mfaToken: string, code: string) => {
    const result = await authApi.verifyMfaLogin(mfaToken, code)
    tokenStore.setAccessToken(result.accessToken)
    setUser(result.user)
  }, [])

  const logout = useCallback(async () => {
    try {
      await authApi.logout()
    } finally {
      tokenStore.setAccessToken(null)
      setUser(null)
    }
  }, [])

  const refreshUser = useCallback(async () => {
    const summary = await authApi.me()
    setUser(summary)
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: !!user, isBootstrapping, login, verifyMfa, logout, refreshUser }),
    [user, isBootstrapping, login, verifyMfa, logout, refreshUser],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
