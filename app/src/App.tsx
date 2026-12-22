import { useEffect } from 'react'
import { loadGlobalAds } from './lib/ads'
import { go, href, useRoute, type Route } from './lib/router'
import { useChannels, useStore } from './lib/store'
import { Favorites } from './screens/Favorites'
import { Guide } from './screens/Guide'
import { Home } from './screens/Home'
import { Search } from './screens/Search'
import { Sources } from './screens/Sources'
import { Watch } from './screens/Watch'

const NAV: { route: Route; label: string; match: Route['name'] }[] = [
  { route: { name: 'home' }, label: 'Home', match: 'home' },
  { route: { name: 'guide' }, label: 'Guide', match: 'guide' },
  { route: { name: 'search', q: '' }, label: 'Search', match: 'search' },
  { route: { name: 'favorites' }, label: 'Favourites', match: 'favorites' },
  { route: { name: 'sources' }, label: 'Playlists', match: 'sources' },
]

export function App() {
  const route = useRoute()
  const channels = useChannels()
  const { sources, showDemo } = useStore()

  useEffect(() => { loadGlobalAds() }, [])

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key !== '/' || (e.target as HTMLElement).closest('input, textarea, select')) return
      e.preventDefault()
      go({ name: 'search', q: '' })
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [])

  useEffect(() => { window.scrollTo(0, 0) }, [route.name])

  if (route.name === 'watch') return <Watch id={route.id} />

  return (
    <div className="shell">
      <aside className="rail">
        <a className="brand" href={href({ name: 'home' })}>
          kestrel<span className="brand-tv">tv</span>
        </a>
        <nav className="nav">
          {NAV.map((n, i) => (
            <a key={n.label} href={href(n.route)} className={route.name === n.match ? 'on' : ''}>
              <span className="nav-no">{String(i + 1).padStart(2, '0')}</span>
              {n.label}
            </a>
          ))}
        </nav>
        <p className="rail-foot">
          {sources.length + (showDemo ? 1 : 0)} playlists
          <br />
          {channels.length} channels
        </p>
      </aside>
      <main className="main">
        {route.name === 'home' && <Home />}
        {route.name === 'guide' && <Guide group={route.group} country={route.country} />}
        {route.name === 'search' && <Search q={route.q} />}
        {route.name === 'favorites' && <Favorites />}
        {route.name === 'sources' && <Sources />}
      </main>
    </div>
  )
}
