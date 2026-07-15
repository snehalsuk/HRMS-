import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, UserSummary } from '../../../types'

export interface LoginPayload {
  usernameOrEmail: string
  password: string
}

export interface LoginResult {
  accessToken: string
  tokenType: string
  expiresInMs: number
  user: UserSummary
}

export interface LoginInitiationResult {
  mfaRequired: boolean
  mfaToken: string | null
  tokens: LoginResult | null
}

export interface MfaSetupResult {
  secret: string
  qrCodeDataUri: string
}

export const authApi = {
  login: (payload: LoginPayload) =>
    api.post<ApiResponse<LoginInitiationResult>>('/auth/login', payload).then((res) => res.data.data),

  verifyMfaLogin: (mfaToken: string, code: string) =>
    api.post<ApiResponse<LoginResult>>('/auth/mfa/verify-login', { mfaToken, code }).then((res) => res.data.data),

  refresh: () =>
    api.post<ApiResponse<LoginResult>>('/auth/refresh').then((res) => res.data.data),

  logout: () => api.post<ApiResponse<null>>('/auth/logout').then((res) => res.data.data),

  me: () => api.get<ApiResponse<UserSummary>>('/auth/me').then((res) => res.data.data),

  setupMfa: () => api.post<ApiResponse<MfaSetupResult>>('/auth/mfa/setup').then((res) => res.data.data),

  enableMfa: (code: string) => api.post<ApiResponse<null>>('/auth/mfa/enable', { code }).then((res) => res.data.data),

  disableMfa: (code: string) => api.post<ApiResponse<null>>('/auth/mfa/disable', { code }).then((res) => res.data.data),
}
