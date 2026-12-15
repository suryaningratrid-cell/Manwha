# Third-party / audit references

Manwha Launcher is original code (MIT, see `LICENSE`). It does **not** contain
code copied from the repositories below. They were audited on 2026-12-14 to
decide what is technically/legal possible — details in `AUDIT.md`. Using them
as design/behaviour references only:

| Project | License (GitHub) | What was taken as reference |
|---|---|---|
| `khadijahcollege-afk/infinix-ios27-launcher` | MIT | Pattern: HOME activity + NotificationListenerService + `TYPE_APPLICATION_OVERLAY` island below the status bar |
| `ajitpal/dynamic-island-android` | MIT | Behaviour checklist for Dynamic Island states (music/call/timer = roadmap) |
| `jcbc03/ios-launcher` | OFL-1.1 (font) | iOS launcher feature checklist; proven Gradle/Compose version combo |
| `NDeekshithaReddy/Circular-Launcher` | MIT | Draggable overlay bubble + rotating circular rings concept |
| `hussein0-ux/FlowLauncher`, `minegamer9099-creator/Mlaucher`, `marcosabelino039-beep/Android-launcher-inspired-by-OPPO-ColorOS-16` | none stated | Visual traits only (no code copied — no license means no permission to copy) |
| `h21975340-creator/Color-os-17-launcher`, `kirilltitov777z-dotcom/MyLauncher` | none stated for the ColorOS APK | Negative example audited in AUDIT.md: prebuilt APKs without source/license are **not** embedded here |
| `Feenna0ss/Coloros-17-launcher-for-any-android` | none (hanya README 1 file, 0 kode) | Feature claims only (Snap Key, lock clocks, smart home, ColorOS settings) — all implemented originally |
| `Marco-Hazan/CircleLauncher` | none stated | Group-circles home concepts (ring ≤8 apps, swap/rename/recolour/delete, move apps) — implemented originally |
| `SysAdminDoc/one-ui-home-clone` | MIT | Audited as proof a no-root One UI clone is feasible (needs API 37, large stack) — **not grafted**; One UI traits taken from official Samsung pages instead and implemented originally |
| `deciocrytek/Launchii` | GPL-3.0 | ❌ Code **not** copied (copyleft conflict with MIT); public One UI traits only |
| `Woodjamesley201/OneOS`, `samohl99/Sam-s-Home-Base` | none stated | Concepts only, no code copied |
| `creolben/Oppo_N6_Louncher` | none stated | Concept only: accent following the system Material You palette (API 31+) — implemented originally via `system_accent1_200` |
| `educasag83/gpt` (CALMA icons) | none stated | Concept only: monochrome icon mode — implemented originally by grayscale scaling app icons on-device |
| Samsung One UI official pages | proprietary | One UI trait terminology (curves/circles, blur, standardised widgets/grid, label options) described in our own words |
| OPPO ColorOS 17 official pages | proprietary | Living Flow Design terminology/traits (Luminous Effect, Fluid Motion, Flexible Feedback) described in our own words |

Trademarks: Apple, iOS, OPPO, ColorOS, Samsung, One UI, Huawei and HarmonyOS are trademarks of
their respective owners. This project is not affiliated with or endorsed by
any of them, and contains no Apple/OPPO/Samsung/Huawei code, icons, or fonts.
