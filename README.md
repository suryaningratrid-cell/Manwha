<div align="center">

<img src="assets/flacore_banner.png" alt="Flacore Banner" width="100%" />

<br />

<img src="assets/flacore_logo.png" alt="Flacore Logo" width="104" height="104" style="border-radius: 26px;" />

# Flacore

**Audiophile Hi-Res Streaming, Real-Time AGSL Optical Liquid Glass & 23-Skin Music Studio for Android**

[![Version](https://img.shields.io/badge/Release-v1.9.0--Flacore-E8E2DC?style=for-the-badge&logo=android&logoColor=080910)](#)
[![Architecture](https://img.shields.io/badge/ABI-arm64--v8a-5EEAD4?style=for-the-badge)](#)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--37)-B39DFF?style=for-the-badge)](#)
[![License](https://img.shields.io/badge/License-GPL--3.0-F5D64B?style=for-the-badge)](LICENSE)

</div>

---

## Overview

**Flacore** (`v1.9.0-Flacore`, `versionCode = 19`) is a precision-engineered Android music & streaming studio combining Hi-Res local + YouTube Music playback with real-time **AGSL Optical Liquid Glass**, all **13 authentic `Mochy-Music` hardware & editorial skins**, a **1:1 Mochy tailed speech-bubble Floating Lyrics Pill**, harmonized **NetherFlow + Vinyl LP** live lyrics stages, **SimpMusic Dual-Deck DJ Mix**, and a **5-Engine Wrapped & Rewind Studio**.

---

## Key Highlights in Flacore v1.9.0

### 1. Real-Time AGSL Optical Liquid Glass (`API 33+`)
- **Live `RenderNode` Backdrop Capture**: Captures the live scrolling home feed & artwork behind the mini-player into an Android 13+ `RuntimeShader` (`uniform shader content;`) with zero opaque grey sheet block.
- **Curved Meniscus Dome + Chromatic Dispersion**: Combines `aarush-io/melo`'s 3-zone dome refraction (`refrProfile`), 86% inner caustic ring, `1.08×` exposure & `1.30×` saturation boost, and dual specular glints with `Kyant0/AndroidLiquidGlass`'s 7-tap spectral RGB dispersion (`0f` frost by default for crystal-clear refraction).

### 2. 23 Authentic Theme Skins (Including All 13 `Mochy-Music` Skins)
- **Mochy Hardware & Editorial Suite (13 Skins)**: `Mochy Flagship` (`#0B0B0B` / `#E8E2DC` warm bone), `Apple Dark` (`#FA2D48`), `iPod Classic Silver`, `iPod Classic Black`, `iPod U2 Special Edition` (`#DE2029`), `iPod True Dark`, `MixIt Club` (`#F5D64B` + `#7BE3FF`), `Bedside OLED` (`#86E6A9`), `Nothing Outline`, `CRT Terminal` (`#52E06A`), `Amber Nixie` (`#FFB74D`), `Blush Dark` (`#F4A9C2` on `#0C0C0C`), and `Paper Editorial` (`#F7F5F0`).
- **Studio Collection**: `Flacore Obsidian`, `Melo Monochrome` (`#000000` / `#18181B` / `#FAFAFA`), `ZYX Aurora / Meteor / Smoke / Sakura / Forest / Pop`, `BitChord`, and `Android Monet Dynamic`.

### 3. 19 Mini-Player Architectures
- Dedicated hardware-faithful cards for **Optical Liquid Glass**, **Melo Authentic Dot-Matrix**, **Mochy Flagship Frosted Pill**, **Mochy iPod Click-Wheel** (4 finishes including U2 Red wheel), **Mochy MixIt Club**, **Mochy Bedside OLED**, **Mochy Paper Strip**, **Nothing Dot-Matrix**, **Amber Nixie Tube**, **CRT Terminal**, and **Dynamic Island**.
- Explicit manual override precedence alongside **Auto-Follow Active Theme (`AUTO_THEME`)**.

### 4. 1:1 Mochy Tailed Speech-Bubble Floating Lyrics Pill
- **Authentic `PathOperation.Union` Geometry**: `62dp` circular cover with live `ProgressRing` (`1.08×` lift while playing), gliding `46dp` circular Play/Pause button, and `58dp`/`98dp` tailed speech-bubble (`MochyTailedBubbleShape`) that flips its pointer tail automatically when docked left vs right.
- **3 Interactive States (`COVER` · `PILL` · `OPEN`)**: Tap cover to tuck/summon, tap lyric bubble to open the interactive seek scrubber (`4.5s` auto-collapse), 2-slot `MochyKaraokeSweepText` word sweep, and automatic zero-permission in-app fallback when system overlay isn't active.

### 5. Harmonized Mobile Lyrics Stages (`NetherFlow`, `Aether Vinyl`, `Valen`, `Karaoke`)
- **NetherFlow Mobile Studio**: Uniform `Plus Jakarta Sans` (`Clean`) typography, `FLOW` vertical cascade, mobile-safe `21sp..38sp` auto-fit scaling inside status/control safe zones, and a bottom-docked `FX + 27-Mode` drawer that never collides with top player actions.
- **Aether 33⅓ RPM Vinyl Stage**: Interactive finger-scratchable grooved LP turntable with live side-docked lyrics.

### 6. 5-Engine Wrapped & Rewind Studio
Switch seamlessly at the bottom of the Wrapped Studio across five distinct upstream-faithful recap experiences:
1. **SimpMusic Wrapped**: Artwork-seeded dark palette, CRT scanlines, `2026` mosaic opener, 24-hour `ListeningRing`, 5-axis `FingerprintRadar`, 8-card story reel, and 9:16 PNG poster export.
2. **Namida Wrapped**: `#121212` dark canvas with `#D2FA39` lime & `#B49BFF` purple glowing orbs, `-1°` tilted genre stickers, **interactive 5-option `#1 Song` quiz**, `2+3` asymmetric album grid, and `#F2F0E9` summary card.
3. **Prism Rewind**: 4-color drifting mesh backdrop, `12×31` annual **YearCalendar** quartile heatmap, 7-day radial `WeekClock`, and listening personality archetype.
4. **NomaTune Year-in-Music**: Pastel gradient showcase, tilted `#D9FF42` ribbons, `MY MUSICAL PASSPORT` 3-pill strip, and monumental minutes counter.
5. **Mochy Thermal Receipt**: Serrated `ReceiptZigzagShape` (`#F2F0EA` paper, `#191919` monospace ink), itemized play counts, total listening duration, barcode footer, and high-res PNG thermal receipt export.

---

## Building from Source

```bash
./gradlew assembleFossMobileArm64Release
```

---

## License

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. Built upon open-source foundations from InnerTune, ArchiveTune, YumaPlayer, Mochy-Music, Melo, AndroidLiquidGlass, NetherFlow, SimpMusic, Prism, Namida, and NomaTune.
