const names = (() => {
  try { return new Intl.DisplayNames(['en'], { type: 'region' }) } catch { return null }
})()

const isCode = (s: string) => /^[A-Za-z]{2}$/.test(s)

/** Flag emoji for a two-letter country code, or '' for anything else. */
export function flag(country: string): string {
  if (!isCode(country)) return ''
  return String.fromCodePoint(...[...country.toUpperCase()].map((c) => 0x1f1e6 + c.charCodeAt(0) - 65))
}

/** "US" → "United States"; other names are left as they are. */
export function regionName(country: string): string {
  if (!isCode(country) || !names) return country
  try { return names.of(country.toUpperCase()) ?? country } catch { return country }
}
