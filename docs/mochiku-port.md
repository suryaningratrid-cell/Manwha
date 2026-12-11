# Mochiku source port

Manwha retains the DropSauce reader, repositories, extension host and database. These files adapt
source code from [Mochiku (sky4302/mochiku)](https://github.com/sky4302/mochiku/tree/90623c138e89abf72936bd647ca614f4f10e0f82),
under the [Apache License 2.0](../licenses/Mochiku-Apache-2.0):

| Mochiku source | Adaptation in Manwha |
|---|---|
| `MangaGridModels.kt` | Grid layouts, aspect ratios, seeding, swaps and filename slug. Fixed nullable slots allow gaps and use DropSauce manga IDs. |
| `MangaGridDialog.kt` | Matrix layout, cover tiles and index legend use DropSauce's Coil loader and resources. Studio states, languages and cover picker are wired to DropSauce favorites and stats. |
| `MochikuExportHelper.kt` | Records the actual grid into a high-resolution Compose graphics layer. PNG output uses Android's document picker instead of Tachiyomi's image saver. |
| `PassportStamp.kt`, `ComputePassportStats.kt` | Milestone IDs, goals, stamp angle, longest-streak evaluator and sticky unlock rules. DropSauce reading sessions supply completed chapters and local dates; finished-series progress comes from the local library and history. |

The new adapter/UI code and DropSauce fork are distributed under the repository's GPLv3 terms;
original Mochiku portions retain their Apache 2.0 attribution. These are ports of selected features,
not a merge of both apps' engines. Mochiku's 3D ID card, announcements, Hero 1+8 layout,
cover-palette finish and Library Spotlight are not included.
