import { AlertCircle, CheckCircle2, X } from 'lucide-react'

export default function ToastViewport({ messages }) {
  const visibleMessages = messages.filter((message) => message?.text)
  if (!visibleMessages.length) return null

  return <div className="toast-viewport" aria-label="Notifications">
    {visibleMessages.map(({ id, type, text, dismiss }) => {
      const isError = type === 'error'
      const Icon = isError ? AlertCircle : CheckCircle2
      return <div key={id} className={`toast-message ${isError ? 'error' : 'success'}`} role={isError ? 'alert' : 'status'}>
        <Icon className="toast-icon" size={20} aria-hidden="true" />
        <p>{text}</p>
        <button type="button" aria-label="Dismiss notification" onClick={dismiss}><X size={17} /></button>
      </div>
    })}
  </div>
}
