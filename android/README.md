# Kestrel TV for Android

A native Android version of Kestrel TV, written in Kotlin with Jetpack Compose and
Media3 (ExoPlayer). It runs on phones, tablets and Android TV.

## What it does

- **Home**: continue watching, a category grid, favourites, all channels and countries
- **Guide**: channels as a grid or a list, filtered by country and category
- **Countries**, **Search** (by name, category, country or channel number), **Favourites**
- **Playlists**: add M3U playlists by web address, from a file on the device, or by pasting the text; refresh or remove them
- **Player**:
  - Held upright on a phone: the picture on top and the channel list underneath
  - Turned sideways, or on a TV: full screen, with a channel list that slides in
  - Quality menu, mute (remembered), picture-in-picture (also when you press Home while watching), and a "no signal" panel with retry
  - Remote and keyboard: channel up/down keys, number keys to tune to a channel, and D-pad up/down to change channel while the controls are hidden (D-pad right opens the list)
- **Notifications**: from `app/src/main/assets/notices.json`, plus an optional online list (`NOTICES_URL`)
- **Update prompt**: optional; set `UPDATE_URL` to a JSON file like
  `{"versionCode": 2, "versionName": "0.2.0", "url": "https://example.com/kestrel.apk"}`

Playlists, favourites and settings are saved on the device in `files/kestrel.json`.
Six demo channels are built in (`app/src/main/assets/demo`), so it plays without any outside stream.

## Build it

You need Android Studio (or the Android SDK command-line tools) with JDK 17 or newer.

1. Open the `android` folder in Android Studio and let it sync.
2. Run the `app` configuration on a phone, emulator or Android TV.

From the command line:

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

```bash
./gradlew testDebugUnitTest
```

runs the playlist parser tests and screen tests (the real app driven on the JVM with Robolectric).
Add `-Proborazzi.record=true` to also save screenshots to `app/build/outputs/roborazzi/`.

For a release build, create a signing key and add a `signingConfigs` block to
`app/build.gradle.kts`, then run `./gradlew assembleRelease`.

## Settings to change

In `app/build.gradle.kts`:

- `applicationId`: the app's package name (now `com.kestrel.tv`)
- `versionCode` / `versionName`
- `NOTICES_URL`, `UPDATE_URL`: leave empty to switch them off

The app name is in `app/src/main/res/values/strings.xml`. The icon and TV banner are in
`app/src/main/res/drawable/`.

## Ads

AdMaven is a web ad network, and this app has no ads yet. Native Android apps usually use an
app ad SDK such as AdMob, Unity Ads or StartApp.

## Streams

Only add playlists for streams you own or have the right to show. Addresses ending in `.m3u8`
are played as HLS; others are played as whatever ExoPlayer detects. Plain `http://` streams are
allowed, because many IPTV servers use them.

Fonts: Bricolage Grotesque and JetBrains Mono, under the SIL Open Font License (see `licenses/`).
