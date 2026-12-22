import { ChannelGrid } from '../components/ChannelGrid'
import { useChannels, useStore } from '../lib/store'

export function Favorites() {
  const channels = useChannels()
  const { favorites } = useStore()
  const byId = new Map(channels.map((c) => [c.id, c]))
  const list = favorites.map((id) => byId.get(id)).filter((c) => !!c)
  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Favourites</p>
        <h1>Your channels</h1>
      </header>
      <ChannelGrid channels={list} empty="Tap ☆ in the player, or in the guide’s list view, to keep a channel here." />
    </div>
  )
}
