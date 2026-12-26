import { useCallback, useEffect, useRef, useState } from 'react'
import { ChannelMark } from '../components/ChannelMark'
import { pad } from '../lib/color'
import { go, href } from '../lib/router'
import { actions, useChannels, useStore } from '../lib/store'
import { useHls } from '../lib/useHls'

const IDLE_MS = 3000
const MUTE_KEY = 'kestrel.muted'
const canPip = typeof document !== 'undefined' && 'pictureInPictureEnabled' in document && document.pictureInPictureEnabled

export function Watch({ id }: { id: string }) {
  const channels = useChannels()
  const { favorites } = useStore()
  const index = channels.findIndex((c) => c.id === id)
  const channel = channels[index]

  const stage = useRef<HTMLDivElement>(null)
  const box = useRef<HTMLDivElement>(null)
  const currentRow = useRef<HTMLAnchorElement>(null)
  const video = useRef<HTMLVideoElement>(null)
  const { state, error, levels, level, setLevel, retry } = useHls(video, channel?.url)

  const [chrome, setChrome] = useState(true)
  const [dial, setDial] = useState(false)
  const [muted, setMuted] = useState(() => localStorage.getItem(MUTE_KEY) === '1')
  const [pip, setPip] = useState(false)
  const [entry, setEntry] = useState('')
  const idle = useRef<number | undefined>(undefined)

  useEffect(() => {
    if (channel) actions.markWatched(channel.id)
  }, [channel])

  useEffect(() => {
    currentRow.current?.scrollIntoView({ block: 'nearest' })
  }, [id, dial])

  const wake = useCallback(() => {
    setChrome(true)
    window.clearTimeout(idle.current)
    idle.current = window.setTimeout(() => setChrome(false), IDLE_MS)
  }, [])
  useEffect(() => {
    wake()
    return () => window.clearTimeout(idle.current)
  }, [wake, id])

  const step = useCallback(
    (d: number) => {
      if (!channels.length) return
      const next = channels[(index + d + channels.length) % channels.length]
      go({ name: 'watch', id: next.id }, true)
    },
    [channels, index],
  )

  // Typed channel numbers tune after a short pause, like a remote.
  useEffect(() => {
    if (!entry) return
    const t = window.setTimeout(() => {
      const n = parseInt(entry, 10)
      const hit = channels.find((c) => c.number === n)
      if (hit) go({ name: 'watch', id: hit.id }, true)
      setEntry('')
    }, 1200)
    return () => window.clearTimeout(t)
  }, [entry, channels])

  const fullscreen = useCallback(() => {
    if (document.fullscreenElement) document.exitFullscreen()
    else box.current?.requestFullscreen?.()
  }, [])

  const toggleMute = useCallback(() => {
    const v = video.current
    if (!v) return
    v.muted = !v.muted
    setMuted(v.muted)
    localStorage.setItem(MUTE_KEY, v.muted ? '1' : '0')
  }, [])

  const togglePip = useCallback(async () => {
    const v = video.current
    if (!v || !canPip) return
    try {
      if (document.pictureInPictureElement) await document.exitPictureInPicture()
      else await v.requestPictureInPicture()
    } catch { /* not allowed for this stream */ }
  }, [])

  // Apply the saved sound choice before each channel starts, and track PiP.
  useEffect(() => {
    const v = video.current
    if (!v) return
    v.muted = localStorage.getItem(MUTE_KEY) === '1'
    const on = () => setPip(true)
    const off = () => setPip(false)
    v.addEventListener('enterpictureinpicture', on)
    v.addEventListener('leavepictureinpicture', off)
    return () => {
      v.removeEventListener('enterpictureinpicture', on)
      v.removeEventListener('leavepictureinpicture', off)
    }
  }, [id])

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if ((e.target as HTMLElement).closest('input, textarea, select')) return
      wake()
      if (/^\d$/.test(e.key)) return setEntry((s) => (s + e.key).slice(-4))
      switch (e.key) {
        case 'ArrowUp': case 'PageUp': e.preventDefault(); step(-1); break
        case 'ArrowDown': case 'PageDown': e.preventDefault(); step(1); break
        case 'f': case 'F': fullscreen(); break
        case 'm': case 'M': toggleMute(); break
        case 'l': case 'L': setDial((d) => !d); break
        case 'p': case 'P': togglePip(); break
        case ' ': {
          e.preventDefault()
          const v = video.current
          if (v) v.paused ? v.play() : v.pause()
          break
        }
        case 'Escape': if (!document.fullscreenElement) go({ name: 'home' }); break
      }
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [step, fullscreen, toggleMute, togglePip, wake])

  useEffect(() => {
    const v = video.current
    if (v) setMuted(v.muted)
  }, [state])

  if (!channel) {
    return (
      <div className="screen">
        <div className="empty">
          That channel isn’t on your dial any more. <a href={href({ name: 'guide' })}>Open the guide</a>
        </div>
      </div>
    )
  }

  const fav = favorites.includes(channel.id)

  return (
    <div ref={stage} className={`stage ${chrome || dial ? 'awake' : 'asleep'} ${dial ? 'drawer-open' : ''}`} onMouseMove={wake} onTouchStart={wake}>
      <div ref={box} className="screenbox">
      <video
        ref={video}
        className="stage-video"
        playsInline
        loop
        onClick={() => {
          const v = video.current
          if (v) v.paused ? v.play() : v.pause()
        }}
      />

      {state === 'loading' && <div className="tuning" aria-live="polite"><span />Tuning</div>}

      {state === 'error' && (
        <div className="nosignal" role="alert">
          <p className="eyebrow">No signal</p>
          <p>{error}</p>
          <div className="hero-actions">
            <button className="btn" onClick={retry}>Try again</button>
            <button className="btn ghost" onClick={() => step(1)}>Next channel</button>
          </div>
        </div>
      )}

      {entry && <div className="entry" aria-live="assertive">{entry.padStart(3, '-')}</div>}

      <header className="osd-top">
        <a className="osd-back" href={href({ name: 'home' })} aria-label="Back">←</a>
        <div className="osd-id">
          <span className="osd-no">{pad(channel.number)}</span>
          <div>
            <div className="osd-name">{channel.name}</div>
            <div className="osd-meta">{[channel.group, channel.country].filter(Boolean).join(' · ')}</div>
          </div>
        </div>
        {state === 'playing' && <span className="live-tag">Live</span>}
      </header>

      <footer className="osd-bar">
        <div className="osd-group wide-only">
          <button onClick={() => step(-1)} aria-label="Previous channel" title="Previous (↑)">▲</button>
          <button onClick={() => step(1)} aria-label="Next channel" title="Next (↓)">▼</button>
        </div>
        <div className="osd-group">
          <button className={`wide-only ${fav ? 'on' : ''}`} onClick={() => actions.toggleFavorite(channel.id)} aria-pressed={fav} title="Favourite">
            {fav ? '★' : '☆'}
          </button>
          {levels.length > 1 && (
            <select value={level} onChange={(e) => setLevel(Number(e.target.value))} aria-label="Quality">
              <option value={-1}>Auto</option>
              {levels.map((l) => <option key={l.index} value={l.index}>{l.label}</option>)}
            </select>
          )}
          <button onClick={toggleMute} title="Mute (M)">{muted ? 'Sound off' : 'Sound on'}</button>
          <button className={`wide-only ${dial ? 'on' : ''}`} onClick={() => setDial((d) => !d)} title="Channel list (L)">List</button>
          {canPip && (
            <button className={pip ? 'on' : ''} onClick={togglePip} title="Picture in picture (P)">Mini player</button>
          )}
          <button onClick={fullscreen} title="Full screen (F)">Full screen</button>
        </div>
      </footer>
      </div>

      <aside className={`dial-drawer ${dial ? 'open' : ''}`}>
        <div className="now">
          <span className="osd-no">{pad(channel.number)}</span>
          <div className="now-text">
            <div className="osd-name">{channel.name}</div>
            <div className="osd-meta">{[channel.group, channel.country].filter(Boolean).join(' · ')}</div>
          </div>
          <button className={`star ${fav ? 'on' : ''}`} onClick={() => actions.toggleFavorite(channel.id)} aria-pressed={fav} aria-label="Favourite">
            {fav ? '★' : '☆'}
          </button>
        </div>
        <p className="eyebrow">Channels</p>
        <ol>
          {channels.map((c) => (
            <li key={c.id}>
              <a
                href={href({ name: 'watch', id: c.id })}
                ref={c.id === channel.id ? currentRow : undefined}
                className={c.id === channel.id ? 'current' : ''}
                onClick={(e) => { e.preventDefault(); go({ name: 'watch', id: c.id }, true) }}
              >
                <span className="row-no">{pad(c.number)}</span>
                <ChannelMark channel={c} size={28} />
                <span>{c.name}</span>
              </a>
            </li>
          ))}
        </ol>
      </aside>
    </div>
  )
}
