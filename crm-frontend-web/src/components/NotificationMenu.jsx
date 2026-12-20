import { useCallback, useEffect, useRef, useState } from 'react'
import { Bell, Check, RefreshCw } from 'lucide-react'
import { notificationModel } from '../models/notificationModel.js'

const PAGE_SIZE = 12

function formatNotificationTime(value) {
  if (!value) return 'Recently'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return 'Recently'
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date)
}

function parseNotificationEvent(event) {
  const data = event.split(/\r\n|\r|\n/)
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).replace(/^ /, ''))
    .join('\n')
  if (!data || data === 'subscribed') return null
  try {
    const notification = JSON.parse(data)
    return notification && typeof notification.id === 'string' ? notification : null
  } catch {
    return null
  }
}

async function readNotificationStream(response, signal, onNotification) {
  if (!response.body) throw new Error('The notification stream has no response body.')
  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  const dispatchEvents = () => {
    const events = buffer.split(/\r\n\r\n|\n\n|\r\r/)
    buffer = events.pop() || ''
    events.forEach((event) => {
      const notification = parseNotificationEvent(event)
      if (notification) onNotification(notification)
    })
  }

  try {
    while (!signal.aborted) {
      const { value, done } = await reader.read()
      if (done) {
        buffer += decoder.decode()
        if (buffer.trim()) {
          const notification = parseNotificationEvent(buffer)
          if (notification) onNotification(notification)
        }
        return
      }
      buffer += decoder.decode(value, { stream: true })
      dispatchEvents()
    }
  } finally {
    reader.releaseLock()
  }
}

function waitBeforeReconnect(delay, signal) {
  return new Promise((resolve) => {
    if (signal.aborted) {
      resolve(false)
      return
    }
    const timeout = setTimeout(() => {
      signal.removeEventListener('abort', abort)
      resolve(true)
    }, delay)
    function abort() {
      clearTimeout(timeout)
      resolve(false)
    }
    signal.addEventListener('abort', abort, { once: true })
  })
}

export default function NotificationMenu({ organizationId }) {
  const [open, setOpen] = useState(false)
  const [notifications, setNotifications] = useState([])
  const [page, setPage] = useState(0)
  const [hasMore, setHasMore] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [actionError, setActionError] = useState(null)
  const [markingIds, setMarkingIds] = useState(() => new Set())
  const rootRef = useRef(null)
  const requestId = useRef(0)
  const liveNotifications = useRef(new Map())
  const readNotificationIds = useRef(new Set())

  const loadPage = useCallback(async (nextPage = 0, append = false) => {
    if (!organizationId) return
    const currentRequest = ++requestId.current
    setLoading(true)
    setError(null)
    setActionError(null)
    try {
      const result = await notificationModel.getNotifications(organizationId, nextPage, PAGE_SIZE)
      if (currentRequest !== requestId.current) return
      if (!Array.isArray(result)) throw new Error('The server returned an invalid notifications list.')
      setNotifications((current) => {
        if (append) {
          return [...current, ...result.filter(({ id }) => !current.some((notification) => notification.id === id))]
        }

        const merged = new Map()
        for (const notification of [...result, ...liveNotifications.current.values()]) {
          const previous = merged.get(notification.id)
          merged.set(notification.id, {
            ...previous,
            ...notification,
            read: Boolean(previous?.read || notification.read || readNotificationIds.current.has(notification.id)),
          })
        }
        return [...merged.values()].sort((left, right) => Date.parse(right.createdAt) - Date.parse(left.createdAt))
      })
      setPage(nextPage)
      setHasMore(result.length === PAGE_SIZE)
    } catch (loadError) {
      if (currentRequest === requestId.current) {
        setError(loadError.message || 'Could not load notifications.')
      }
    } finally {
      if (currentRequest === requestId.current) setLoading(false)
    }
  }, [organizationId])

  const markAsRead = useCallback(async (notification) => {
    const notificationId = notification.id
    if (!organizationId || markingIds.has(notificationId)) return
    setMarkingIds((current) => new Set(current).add(notificationId))
    setActionError(null)
    try {
      await notificationModel.markAsRead(organizationId, notificationId)
      readNotificationIds.current.add(notificationId)
      const liveNotification = liveNotifications.current.get(notificationId)
      if (liveNotification) liveNotifications.current.set(notificationId, { ...liveNotification, read: true })
      setNotifications((current) => current.map((notification) => notification.id === notificationId
        ? { ...notification, read: true }
        : notification))
    } catch (markError) {
      setActionError(markError.message || 'Could not mark this notification as read.')
    } finally {
      setMarkingIds((current) => {
        const next = new Set(current)
        next.delete(notificationId)
        return next
      })
    }
  }, [organizationId, markingIds])

  useEffect(() => {
    setOpen(false)
    setNotifications([])
    setPage(0)
    setHasMore(false)
    setError(null)
    setActionError(null)
    setMarkingIds(new Set())
    liveNotifications.current.clear()
    readNotificationIds.current.clear()
    if (!organizationId) return undefined
    void loadPage(0)
    return () => { requestId.current += 1 }
  }, [organizationId, loadPage])

  useEffect(() => {
    if (!organizationId) return undefined
    const controller = new AbortController()
    let retryDelay = 1000

    async function connect() {
      while (!controller.signal.aborted) {
        try {
          const connectedAt = Date.now()
          const response = await notificationModel.openStream(organizationId, { signal: controller.signal })
          await readNotificationStream(response, controller.signal, (notification) => {
            if (controller.signal.aborted) return
            const id = notification.id
            const previousLive = liveNotifications.current.get(id)
            const incoming = {
              ...notification,
              read: Boolean(notification.read || previousLive?.read || readNotificationIds.current.has(id)),
            }
            liveNotifications.current.set(id, incoming)
            setNotifications((current) => {
              const previous = current.find((item) => item.id === id)
              const updated = { ...incoming, read: Boolean(incoming.read || previous?.read) }
              return previous
                ? current.map((item) => item.id === id ? updated : item)
                : [updated, ...current]
            })
          })
          if (Date.now() - connectedAt > 30_000) retryDelay = 1000
        } catch {
          if (controller.signal.aborted) return
        }

        if (!(await waitBeforeReconnect(retryDelay, controller.signal))) return
        retryDelay = Math.min(retryDelay * 2, 30_000)
      }
    }

    void connect()
    return () => controller.abort()
  }, [organizationId])

  useEffect(() => {
    if (!open) return undefined
    function closeOnOutsideClick(event) {
      if (!rootRef.current?.contains(event.target)) setOpen(false)
    }
    function closeOnEscape(event) {
      if (event.key === 'Escape') setOpen(false)
    }
    document.addEventListener('pointerdown', closeOnOutsideClick)
    document.addEventListener('keydown', closeOnEscape)
    return () => {
      document.removeEventListener('pointerdown', closeOnOutsideClick)
      document.removeEventListener('keydown', closeOnEscape)
    }
  }, [open])

  const unreadCount = notifications.filter((notification) => !notification.read).length

  return <div className="notification-menu" ref={rootRef}>
    <button
      className="icon-button notification-button"
      type="button"
      aria-label={`Notifications${unreadCount ? ', unread items available' : ''}`}
      aria-haspopup="dialog"
      aria-expanded={open}
      aria-controls="notifications-popover"
      onClick={() => setOpen((current) => !current)}
    >
      <Bell size={19} />
      {unreadCount > 0 && <span className="notification-dot" aria-hidden="true" />}
    </button>

    {open && <section className="notifications-popover" id="notifications-popover" role="dialog" aria-label="Notifications">
      <header className="notifications-header">
        <div><h2>Notifications</h2><p>{unreadCount ? 'Unread notifications' : 'Your latest updates'}</p></div>
        <button className="notifications-refresh" type="button" aria-label="Refresh notifications" disabled={loading} onClick={() => loadPage(0)}>
          <RefreshCw size={15} className={loading ? 'spinning' : ''} />
        </button>
      </header>

      <div className="notifications-content" aria-live="polite">
        {loading && !notifications.length && <div className="notifications-message" role="status">Loading notifications…</div>}
        {error && <div className="notifications-error" role="alert"><span>{error}</span><button type="button" onClick={() => loadPage(0)}>Retry</button></div>}
        {actionError && <div className="notifications-error" role="alert">{actionError}</div>}
        {!loading && !error && !notifications.length && <div className="notifications-message"><Bell size={21} /><strong>You’re all caught up</strong><span>New notifications will appear here.</span></div>}
        {notifications.length > 0 && <ul className="notifications-list">
          {notifications.map((notification) => <li className={`notification-item${notification.read ? '' : ' unread'}`} key={notification.id}>
            <span className="notification-item-marker" aria-hidden="true" />
            <div className="notification-item-copy">
              <strong>{notification.title || 'Notification'}</strong>
              {notification.body && <p>{notification.body}</p>}
              <time dateTime={notification.createdAt}>{formatNotificationTime(notification.createdAt)}</time>
              {!notification.read && <button
                className="notification-mark-read"
                type="button"
                disabled={markingIds.has(notification.id)}
                onClick={() => markAsRead(notification)}
              >
                <Check size={13} />
                {markingIds.has(notification.id) ? 'Marking…' : 'Mark as read'}
              </button>}
            </div>
          </li>)}
        </ul>}
      </div>

      {hasMore && <footer className="notifications-footer">
        <button type="button" disabled={loading} onClick={() => loadPage(page + 1, true)}>{loading ? 'Loading…' : 'Load more'}</button>
      </footer>}
    </section>}
  </div>
}
