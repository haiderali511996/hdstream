import { pad } from '../lib/color'
import { href } from '../lib/router'
import { actions, useStore } from '../lib/store'
import type { Channel } from '../lib/types'
import { ChannelMark } from './ChannelMark'

export function ChannelList({ channels, empty }: { channels: Channel[]; empty?: React.ReactNode }) {
  const { favorites } = useStore()
  if (!channels.length) return <div className="empty">{empty ?? 'No channels here.'}</div>
  return (
    <ol className="list">
      {channels.map((c) => {
        const fav = favorites.includes(c.id)
        return (
          <li key={c.id} className="row">
            <a className="row-main" href={href({ name: 'watch', id: c.id })}>
              <span className="row-no">{pad(c.number)}</span>
              <ChannelMark channel={c} size={40} />
              <span className="row-name">{c.name}</span>
              <span className="row-band">{c.group}</span>
              <span className="row-region">{c.country || '—'}</span>
            </a>
            <button
              className={`star ${fav ? 'on' : ''}`}
              onClick={() => actions.toggleFavorite(c.id)}
              aria-pressed={fav}
              aria-label={fav ? `Remove ${c.name} from favourites` : `Add ${c.name} to favourites`}
            >
              {fav ? '★' : '☆'}
            </button>
          </li>
        )
      })}
    </ol>
  )
}
