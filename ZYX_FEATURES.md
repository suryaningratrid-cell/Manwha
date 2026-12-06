# ZYX Music Player — feature map

ZYX is a fork of **Yuma Player v1.2.0-RC.3** (GPL-3.0). Yuma's engine, library, playback and
screens are untouched; everything below is additive and lives either in the `:zyx` library
module or in `app/src/main/kotlin/app/zyx/music/zyx/`.

## Where each requested feature lives

| Feature | Implementation | Toggle |
| --- | --- | --- |
| Animated background (zyx / henrywizzrd) | `zyx/background/ZyxAmbient*` — Compose port of the 9 effect presets (aurora, starry, meteor, sakura, snow, ocean, latte, smoke, nebula); Now Playing stage **and** Home tab via `home/effects/HomeBackground.kt` | ZYX Studio › Animated background (Show on Now Playing / Show on Home) |
| Nzik visualizer | `zyx/visualizer/ZyxNzikVisualizer.kt` — ink flow, liquid ribbon, spectral bloom, orbital dots | ZYX Studio › Visualizer › Nzik stage |
| SpatialFlow visualizer | `zyx/visualizer/ZyxNzikVisualizer.kt` (`ZyxSpatialVisualizer`) — rotating surround rings + frequency spokes | ZYX Studio › Visualizer › SpatialFlow rings |
| Base visualizer | `zyx/visualizer/ZyxVisualizer.kt` — real FFT over the `AudioTap` PCM ring buffer | ZYX Studio › Visualizer |
| Animated lyrics (NetherFlow) | `zyx/lyrics/ZyxAnimatedLyrics.kt` — Sweep, Letters, Wave, Shatter, Pop, Drift, Tower, Wall, Lens, Glow, **Aether**, **Extreme**, **Hush** | ZYX Studio › Animated lyrics |
| Aether lyrics | `drawAetherLine` — cinematic focus-pull + nebula + horizon progress | same |
| NetherFlow Extreme / Hush | `drawExtremeLine` (depth entry + shock line), `drawHushLine` (minimal fade + hairline) | same |
| Inline lyrics strip | `zyx/ZyxInlineLyricsStrip.kt` used by `PlayerInlineLyricsStrip` | follows the animated-lyrics switch |
| Theme packs (Bitchord / Melo / Aura) | `zyx/theme/ZyxThemes.kt` → Material 3 schemes injected via `ArchiveTuneTheme(colorSchemeOverride=, shapesOverride=)` | ZYX Studio › Themes |
| Aura glow | `zyx/aura/ZyxAura.kt` — rings pulse with real audio energy | ZYX Studio › Aura |
| Wrapped (story) | `zyx/wrapped/ZyxWrapped.kt` + `ZyxWrappedViewModel` (Room history: totals, top songs/artists, by hour/day) | Stats screen › ∞ button |
| Wrapped Prism (NomaTune style) | `zyx/wrapped/ZyxWrappedPrism.kt` — faceted glass cards over the same data | ZYX Studio › Wrapped › Wrapped look |
| Mini player (Mochy NYX → ZYX) | `zyx/miniplayer/ZyxMiniPlayer.kt` + `zyx/ZyxMiniPlayerHost.kt`, shown in the player sheet | ZYX Studio › Mini player |
| Crossfade | inherited from Yuma's engine (`playback/crossmix`) | Yuma's own audio settings |
| Video / spatial / spatial audio | inherited from Yuma (Media3 + `SpatialAudioProcessor`) | Yuma's own audio settings |

## Navigating ZYX Studio

Settings → Appearance → **ZYX Studio** (first row of the Theme group), or deep-link route
`zyx_settings`. Wrapped lives at route `zyx_wrapped` and is reachable from the Stats screen.

## Download the APK

The **Build APKs** workflow uploads the release APK both as a run artifact
(`zyx-gms-universal`) and to an orphan branch, so it can be fetched with plain HTTPS:

```
https://raw.githubusercontent.com/suryaningratrid-cell/Manwha/apk-download/zyx.apk
```

The APK is signed with the debug key (`applicationId re.muwmix.yumaplayer`, versionName
`1.2.0-RC.3`). No GitHub Release is created.

Latest verified build: run `47601382892` — 40,940,838 bytes, package `re.muwmix.yumaplayer`,
label **ZYX**, 2,547 entries (arm64-v8a, classes.dex 9.9 MB + 12.2 MB + 3.5 MB). Verified in the dex: routes
`zyx_settings`/`zyx_wrapped`, "ZYX Studio", "Nzik stage", "Prism" and the preference keys
`zyx.visualizer.nzik`, `zyx.wrapped.style`, `zyx.miniPlayer.enabled` (R8 renames classes but
keeps the strings).

## Building

GitHub Actions → **Build APKs** workflow (`.github/workflows/build.yml`):
- `assembleGmsMobileUniversalRelease` (artifact `zyx-gms-universal`)
- optionally FOSS / debug by editing the matrix

## Licensing / credits

ZYX is **GPL-3.0**, inherited from Yuma Player (GPL-3.0), NetherFlow (GPL-3.0) and BitChord
(GPL-3.0). Ported or adapted designs:

- **henrywizzrd/zyx** — MIT — ambient effect presets (re-implemented in Compose).
- **MythicalSHUB/SpatialFlow** — Apache-2.0 — spatial ring vocabulary.
- **Shahdullah/NomaTune** — GPL-3.0 — Prism recap direction.
- **kushagrasinghx/BitChord** — GPL-3.0 — Bitchord/Aura theme direction, video playback reference.
- **volodya-rua/NetherFlow** — GPL-3.0 — lyric stage model and animation vocabulary.
- **maxrave-dev/SimpMusic** — GPL-3.0 — crossfade reference (Yuma already ships its own engine).

All implementations in this repository are ZYX's own Kotlin/Compose code written against those
designs; no upstream source was copied verbatim except where the file header says otherwise.
