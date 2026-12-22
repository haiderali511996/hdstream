import { useEffect, useRef } from 'react'
import { bannerScript, scriptTag } from '../lib/ads'

/** A banner placement. Renders nothing when no banner zone is set up. */
export function AdSlot({ label = 'Advertisement' }: { label?: string }) {
  const box = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const el = box.current
    if (!el || !bannerScript) return
    el.replaceChildren(scriptTag(bannerScript))
    return () => el.replaceChildren()
  }, [])

  if (!bannerScript) {
    return import.meta.env.DEV ? (
      <div className="ad-slot ad-placeholder">{label} slot · set VITE_ADMAVEN_BANNER_SCRIPT to fill it</div>
    ) : null
  }
  return (
    <aside className="ad-slot" aria-label={label}>
      <span className="ad-label">{label}</span>
      <div ref={box} />
    </aside>
  )
}
