import { useRef } from 'react'
import { useHls } from '../lib/useHls'

/** Small muted live picture for the home screen. */
export function Preview({ url }: { url: string }) {
  const ref = useRef<HTMLVideoElement>(null)
  const { state } = useHls(ref, url)
  return (
    <div className={`preview ${state}`}>
      <video ref={ref} muted playsInline loop />
      {state === 'error' && <span className="preview-note">No signal</span>}
    </div>
  )
}
