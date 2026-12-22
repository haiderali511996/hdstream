# Kestrel TV

An original web app for watching live HLS streams from playlists you add.

- **Home**: continue watching, a category grid, favourites, all channels and countries
- **Guide**: channels as a grid or list, filterable by country and category
- **Countries**: every country in your playlists (two-letter codes show a flag and full name)
- **Notifications**: announcements from `public/notices.json`, with an unread badge on the bell
- **Search**: by name, band, region or channel number (press `/` anywhere)
- **Playlists**: add M3U playlists by address, file or pasted text; refresh or remove them
- **Player**: hls.js playback, quality choice, channel list, favourites, mini player (picture-in-picture)
- **Update prompt**: each build writes `version.json`; open copies offer to reload when a newer build is deployed (bump `version` in package.json)
- **Installable**: a web app manifest and icons let phones and desktops install it like an app

Player keys: `↑`/`↓` change channel, type a number to tune to it, `L` channel list,
`M` mute (remembered), `P` mini player, `F` full screen, `Space` pause, `Esc` back.

Everything (playlists, favourites, recents) is stored in the browser's localStorage.

On phones the app uses a top bar (search, notifications) and bottom tabs. Held upright, the
player shows the picture on top and the channel list underneath.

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
