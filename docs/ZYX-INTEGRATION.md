# ZYX integration status

## Foundation and provenance

- The source tree is based on [MuwMx/YumaPlayer](https://github.com/MuwMx/YumaPlayer), `main` commit `6cfe42b231ef2bd801e98b52aee11b89e9649a74` (1.2.0-RC.4), GPL-3.0. Original notices, license and documentation are retained. The Android app uses Kotlin, Jetpack Compose and the existing multi-module playback architecture.
- The launcher labels are renamed ZYX. The upstream application ID remains unchanged for now: changing it needs an audit of integrations and migration, and this build cannot coexist with the same Yuma build type. The upstream version is retained to identify the base.
- Upstream automation was deliberately not copied: its release, notification, and publishing workflows target the upstream project. `zyx-debug.yml` builds a debug artifact only and does not publish a release.

## Source research (not ports)

- [NetherFlow](https://github.com/volodya-rua/NetherFlow), commit `354a02c5f5b58f4a0f900a5ef2b4f2d1387e6c3f`, GPL-3.0: its synchronized word lyrics and animation styles are implemented in its web UI (`index.html`); direct copying is not a native Compose integration. Its timing/animation behavior needs a careful native implementation against Yuma's lyric and playback state, retaining attribution and accounting for accessibility, seek and pause.
- Candidate [SpatialFlow](https://github.com/MythicalSHUB/SpatialFlow) (Apache-2.0), [BitChord](https://github.com/kushagrasinghx/BitChord) (GPL-3.0), [SimpMusic](https://github.com/maxrave-dev/SimpMusic) (GPL-3.0) and [zyx](https://github.com/henrywizzrd/zyx) (MIT) were found by search; their identities as the requested sources are not confirmed and their implementations/dependencies have not yet been fully audited. The candidate zyx is React Native, not Yuma's Compose stack.
- Nzik, Mochy NYX, Melo, Nomatune Prism, Aura and Aether sources remain to be identified and audited. No external feature code has been copied or claimed as ported.

## Remaining work and validation

All requested feature integrations, compatibility/license reviews, and on-device tests remain outstanding. In particular, animated lyrics from NetherFlow and animated backgrounds from the intended ZYX repository are not ported. Existing Yuma features are upstream features, not evidence of the requested ports. No audio, video, crossfade, visualizer, performance, or device compatibility tests have been run.

## Build

The GitHub Actions workflow attempts a 10 GiB swap file and builds `assembleGmsMobileUniversalDebug` with JDK 21, uploading a debug APK if successful. It runs on pushes to the working branch or on pull requests; manual dispatch requires the workflow to exist on the repository's default branch. A debug APK is not a signed production release. The build has not yet been verified. Some upstream optional integrations need their own configuration; do not commit credentials. Locally, Android SDK and JDK 21 are required; invoke `./gradlew assembleGmsMobileUniversalDebug`.
