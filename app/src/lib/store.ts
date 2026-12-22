import { useSyncExternalStore } from 'react'
import { demoSource } from './demo'
import { parseM3U, slug } from './m3u'
import type { Channel, Source } from './types'

interface Persisted {
  sources: Source[]
  favorites: string[]
  recents: string[]
  showDemo: boolean
}

const KEY = 'kestrel.v1'
const MAX_RECENTS = 12

function load(): Persisted {
  const empty: Persisted = { sources: [], favorites: [], recents: [], showDemo: true }
  try {
    const raw = localStorage.getItem(KEY)
    if (!raw) return empty
    return { ...empty, ...JSON.parse(raw) }
  } catch {
    return empty
  }
}

let state: Persisted = load()
let channelCache: Channel[] | null = null
const listeners = new Set<() => void>()

function set(next: Partial<Persisted>) {
  state = { ...state, ...next }
  if ('sources' in next || 'showDemo' in next) channelCache = null
  try { localStorage.setItem(KEY, JSON.stringify(state)) } catch { /* storage full or blocked */ }
  listeners.forEach((l) => l())
}

function subscribe(l: () => void) {
  listeners.add(l)
  return () => listeners.delete(l)
}

export function allSources(s: Persisted = state): Source[] {
  return s.showDemo ? [demoSource, ...s.sources] : s.sources
}

export function allChannels(): Channel[] {
  if (!channelCache) {
    channelCache = allSources()
      .flatMap((s) => s.channels)
      .sort((a, b) => a.number - b.number || a.name.localeCompare(b.name))
  }
  return channelCache
}

export function useStore() {
  return useSyncExternalStore(subscribe, () => state)
}

export function useChannels() {
  useStore()
  return allChannels()
}

export const actions = {
  toggleFavorite(id: string) {
    const has = state.favorites.includes(id)
    set({ favorites: has ? state.favorites.filter((f) => f !== id) : [id, ...state.favorites] })
  },
  markWatched(id: string) {
    set({ recents: [id, ...state.recents.filter((r) => r !== id)].slice(0, MAX_RECENTS) })
  },
  setShowDemo(showDemo: boolean) {
    set({ showDemo })
  },
  removeSource(id: string) {
    set({ sources: state.sources.filter((s) => s.id !== id) })
  },

  /** Adds a playlist from pasted text or a file. Returns the channel count. */
  addFromText(name: string, text: string, kind: 'file' | 'url' = 'file', url?: string): number {
    const id = `${slug(name)}-${Date.now().toString(36)}`
    const start = Math.max(0, ...allChannels().map((c) => c.number)) + 1
    const channels = parseM3U(text, id, url, start)
    if (!channels.length) throw new Error('No channels found. Is this an M3U playlist?')
    set({ sources: [...state.sources, { id, name, kind, url, channels, addedAt: Date.now() }] })
    return channels.length
  },

  async addFromUrl(name: string, url: string): Promise<number> {
    const res = await fetch(url)
    if (!res.ok) throw new Error(`The server answered ${res.status}.`)
    return actions.addFromText(name || new URL(url, location.href).hostname, await res.text(), 'url', res.url || url)
  },

  async refreshSource(id: string): Promise<number> {
    const src = state.sources.find((s) => s.id === id)
    if (!src?.url) throw new Error('This playlist has no address to refresh from.')
    const res = await fetch(src.url)
    if (!res.ok) throw new Error(`The server answered ${res.status}.`)
    const start = src.channels[0]?.number ?? 1
    const channels = parseM3U(await res.text(), id, src.url, start)
    set({ sources: state.sources.map((s) => (s.id === id ? { ...s, channels } : s)) })
    return channels.length
  },
}

export function groupsOf(channels: Channel[]): { name: string; count: number }[] {
  const m = new Map<string, number>()
  channels.forEach((c) => m.set(c.group, (m.get(c.group) ?? 0) + 1))
  return [...m].map(([name, count]) => ({ name, count })).sort((a, b) => a.name.localeCompare(b.name))
}

export function countriesOf(channels: Channel[]): { name: string; count: number }[] {
  const m = new Map<string, number>()
  channels.forEach((c) => c.country && m.set(c.country, (m.get(c.country) ?? 0) + 1))
  return [...m].map(([name, count]) => ({ name, count })).sort((a, b) => a.name.localeCompare(b.name))
}
