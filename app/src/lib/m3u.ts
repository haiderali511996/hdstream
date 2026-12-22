import type { Channel } from './types'

/** Reads key="value" pairs from an #EXTINF line. */
function attrs(line: string): Record<string, string> {
  const out: Record<string, string> = {}
  const re = /([\w-]+)="([^"]*)"/g
  let m: RegExpExecArray | null
  while ((m = re.exec(line))) out[m[1].toLowerCase()] = m[2]
  return out
}

/** Title is the text after the last comma that sits outside quotes. */
function title(line: string): string {
  let inQuote = false
  let cut = -1
  for (let i = 0; i < line.length; i++) {
    const c = line[i]
    if (c === '"') inQuote = !inQuote
    else if (c === ',' && !inQuote) cut = i
  }
  return cut >= 0 ? line.slice(cut + 1).trim() : ''
}

export function slug(s: string): string {
  return s.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || 'x'
}

/**
 * Parses an extended M3U playlist into channels. Relative stream URLs are
 * resolved against `baseUrl` when one is given.
 */
export function parseM3U(text: string, sourceId: string, baseUrl?: string, startNumber = 1): Channel[] {
  const lines = text.replace(/^\uFEFF/, '').split(/\r?\n/).map((l) => l.trim())
  const channels: Channel[] = []
  const seen = new Map<string, number>()
  let pending: { a: Record<string, string>; name: string } | null = null
  let groupOverride = ''

  for (const line of lines) {
    if (!line) continue
    if (line.startsWith('#EXTINF')) {
      pending = { a: attrs(line), name: title(line) }
      continue
    }
    if (line.startsWith('#EXTGRP:')) {
      groupOverride = line.slice(8).trim()
      continue
    }
    if (line.startsWith('#')) continue

    let url = line
    if (baseUrl) {
      try { url = new URL(line, baseUrl).toString() } catch { /* keep as is */ }
    }
    const a = pending?.a ?? {}
    const name = pending?.name || a['tvg-name'] || url.split('/').pop() || 'Untitled'
    const key = slug(a['tvg-id'] || name)
    const dup = seen.get(key) ?? 0
    seen.set(key, dup + 1)
    const chno = parseInt(a['tvg-chno'] ?? '', 10)

    channels.push({
      id: `${sourceId}:${key}${dup ? `-${dup + 1}` : ''}`,
      number: Number.isFinite(chno) && chno > 0 ? chno : startNumber + channels.length,
      name,
      group: groupOverride || a['group-title'] || 'Uncategorised',
      country: a['tvg-country'] || '',
      url,
      logo: a['tvg-logo'] || undefined,
      sourceId,
    })
    pending = null
    groupOverride = ''
  }
  return channels
}
