import { useEffect, useState } from 'react'

export type Route =
  | { name: 'home' }
  | { name: 'guide'; group?: string; country?: string }
  | { name: 'search'; q: string }
  | { name: 'favorites' }
  | { name: 'countries' }
  | { name: 'notices' }
  | { name: 'sources' }
  | { name: 'watch'; id: string }

export function parse(hash: string): Route {
  const [path, query = ''] = hash.replace(/^#/, '').split('?')
  const params = new URLSearchParams(query)
  const parts = path.split('/').filter(Boolean)
  switch (parts[0]) {
    case 'guide': return { name: 'guide', group: params.get('group') ?? undefined, country: params.get('country') ?? undefined }
    case 'search': return { name: 'search', q: params.get('q') ?? '' }
    case 'favorites': return { name: 'favorites' }
    case 'countries': return { name: 'countries' }
    case 'notices': return { name: 'notices' }
    case 'sources': return { name: 'sources' }
    case 'watch': return { name: 'watch', id: decodeURIComponent(parts.slice(1).join('/')) }
    default: return { name: 'home' }
  }
}

export function href(r: Route): string {
  switch (r.name) {
    case 'home': return '#/'
    case 'guide': {
      const q = new URLSearchParams()
      if (r.group) q.set('group', r.group)
      if (r.country) q.set('country', r.country)
      const qs = q.toString()
      return qs ? `#/guide?${qs}` : '#/guide'
    }
    case 'search': return r.q ? `#/search?q=${encodeURIComponent(r.q)}` : '#/search'
    case 'favorites': return '#/favorites'
    case 'countries': return '#/countries'
    case 'notices': return '#/notices'
    case 'sources': return '#/sources'
    case 'watch': return `#/watch/${encodeURIComponent(r.id)}`
  }
}

export function go(r: Route, replace = false) {
  const h = href(r)
  if (replace) history.replaceState(null, '', h)
  else location.hash = h
  if (replace) window.dispatchEvent(new HashChangeEvent('hashchange'))
}

export function useRoute(): Route {
  const [route, setRoute] = useState(() => parse(location.hash))
  useEffect(() => {
    const on = () => setRoute(parse(location.hash))
    window.addEventListener('hashchange', on)
    return () => window.removeEventListener('hashchange', on)
  }, [])
  return route
}
