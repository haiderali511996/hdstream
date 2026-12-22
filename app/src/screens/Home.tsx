import { ChannelMark } from '../components/ChannelMark'
import { AdSlot } from '../components/AdSlot'
import { Preview } from '../components/Preview'
import { pad } from '../lib/color'
import { href } from '../lib/router'
import { countriesOf, groupsOf, useChannels, useStore } from '../lib/store'
import type { Channel } from '../lib/types'

function Dial({ title, channels }: { title: string; channels: Channel[] }) {
  if (!channels.length) return null
  return (
    <section className="block">
      <h2 className="block-title">{title}</h2>
      <div className="dial">
        {channels.map((c) => (
          <a key={c.id} className="tile" href={href({ name: 'watch', id: c.id })}>
            <span className="tile-no">{pad(c.number)}</span>
            <ChannelMark channel={c} size={56} />
            <span className="tile-name">{c.name}</span>
            <span className="tile-band">{c.group}</span>
          </a>
        ))}
      </div>
    </section>
  )
}

export function Home() {
  const channels = useChannels()
  const { recents, favorites } = useStore()
  const byId = new Map(channels.map((c) => [c.id, c]))
  const recent = recents.map((id) => byId.get(id)).filter((c): c is Channel => !!c)
  const favs = favorites.map((id) => byId.get(id)).filter((c): c is Channel => !!c)
  const lead = recent[0] ?? channels[0]
  const groups = groupsOf(channels)
  const countries = countriesOf(channels)

  if (!lead) {
    return (
      <div className="screen">
        <div className="hero hero-empty">
          <p className="eyebrow">Nothing on the dial</p>
          <h1>Add a playlist to start watching.</h1>
          <a className="btn" href={href({ name: 'sources' })}>Add a playlist</a>
        </div>
      </div>
    )
  }

  return (
    <div className="screen">
      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow">{recent[0] ? 'Last tuned' : 'Start here'}</p>
          <div className="hero-no">{pad(lead.number)}</div>
          <h1>{lead.name}</h1>
          <p className="hero-meta">{[lead.group, lead.country].filter(Boolean).join(' · ')}</p>
          <div className="hero-actions">
            <a className="btn" href={href({ name: 'watch', id: lead.id })}>{recent[0] ? 'Resume' : 'Watch'}</a>
            <a className="btn ghost" href={href({ name: 'guide' })}>Open guide</a>
          </div>
        </div>
        <a className="hero-screen" href={href({ name: 'watch', id: lead.id })} aria-label={`Watch ${lead.name}`}>
          <Preview url={lead.url} />
          <span className="live-tag">Live</span>
        </a>
      </section>

      <AdSlot />

      <section className="block">
        <h2 className="block-title">Bands</h2>
        <div className="bands">
          {groups.map((g) => (
            <a key={g.name} className="band" href={href({ name: 'guide', group: g.name })}>
              <span>{g.name}</span>
              <span className="band-count">{g.count}</span>
            </a>
          ))}
        </div>
      </section>

      {countries.length > 1 && (
        <section className="block">
          <h2 className="block-title">Regions</h2>
          <div className="bands">
            {countries.map((c) => (
              <a key={c.name} className="band" href={href({ name: 'guide', country: c.name })}>
                <span>{c.name}</span>
                <span className="band-count">{c.count}</span>
              </a>
            ))}
          </div>
        </section>
      )}

      <Dial title="Favourites" channels={favs} />
      <Dial title="Recently watched" channels={recent.slice(1)} />
      <Dial title="On the dial" channels={channels.slice(0, 24)} />
    </div>
  )
}
