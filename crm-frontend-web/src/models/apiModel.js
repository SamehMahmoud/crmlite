const API_URL = (import.meta.env.VITE_API_URL || 'http://api.crmlite.test:8080/api/v1').replace(/\/$/, '')
const ACCESS_TOKEN_KEY = 'crm_access_token'
const REFRESH_TOKEN_KEY = 'crm_refresh_token'
let refreshInFlight

function getErrorMessage(body, fallback) {
  const messages = Array.isArray(body?.messages)
    ? body.messages.filter((message) => typeof message === 'string' && message.trim())
    : []
  if (messages.length) return messages.join('\n')
  return body?.message || body?.error || fallback
}

export function setAccessToken(token) {
  if (token) sessionStorage.setItem(ACCESS_TOKEN_KEY, token)
  else sessionStorage.removeItem(ACCESS_TOKEN_KEY)
}

export function setRefreshToken(token) {
  if (token) sessionStorage.setItem(REFRESH_TOKEN_KEY, token)
  else sessionStorage.removeItem(REFRESH_TOKEN_KEY)
}

function getAccessToken() {
  return sessionStorage.getItem(ACCESS_TOKEN_KEY)
}

function getRefreshToken() {
  return sessionStorage.getItem(REFRESH_TOKEN_KEY)
}

export function hasStoredSession() {
  return Boolean(getAccessToken() && getRefreshToken())
}

function isTokenExempt(path) {
  return path === '/auth/login' || path === '/users' || path === '/auth/csrf'
}

function getJwtExpiration(token) {
  const parts = token?.split('.')
  if (parts?.length !== 3) throw new Error('Invalid authentication token.')
  const payload = parts[1].replace(/-/g, '+').replace(/_/g, '/')
  const claims = JSON.parse(atob(payload.padEnd(Math.ceil(payload.length / 4) * 4, '=')))
  if (typeof claims.exp !== 'number' || !Number.isFinite(claims.exp)) throw new Error('Authentication token has no valid expiration.')
  return claims.exp
}

function isExpired(token) {
  return getJwtExpiration(token) <= Date.now() / 1000
}

function expireSession() {
  setAccessToken(null)
  setRefreshToken(null)
  window.dispatchEvent(new Event('crm:session-expired'))
}

async function getCsrfHeaders() {
  const csrfResponse = await fetch(`${API_URL}/auth/csrf`, { credentials: 'include' })
  if (!csrfResponse.ok) {
    const body = await csrfResponse.json().catch(() => null)
    throw new Error(getErrorMessage(body, 'Could not establish a secure session. Please try again.'))
  }
  const csrfData = await csrfResponse.json()
  return { [csrfData.headerName]: csrfData.token }
}

async function refreshAccessToken() {
  if (refreshInFlight) return refreshInFlight
  refreshInFlight = (async () => {
    const refreshToken = getRefreshToken()
    if (!refreshToken) {
      expireSession()
      throw new Error('Your session has expired. Please sign in again.')
    }
    try {
      if (isExpired(refreshToken)) {
        expireSession()
        throw new Error('Your session has expired. Please sign in again.')
      }
      const headers = await getCsrfHeaders()
      headers['Content-Type'] = 'application/json'
      const response = await fetch(`${API_URL}/auth/refresh`, {
        method: 'POST', credentials: 'include', headers,
        body: JSON.stringify({ token: refreshToken }),
      })
      const body = await response.json().catch(() => null)
      if (!response.ok) {
        expireSession()
        throw new Error(getErrorMessage(body, 'Your session has expired. Please sign in again.'))
      }
      if (!body?.accessToken || !body?.refreshToken) {
        expireSession()
        throw new Error('The server returned an invalid session. Please sign in again.')
      }
      try {
        if (isExpired(body.accessToken) || isExpired(body.refreshToken)) throw new Error('The server returned an expired session.')
      } catch (error) {
        expireSession()
        throw error
      }
      setAccessToken(body.accessToken)
      setRefreshToken(body.refreshToken)
      return body.accessToken
    } finally {
      refreshInFlight = null
    }
  })()
  return refreshInFlight
}

export async function apiRequest(path, { method = 'GET', payload, contentType = 'application/json' } = {}) {
  let accessToken = getAccessToken()
  if (!isTokenExempt(path)) {
    const refreshToken = getRefreshToken()
    if (!accessToken || !refreshToken) {
      expireSession()
      throw new Error('Your session has expired. Please sign in again.')
    }
    let accessTokenExpired
    try {
      if (isExpired(refreshToken)) throw new Error('Your session has expired. Please sign in again.')
      accessTokenExpired = isExpired(accessToken)
    } catch (error) {
      expireSession()
      throw error
    }
    if (accessTokenExpired) accessToken = await refreshAccessToken()
  }

  let response
  try {
    const headers = {}
    const requiresCsrf = !['GET', 'HEAD', 'OPTIONS'].includes(method.toUpperCase())
    if (requiresCsrf) {
      Object.assign(headers, await getCsrfHeaders())
    }
    if (payload !== undefined) headers['Content-Type'] = contentType
    if (!isTokenExempt(path)) {
      accessToken = getAccessToken()
      if (accessToken) headers.Authorization = `Bearer ${accessToken}`
    }
    response = await fetch(`${API_URL}${path}`, {
      method, credentials: 'include', headers,
      ...(payload === undefined ? {} : { body: JSON.stringify(payload) }),
    })
  } catch (error) {
    if (error instanceof Error && !(error instanceof TypeError)) throw error
    throw new Error('Can’t reach the CRM server. Check that the API is running.')
  }

  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(getErrorMessage(body, response.status === 401
      ? 'That email or password doesn’t look right.'
      : 'We couldn’t complete your request. Please try again.'))
  }
  return response.json().catch(() => ({}))
}
