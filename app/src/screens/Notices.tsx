import { useEffect } from 'react'
import { markRead, useNotices } from '../lib/notices'

export function Notices() {
  const { list, isRead } = useNotices()
  // Show unread dots on this visit, then count them as read.
  useEffect(() => {
    if (!list.length) return
    const t = window.setTimeout(() => markRead(list.map((n) => n.id)), 1500)
    return () => window.clearTimeout(t)
  }, [list])

  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Notifications</p>
        <h1>News and updates</h1>
      </header>
      {list.length ? (
        <ol className="notices">
          {list.map((n) => (
            <li key={n.id} className={isRead(n.id) ? '' : 'unread'}>
              <time className="notice-date">{n.date}</time>
              <h2>{n.title}</h2>
              <p>{n.body}</p>
            </li>
          ))}
        </ol>
      ) : (
        <div className="empty">No notifications.</div>
      )}
    </div>
  )
}
