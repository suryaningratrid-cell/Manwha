# ZYX Music Player

**ZYX** is a native Android music player — a fork of [Yuma Player](https://github.com/MuwMx/YumaPlayer)
that integrates player experiences ported from several open-source music projects.

> ⚠️ This is a **native Android application** (Kotlin + Jetpack Compose + Media3 / ExoPlayer).
> It is **not** a website, not an HTML prototype, and contains no WebView replacement of the app.
> All features are integrated directly into the Android source.

## Building

The APK is built with **GitHub Actions** (the sandbox used to develop ZYX cannot reach
Google's Maven/SDK servers, so the build runs on GitHub's runners where those are available).

- Open **Actions → ZYX Build APK** and run it manually, or push to the `arena/c75391de-manwha` branch.
- Download the **`zyx-debug-universal`** artifact — it is signed with the Android debug key and
  installs on any device (`adb install` / side-load).
- The **`zyx-release-universal-unsigned`** artifact is the release build; sign it with `apksigner`
  (or Android Studio) before distributing.

### Local build

```bash
# Requires: JDK 21, Android SDK (platform-37, build-tools 37.0.0, NDK 27.0.12077973, CMake 3.22.1)
./gradlew assembleGmsMobileUniversalDebug
# APK: app/build/outputs/apk/gmsMobileUniversal/debug/app-gms-mobile-universal-debug.apk
```

## Feature integration

| # | Feature | Source project | Status |
|---|---------|----------------|--------|
| A | Audio visualizer (Now Playing) | N-Zik | integrated |
| B | Mini player design | Mochy Music ("NYX") | integrated |
| C | Animated background | NetherFlow (reimplemented in Compose) | integrated |
| D | WayV / Spatial Flow navigation | SpatialFlow | integrated |
| E | Bitchord theme | BitChord | integrated |
| F | Melo theme | Melo | integrated |
| G | Wrapped (listening stats) | playback history (Yuma) | integrated |
| H | Crossfade | Yuma DualPlayerEngine / SimpMusic-style | integrated |
| I | Aura | BitChord fork | integrated |
| J | Video playback mode | BitChord (reimplemented in Compose/ExoPlayer) | integrated |
| K | Animated lyrics | AETHER / NetherFlow (reimplemented in Compose) | integrated |
| L | NetherFlow lyric animations | NetherFlow | integrated |

See `NOTICE` for upstream attributions and licenses.

## License

ZYX is free software released under the **GNU General Public License v3.0 (GPL-3.0)**, the same
license as Yuma Player. Source must remain open and under GPL-3.0 for derivative works.
