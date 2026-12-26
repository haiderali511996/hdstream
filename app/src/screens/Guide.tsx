import { useState } from 'react'
import { AdSlot } from '../components/AdSlot'
import { ChannelGrid } from '../components/ChannelGrid'
import { ChannelList } from '../components/ChannelList'
import { flag, regionName } from '../lib/region'
import { href } from '../lib/router'
import { countriesOf, groupsOf, useChannels } from '../lib/store'

const VIEW_KEY = 'kestrel.guideView'

export function Guide({ group, country }: { group?: string; country?: string }) {
  const channels = useChannels()
  const [view, setView] = useState<'grid' | 'list'>(() => (localStorage.getItem(VIEW_KEY) === 'list' ? 'list' : 'grid'))
  const choose = (v: 'grid' | 'list') => {
    setView(v)
    localStorage.setItem(VIEW_KEY, v)
  }
  const inCountry = country ? channels.filter((c) => c.country === country) : channels
  const groups = groupsOf(inCountry)
  const countries = countriesOf(channels)
  const shown = group ? inCountry.filter((c) => c.group === group) : inCountry
  const title = [group, country && regionName(country)].filter(Boolean).join(' · ') || 'All channels'

  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Guide</p>
        <h1>{title}</h1>
        <div className="head-row">
          <p className="muted">{shown.length} channel{shown.length === 1 ? '' : 's'}</p>
          <div className="seg" role="group" aria-label="View">
            <button className={view === 'grid' ? 'on' : ''} aria-pressed={view === 'grid'} onClick={() => choose('grid')}>Grid</button>
            <button className={view === 'list' ? 'on' : ''} aria-pressed={view === 'list'} onClick={() => choose('list')}>List</button>
          </div>
        </div>
      </header>

      {countries.length > 1 && (
        <div className="filter-line">
          <span className="filter-label">Region</span>
          <nav className="bands" aria-label="Regions">
            <a className={`band ${!country ? 'on' : ''}`} href={href({ name: 'guide', group })}>
              <span>All</span><span className="band-count">{channels.length}</span>
            </a>
            {countries.map((c) => (
              <a key={c.name} className={`band ${c.name === country ? 'on' : ''}`} href={href({ name: 'guide', country: c.name })}>
                <span>{flag(c.name)} {regionName(c.name)}</span><span className="band-count">{c.count}</span>
              </a>
            ))}
          </nav>
        </div>
      )}

      <div className="filter-line">
        <span className="filter-label">Band</span>
        <nav className="bands" aria-label="Bands">
          <a className={`band ${!group ? 'on' : ''}`} href={href({ name: 'guide', country })}>
            <span>All</span><span className="band-count">{inCountry.length}</span>
          </a>
          {groups.map((g) => (
            <a key={g.name} className={`band ${g.name === group ? 'on' : ''}`} href={href({ name: 'guide', group: g.name, country })}>
              <span>{g.name}</span><span className="band-count">{g.count}</span>
            </a>
          ))}
        </nav>
      </div>

      {view === 'grid' ? <ChannelGrid channels={shown} /> : <ChannelList channels={shown} />}
      <AdSlot />
    </div>
  )
}
