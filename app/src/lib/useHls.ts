import Hls, { type Level } from 'hls.js'
import { useCallback, useEffect, useRef, useState, type RefObject } from 'react'

export type PlayState = 'loading' | 'playing' | 'paused' | 'error'

export interface QualityLevel {
  index: number
  label: string
}

function label(l: Level): string {
  if (l.height) return `${l.height}p`
  if (l.bitrate) return `${Math.round(l.bitrate / 1000)} kbps`
  return 'Stream'
}

/**
 * Attaches an HLS stream to a <video>. Uses hls.js where it is supported and
 * the browser's own HLS playback otherwise (Safari, iOS).
 */
export function useHls(videoRef: RefObject<HTMLVideoElement | null>, url: string | undefined) {
  const hlsRef = useRef<Hls | null>(null)
  const [state, setState] = useState<PlayState>('loading')
  const [error, setError] = useState<string | null>(null)
  const [levels, setLevels] = useState<QualityLevel[]>([])
  const [level, setLevelState] = useState(-1)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const video = videoRef.current
    if (!video || !url) return
    setState('loading')
    setError(null)
    setLevels([])
    setLevelState(-1)

    const fail = (msg: string) => {
      setError(msg)
      setState('error')
    }
    const onPlaying = () => setState('playing')
    const onPause = () => setState((s) => (s === 'error' ? s : 'paused'))
    const onWaiting = () => setState((s) => (s === 'error' ? s : 'loading'))
    video.addEventListener('playing', onPlaying)
    video.addEventListener('pause', onPause)
    video.addEventListener('waiting', onWaiting)

    const tryPlay = () => video.play().catch(() => {
      // Autoplay with sound is often blocked; retry muted so the picture shows.
      video.muted = true
      video.play().catch(() => setState('paused'))
    })

    let hls: Hls | null = null
    if (Hls.isSupported()) {
      hls = new Hls({ enableWorker: true, lowLatencyMode: true, backBufferLength: 30 })
      hlsRef.current = hls
      hls.on(Hls.Events.MANIFEST_PARSED, (_e, data) => {
        setLevels(data.levels.map((l, index) => ({ index, label: label(l) })).sort((a, b) => b.index - a.index))
        tryPlay()
      })
      hls.on(Hls.Events.ERROR, (_e, data) => {
        if (!data.fatal) return
        if (data.type === Hls.ErrorTypes.MEDIA_ERROR) {
          hls?.recoverMediaError()
          return
        }
        const code = data.response?.code
        fail(
          data.type === Hls.ErrorTypes.NETWORK_ERROR
            ? code
              ? `The stream server answered ${code}.`
              : 'The stream could not be reached. It may be offline or block playback from browsers.'
            : 'This stream could not be played.',
        )
      })
      hls.loadSource(url)
      hls.attachMedia(video)
    } else if (video.canPlayType('application/vnd.apple.mpegurl')) {
      video.src = url
      video.addEventListener('loadedmetadata', tryPlay, { once: true })
      video.addEventListener('error', () => fail('This stream could not be played.'), { once: true })
    } else {
      fail('This browser cannot play HLS streams.')
    }

    return () => {
      video.removeEventListener('playing', onPlaying)
      video.removeEventListener('pause', onPause)
      video.removeEventListener('waiting', onWaiting)
      hls?.destroy()
      hlsRef.current = null
      video.removeAttribute('src')
      video.load()
    }
  }, [videoRef, url, attempt])

  const setLevel = useCallback((i: number) => {
    if (hlsRef.current) hlsRef.current.currentLevel = i
    setLevelState(i)
  }, [])

  const retry = useCallback(() => setAttempt((a) => a + 1), [])

  return { state, error, levels, level, setLevel, retry }
}
