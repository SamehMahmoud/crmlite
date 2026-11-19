import { apiRequest, setAccessToken, setRefreshToken } from './apiModel.js'

function clearLegacyTokenStorage() {
  try {
    localStorage.removeItem('crm_access_token')
    localStorage.removeItem('crm_refresh_token')
  } catch {
    // Auth cookies do not depend on browser storage being available.
  }
}

export const authModel = {
  clearLegacyTokenStorage,
  async login({ usernameOrEmail, password }) {
    const response = await apiRequest('/auth/login', { method: 'POST', payload: { usernameOrEmail, password } })
    setAccessToken(response.accessToken)
    setRefreshToken(response.refreshToken)
    return response
  },
  getDetails() {
    return apiRequest('/auth/details')
  },
  register(user) {
    return apiRequest('/users', { method: 'POST', payload: user })
  },
}
