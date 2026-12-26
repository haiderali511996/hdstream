import { useRef, useState } from 'react'
import { actions, useStore } from '../lib/store'

type Mode = 'url' | 'file' | 'paste'

export function Sources() {
  const { sources, showDemo } = useStore()
  const [mode, setMode] = useState<Mode>('url')
  const [name, setName] = useState('')
  const [url, setUrl] = useState('')
  const [text, setText] = useState('')
  const [busy, setBusy] = useState(false)
  const [msg, setMsg] = useState<{ ok: boolean; text: string } | null>(null)
  const fileRef = useRef<HTMLInputElement>(null)

  async function run(fn: () => Promise<number> | number, done: (n: number) => string) {
    setBusy(true)
    setMsg(null)
    try {
      const n = await fn()
      setMsg({ ok: true, text: done(n) })
      return true
    } catch (e) {
      const text = e instanceof TypeError
        ? 'Could not fetch that address. The server may be down or may not allow browser requests (CORS).'
        : (e as Error).message
      setMsg({ ok: false, text })
      return false
    } finally {
      setBusy(false)
    }
  }

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    let ok = false
    if (mode === 'url') {
      ok = await run(() => actions.addFromUrl(name.trim(), url.trim()), (n) => `Added ${n} channels.`)
    } else if (mode === 'paste') {
      ok = await run(() => actions.addFromText(name.trim() || 'Pasted playlist', text), (n) => `Added ${n} channels.`)
    } else {
      const file = fileRef.current?.files?.[0]
      if (!file) return setMsg({ ok: false, text: 'Choose a .m3u or .m3u8 file first.' })
      const body = await file.text()
      ok = await run(() => actions.addFromText(name.trim() || file.name.replace(/\.m3u8?$/i, ''), body), (n) => `Added ${n} channels.`)
    }
    if (ok) {
      setName('')
      setUrl('')
      setText('')
      if (fileRef.current) fileRef.current.value = ''
    }
  }

  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Playlists</p>
        <h1>Where your channels come from</h1>
        <p className="muted narrow">
          Add M3U playlists for streams you own or have the right to watch. Everything is kept in this browser only.
        </p>
      </header>

      <section className="block">
        <ul className="sources">
          <li className="source">
            <div>
              <strong>Kestrel demo channels</strong>
              <span className="muted"> · 6 test signals, built in</span>
            </div>
            <label className="switch">
              <input type="checkbox" checked={showDemo} onChange={(e) => actions.setShowDemo(e.target.checked)} />
              <span>{showDemo ? 'Shown' : 'Hidden'}</span>
            </label>
          </li>
          {sources.map((s) => (
            <li key={s.id} className="source">
              <div>
                <strong>{s.name}</strong>
                <span className="muted"> · {s.channels.length} channels · {s.kind === 'url' ? 'from address' : 'from file'}</span>
              </div>
              <div className="source-actions">
                {s.url && (
                  <button className="btn small ghost" disabled={busy} onClick={() => run(() => actions.refreshSource(s.id), (n) => `Refreshed: ${n} channels.`)}>
                    Refresh
                  </button>
                )}
                <button className="btn small ghost danger" onClick={() => confirm(`Remove “${s.name}”?`) && actions.removeSource(s.id)}>
                  Remove
                </button>
              </div>
            </li>
          ))}
        </ul>
      </section>

      <section className="block">
        <h2 className="block-title">Add a playlist</h2>
        <form className="importer" onSubmit={submit}>
          <div className="seg" role="tablist">
            {(['url', 'file', 'paste'] as Mode[]).map((m) => (
              <button type="button" key={m} role="tab" aria-selected={mode === m} className={mode === m ? 'on' : ''} onClick={() => setMode(m)}>
                {m === 'url' ? 'Address' : m === 'file' ? 'File' : 'Paste'}
              </button>
            ))}
          </div>
          <label className="field">
            <span>Name</span>
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder="My channels" />
          </label>
          {mode === 'url' && (
            <label className="field">
              <span>Playlist address</span>
              <input required type="url" value={url} onChange={(e) => setUrl(e.target.value)} placeholder="https://example.com/playlist.m3u" />
            </label>
          )}
          {mode === 'file' && (
            <label className="field">
              <span>Playlist file</span>
              <input ref={fileRef} type="file" accept=".m3u,.m3u8,audio/x-mpegurl,application/vnd.apple.mpegurl" />
            </label>
          )}
          {mode === 'paste' && (
            <label className="field">
              <span>Playlist text</span>
              <textarea required rows={6} value={text} onChange={(e) => setText(e.target.value)} placeholder={'#EXTM3U\n#EXTINF:-1 group-title="News",My Channel\nhttps://example.com/live.m3u8'} />
            </label>
          )}
          <div className="importer-foot">
            <button className="btn" disabled={busy}>{busy ? 'Adding…' : 'Add playlist'}</button>
            {msg && <span className={msg.ok ? 'ok' : 'bad'} role="status">{msg.text}</span>}
          </div>
          <p className="muted small">
            Try it with the sample at <code>{location.origin}/samples/kestrel-demo.m3u</code>
          </p>
        </form>
      </section>
    </div>
  )
}
