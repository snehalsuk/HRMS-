let accessToken: string | null = null
let onUnauthorized: (() => void) | null = null

export const tokenStore = {
  getAccessToken: () => accessToken,
  setAccessToken: (token: string | null) => {
    accessToken = token
  },
  registerUnauthorizedHandler: (handler: () => void) => {
    onUnauthorized = handler
  },
  notifyUnauthorized: () => {
    onUnauthorized?.()
  },
}
