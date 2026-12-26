import { useEffect, useState } from 'react'

declare const __APP_VERSION__: string
export const APP_VERSION = __APP_VERSION__

const CHECK_EVERY_MS = 30 * 60 * 1000

/**
 * Each build writes version.json next to the app. When the deployed copy is
 * newer than the one running in this tab, the app offers to reload.
 */
export function useUpdateAvailable(): string | null {
  const [latest, setLatest] = useState<string | null>(null)
  useEffect(() => {
    const check = () =>
      fetch(`${import.meta.env.BASE_URL}version.json`, { cache: 'no-store' })
        .then((r) => (r.ok ? r.json() : null))
        .then((v: { version?: string } | null) => {
          if (v?.version && v.version !== APP_VERSION) setLatest(v.version)
        })
        .catch(() => {})
    check()
    const t = window.setInterval(check, CHECK_EVERY_MS)
    return () => window.clearInterval(t)
  }, [])
  return latest
}
