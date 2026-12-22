import { AdSlot } from '../components/AdSlot'
import { ChannelList } from '../components/ChannelList'
import { href } from '../lib/router'
import { groupsOf, useChannels } from '../lib/store'

export function Guide({ group }: { group?: string }) {
  const channels = useChannels()
  const groups = groupsOf(channels)
  const shown = group ? channels.filter((c) => c.group === group) : channels
  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Guide</p>
        <h1>{group ?? 'All channels'}</h1>
        <p className="muted">{shown.length} channel{shown.length === 1 ? '' : 's'}</p>
      </header>
      <nav className="bands bands-filter" aria-label="Bands">
        <a className={`band ${!group ? 'on' : ''}`} href={href({ name: 'guide' })}>
          <span>All</span><span className="band-count">{channels.length}</span>
        </a>
        {groups.map((g) => (
          <a key={g.name} className={`band ${g.name === group ? 'on' : ''}`} href={href({ name: 'guide', group: g.name })}>
            <span>{g.name}</span><span className="band-count">{g.count}</span>
          </a>
        ))}
      </nav>
      <ChannelList channels={shown} />
      <AdSlot />
    </div>
  )
}
