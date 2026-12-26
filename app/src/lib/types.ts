export interface Channel {
  /** Stable id: source id + index-free key, so favourites survive re-imports. */
  id: string
  number: number
  name: string
  group: string
  country: string
  url: string
  logo?: string
  sourceId: string
}

export type SourceKind = 'builtin' | 'url' | 'file'

export interface Source {
  id: string
  name: string
  kind: SourceKind
  /** Where a 'url' source was fetched from, so it can be refreshed. */
  url?: string
  channels: Channel[]
  addedAt: number
}
