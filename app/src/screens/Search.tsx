import { useEffect, useRef } from 'react'
import { ChannelList } from '../components/ChannelList'
import { go } from '../lib/router'
import { useChannels } from '../lib/store'

export function Search({ q }: { q: string }) {
  const channels = useChannels()
  const input = useRef<HTMLInputElement>(null)
  useEffect(() => { input.current?.focus() }, [])

  const needle = q.trim().toLowerCase()
  const asNumber = /^\d+$/.test(needle) ? parseInt(needle, 10) : NaN
  const results = needle
    ? channels.filter(
        (c) =>
          c.number === asNumber ||
          c.name.toLowerCase().includes(needle) ||
          c.group.toLowerCase().includes(needle) ||
          c.country.toLowerCase().includes(needle),
      )
    : []

  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Search</p>
        <input
          ref={input}
          className="search-input"
          type="search"
          placeholder="Channel, band, region or number"
          value={q}
          onChange={(e) => go({ name: 'search', q: e.target.value }, true)}
          aria-label="Search channels"
        />
      </header>
      {needle ? (
        <ChannelList channels={results} empty={<>Nothing matches “{q}”.</>} />
      ) : (
        <div className="empty">Type to search {channels.length} channels. Press <kbd>/</kbd> anywhere to jump here.</div>
      )}
    </div>
  )
}
