/** Warm, print-like tones for channel monograms. Picked by name so they stay put. */
const TONES = ['#ff5a1f', '#e8b04a', '#7fb685', '#5f8fb4', '#c97b9c', '#d9d2c3', '#a58c6f', '#ef8a5b']

export function toneFor(name: string): string {
  let h = 0
  for (let i = 0; i < name.length; i++) h = (h * 31 + name.charCodeAt(i)) >>> 0
  return TONES[h % TONES.length]
}

export function initials(name: string): string {
  const words = name.replace(/[^\p{L}\p{N} ]/gu, '').split(/\s+/).filter(Boolean)
  if (!words.length) return '?'
  if (words.length === 1) return words[0].slice(0, 2).toUpperCase()
  return (words[0][0] + words[1][0]).toUpperCase()
}

export const pad = (n: number) => String(n).padStart(3, '0')
