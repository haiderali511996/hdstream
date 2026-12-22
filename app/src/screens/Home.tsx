import { AdSlot } from '../components/AdSlot'
import { ChannelRail } from '../components/ChannelGrid'
import { initials, toneFor } from '../lib/color'
import { flag, regionName } from '../lib/region'
import { href } from '../lib/router'
import { countriesOf, groupsOf, useChannels, useStore } from '../lib/store'
import type { Channel } from '../lib/types'

export function Home() {
  const channels = useChannels()
  const { recents, favorites } = useStore()
  const byId = new Map(channels.map((c) => [c.id, c]))
  const pick = (ids: string[]) => ids.map((id) => byId.get(id)).filter((c): c is Channel => !!c)
  const groups = groupsOf(channels)
  const countries = countriesOf(channels)

  if (!channels.length) {
    return (
      <div className="screen">
        <div className="empty-hero">
          <p className="eyebrow">Nothing to watch yet</p>
          <h1>Add a playlist to start watching.</h1>
          <a className="btn" href={href({ name: 'sources' })}>Add a playlist</a>
        </div>
      </div>
    )
  }

  return (
    <div className="screen">
      <ChannelRail title="Continue watching" channels={pick(recents)} />

      <section className="block">
        <h2 className="block-title">Categories</h2>
        <div className="cats">
          <a className="cat cat-all" href={href({ name: 'guide' })}>
            <span className="cat-glyph">★</span>
            <span className="cat-name">All channels</span>
            <span className="cat-count">{channels.length}</span>
          </a>
          {groups.map((g) => (
            <a key={g.name} className="cat" href={href({ name: 'guide', group: g.name })} style={{ ['--tone' as string]: toneFor(g.name) }}>
              <span className="cat-glyph">{initials(g.name)}</span>
              <span className="cat-name">{g.name}</span>
              <span className="cat-count">{g.count}</span>
            </a>
          ))}
        </div>
      </section>

      <AdSlot />

      <ChannelRail title="Favourites" channels={pick(favorites)} />

      <ChannelRail title="All channels" channels={channels.slice(0, 24)} />

      {countries.length > 0 && (
        <section className="block">
          <h2 className="block-title">
            Countries
            <a className="block-more" href={href({ name: 'countries' })}>See all</a>
          </h2>
          <div className="bands">
            {countries.slice(0, 12).map((c) => (
              <a key={c.name} className="band" href={href({ name: 'guide', country: c.name })}>
                <span>{flag(c.name)} {regionName(c.name)}</span>
                <span className="band-count">{c.count}</span>
              </a>
            ))}
          </div>
        </section>
      )}
    </div>
  )
}
