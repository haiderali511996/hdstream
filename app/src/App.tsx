import { useEffect } from 'react'
import { Icon, type IconName } from './components/Icon'
import { loadGlobalAds } from './lib/ads'
import { useNotices } from './lib/notices'
import { go, href, useRoute, type Route } from './lib/router'
import { useChannels, useStore } from './lib/store'
import { useUpdateAvailable } from './lib/version'
import { Countries } from './screens/Countries'
import { Favorites } from './screens/Favorites'
import { Guide } from './screens/Guide'
import { Home } from './screens/Home'
import { Notices } from './screens/Notices'
import { Search } from './screens/Search'
import { Sources } from './screens/Sources'
import { Watch } from './screens/Watch'

interface NavItem { route: Route; label: string; icon: IconName; tab: boolean }

const NAV: NavItem[] = [
  { route: { name: 'home' }, label: 'Home', icon: 'home', tab: true },
  { route: { name: 'guide' }, label: 'All channels', icon: 'grid', tab: false },
  { route: { name: 'countries' }, label: 'Countries', icon: 'globe', tab: true },
  { route: { name: 'search', q: '' }, label: 'Search', icon: 'search', tab: true },
  { route: { name: 'favorites' }, label: 'Favourites', icon: 'star', tab: true },
  { route: { name: 'sources' }, label: 'Playlists', icon: 'list', tab: true },
]

function Brand() {
  return (
    <a className="brand" href={href({ name: 'home' })}>
      kestrel<span className="brand-tv">tv</span>
    </a>
  )
}

function Bell({ unread, active }: { unread: number; active: boolean }) {
  return (
    <a className={`icon-btn ${active ? 'on' : ''}`} href={href({ name: 'notices' })} aria-label={`Notifications${unread ? `, ${unread} unread` : ''}`}>
      <Icon name="bell" />
      {unread > 0 && <span className="badge">{unread}</span>}
    </a>
  )
}

export function App() {
  const route = useRoute()
  const channels = useChannels()
  const { sources, showDemo } = useStore()
  const { unread } = useNotices()
  const update = useUpdateAvailable()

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

  const isOn = (r: Route) => r.name === route.name

  return (
    <div className="shell">
      <aside className="rail">
        <Brand />
        <nav className="nav">
          {NAV.map((n) => (
            <a key={n.label} href={href(n.route)} className={isOn(n.route) ? 'on' : ''}>
              <Icon name={n.icon} size={19} />
              {n.label}
            </a>
          ))}
          <a href={href({ name: 'notices' })} className={route.name === 'notices' ? 'on' : ''}>
            <Icon name="bell" size={19} />
            Notifications
            {unread > 0 && <span className="badge inline">{unread}</span>}
          </a>
        </nav>
        <p className="rail-foot">
          {sources.length + (showDemo ? 1 : 0)} playlists
          <br />
          {channels.length} channels
        </p>
      </aside>

      <header className="topbar">
        <Brand />
        <div className="topbar-actions">
          <a className="icon-btn" href={href({ name: 'search', q: '' })} aria-label="Search"><Icon name="search" /></a>
          <Bell unread={unread} active={route.name === 'notices'} />
        </div>
      </header>

      <main className="main">
        {update && (
          <div className="update-bar" role="status">
            <span>A new version of Kestrel TV is ready ({update}).</span>
            <button className="btn small" onClick={() => location.reload()}>Update now</button>
          </div>
        )}
        {route.name === 'home' && <Home />}
        {route.name === 'guide' && <Guide group={route.group} country={route.country} />}
        {route.name === 'countries' && <Countries />}
        {route.name === 'search' && <Search q={route.q} />}
        {route.name === 'favorites' && <Favorites />}
        {route.name === 'sources' && <Sources />}
        {route.name === 'notices' && <Notices />}
      </main>

      <nav className="tabs" aria-label="Main">
        {NAV.filter((n) => n.tab).map((n) => (
          <a key={n.label} href={href(n.route)} className={isOn(n.route) ? 'on' : ''}>
            <Icon name={n.icon} />
            <span>{n.label}</span>
          </a>
        ))}
      </nav>
    </div>
  )
}
