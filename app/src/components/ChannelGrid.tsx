import { pad } from '../lib/color'
import { href } from '../lib/router'
import type { Channel } from '../lib/types'
import { ChannelMark } from './ChannelMark'

export function ChannelTile({ channel: c }: { channel: Channel }) {
  return (
    <a className="tile" href={href({ name: 'watch', id: c.id })}>
      <span className="tile-no">{pad(c.number)}</span>
      <ChannelMark channel={c} size={56} />
      <span className="tile-name">{c.name}</span>
      <span className="tile-band">{c.group}</span>
    </a>
  )
}

/** Channels as a wrapping grid of tiles. */
export function ChannelGrid({ channels, empty }: { channels: Channel[]; empty?: React.ReactNode }) {
  if (!channels.length) return <div className="empty">{empty ?? 'No channels here.'}</div>
  return (
    <div className="grid">
      {channels.map((c) => <ChannelTile key={c.id} channel={c} />)}
    </div>
  )
}

/** Channels as one sideways-scrolling row. */
export function ChannelRail({ title, channels }: { title: string; channels: Channel[] }) {
  if (!channels.length) return null
  return (
    <section className="block">
      <h2 className="block-title">{title}</h2>
      <div className="dial">
        {channels.map((c) => <ChannelTile key={c.id} channel={c} />)}
      </div>
    </section>
  )
}
