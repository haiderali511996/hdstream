import type { Source } from './types'

const SOURCE_ID = 'demo'

const list: [string, string, string, string][] = [
  ['bars', 'Colour Bars', 'Test Signals', 'Studio'],
  ['pattern', 'Pattern Two', 'Test Signals', 'Studio'],
  ['fractal', 'Fractal Drift', 'Generative', 'Lab'],
  ['life', 'Life Feed', 'Generative', 'Lab'],
  ['gradient', 'Slow Gradient', 'Ambient', 'Lounge'],
  ['cells', 'Rule 110', 'Generative', 'Lab'],
]

/** Locally hosted demo channels (see scripts/make-demo-streams.sh). */
export const demoSource: Source = {
  id: SOURCE_ID,
  name: 'Kestrel demo channels',
  kind: 'builtin',
  addedAt: 0,
  channels: list.map(([key, name, group, country], i) => ({
    id: `${SOURCE_ID}:${key}`,
    number: i + 1,
    name,
    group,
    country,
    url: `${import.meta.env.BASE_URL}demo/${key}/index.m3u8`,
    sourceId: SOURCE_ID,
  })),
}
