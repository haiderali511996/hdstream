import { useEffect, useState, useSyncExternalStore } from 'react'

export interface Notice {
  id: string
  date: string
  title: string
  body: string
}

const READ_KEY = 'kestrel.noticesRead'
let read = new Set<string>(JSON.parse(localStorage.getItem(READ_KEY) ?? '[]'))
const listeners = new Set<() => void>()
let snapshot = 0

export function markRead(ids: string[]) {
  ids.forEach((id) => read.add(id))
  localStorage.setItem(READ_KEY, JSON.stringify([...read]))
  snapshot++
  listeners.forEach((l) => l())
}

let cache: Promise<Notice[]> | null = null
function fetchNotices(): Promise<Notice[]> {
  cache ??= fetch(`${import.meta.env.BASE_URL}notices.json`, { cache: 'no-cache' })
    .then((r) => (r.ok ? r.json() : []))
    .then((list: Notice[]) => list.sort((a, b) => b.date.localeCompare(a.date)))
    .catch(() => [])
  return cache
}

/** Announcements from public/notices.json, plus how many are unread. */
export function useNotices() {
  const [list, setList] = useState<Notice[]>([])
  useEffect(() => { fetchNotices().then(setList) }, [])
  useSyncExternalStore((l) => { listeners.add(l); return () => listeners.delete(l) }, () => snapshot)
  const unread = list.filter((n) => !read.has(n.id)).length
  return { list, unread, isRead: (id: string) => read.has(id) }
}
