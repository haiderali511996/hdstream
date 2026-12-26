import { flag, regionName } from '../lib/region'
import { href } from '../lib/router'
import { countriesOf, useChannels } from '../lib/store'

export function Countries() {
  const channels = useChannels()
  const countries = countriesOf(channels)
  const unplaced = channels.filter((c) => !c.country).length
  return (
    <div className="screen">
      <header className="screen-head">
        <p className="eyebrow">Countries</p>
        <h1>Browse by country</h1>
      </header>
      {countries.length ? (
        <ul className="countries">
          {countries.map((c) => (
            <li key={c.name}>
              <a href={href({ name: 'guide', country: c.name })}>
                <span className="country-flag" aria-hidden>{flag(c.name) || c.name.slice(0, 2).toUpperCase()}</span>
                <span className="country-name">{regionName(c.name)}</span>
                <span className="band-count">{c.count}</span>
                <span className="chev" aria-hidden>›</span>
              </a>
            </li>
          ))}
        </ul>
      ) : (
        <div className="empty">None of your channels has a country set.</div>
      )}
      {unplaced > 0 && countries.length > 0 && (
        <p className="muted small">{unplaced} channel{unplaced === 1 ? ' has' : 's have'} no country in its playlist.</p>
      )}
    </div>
  )
}
