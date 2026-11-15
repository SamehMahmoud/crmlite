import { useEffect, useState } from 'react'
import { authModel } from '../models/authModel.js'

export function useAuthController(onLoginSuccess) {
  const [mode, setMode] = useState('login')
  const [showPassword, setShowPassword] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState(null)
  const isRegister = mode === 'register'

  useEffect(() => { authModel.clearLegacyTokenStorage() }, [])

  useEffect(() => {
    if (!message) return undefined
    const timeoutId = window.setTimeout(() => setMessage(null), 4000)
    return () => window.clearTimeout(timeoutId)
  }, [message])

  function switchMode(nextMode) {
    setMode(nextMode)
    setMessage(null)
  }

  function dismissMessage() { setMessage(null) }

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setMessage(null)
    const data = new FormData(event.currentTarget)
    try {
      if (isRegister) {
        await authModel.register({
          username: data.get('username'), email: data.get('email'),
          plainTextPassword: data.get('password'), firstName: data.get('firstName'),
          lastName: data.get('lastName'), phone: data.get('phone'),
        })
        setMode('login')
        setMessage({ type: 'success', text: 'Your account is ready. Sign in to get started.' })
      } else {
        await authModel.login({ usernameOrEmail: data.get('identity'), password: data.get('password') })
        await onLoginSuccess()
      }
    } catch (error) {
      setMessage({ type: 'error', text: error.message })
    } finally {
      setBusy(false)
    }
  }

  return { mode, isRegister, showPassword, setShowPassword, busy, message, submit, switchMode, dismissMessage }
}
