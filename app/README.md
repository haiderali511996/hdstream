# Kestrel TV

An original web app for watching live HLS streams from playlists you add.

- **Home**: last-watched channel with a live preview, bands (groups), favourites and recents
- **Guide**: every channel by number, filterable by region and band
- **Search**: by name, band, region or channel number (press `/` anywhere)
- **Playlists**: add M3U playlists by address, file or pasted text; refresh or remove them
- **Player**: hls.js playback, quality choice, channel list, favourites, mini player (picture-in-picture)
- **Installable**: a web app manifest and icons let phones and desktops install it like an app

Player keys: `↑`/`↓` change channel, type a number to tune to it, `L` channel list,
`M` mute (remembered), `P` mini player, `F` full screen, `Space` pause, `Esc` back.

Everything (playlists, favourites, recents) is stored in the browser's localStorage.

## Run it

```bash
npm install
npm run dev
```

`npm run build` writes a static site to `dist/` that any static host can serve.

## Demo channels

`public/demo/` holds six short looping test channels so the app plays without any
outside stream. Rebuild them with `npm run demo:streams` (needs ffmpeg).

## Ads (AdMaven)

Copy `.env.example` to `.env` and paste the script addresses from your AdMaven
publisher dashboard:

- `VITE_ADMAVEN_SCRIPTS`: site-wide zones (pop-under, push and so on), comma-separated
- `VITE_ADMAVEN_BANNER_SCRIPT`: a banner zone, shown on the Home and Guide screens

Nothing ad-related loads when these are empty. The player screen has no banner slot.

## Streams

Only add playlists for streams you own or have the right to show. Many stream
servers block requests from browsers (CORS); those streams won't play here.
