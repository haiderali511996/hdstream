/**
 * AdMaven support. AdMaven gives each publisher zone a script tag; put the
 * script addresses in .env (see .env.example). Nothing loads when they are
 * not set.
 */
const env = import.meta.env

function list(v: string | undefined): string[] {
  return (v ?? '').split(',').map((s) => s.trim()).filter(Boolean)
}

/** Site-wide zone scripts (for example pop-under or push zones). */
export const globalScripts = list(env.VITE_ADMAVEN_SCRIPTS)
/** Banner zone script, rendered inside each <AdSlot>. */
export const bannerScript: string = (env.VITE_ADMAVEN_BANNER_SCRIPT ?? '').trim()

export const adsEnabled = globalScripts.length > 0 || !!bannerScript

export function scriptTag(src: string): HTMLScriptElement {
  const s = document.createElement('script')
  s.src = src.startsWith('//') ? `${location.protocol}${src}` : src
  s.async = true
  s.setAttribute('data-cfasync', 'false')
  return s
}

let loaded = false

/** Adds the site-wide zone scripts once. */
export function loadGlobalAds() {
  if (loaded || !globalScripts.length) return
  loaded = true
  globalScripts.forEach((src) => document.body.appendChild(scriptTag(src)))
}
