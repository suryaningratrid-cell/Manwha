# PORTING — Provenance & Catatan Perubahan

Dokumen ini mencatat dari mana setiap komponen Manwha di-port, versi persisnya,
dan perubahan apa yang dilakukan terhadap kode upstream.

## Ringkasan sumber

| Komponen | Upstream | Commit | Tanggal commit | Versi | Lisensi |
|---|---|---|---|---|---|
| `launcher/` | [Elnix90/Dragon-Launcher](https://github.com/Elnix90/Dragon-Launcher) | `fcd81c31069ea92f30f9fab9dd59642623ada43d` | 2026-12-15 | 4.7.4 (83) | GPL-3.0 |
| `modules/coloros/` | [Mubai-meng/FKColorOS](https://github.com/Mubai-meng/FKColorOS) | `204da9cca7538e38ad222baea470859aa51bdec6` | 2026-12-10 | 1.6.2 (192) | tanpa lisensi ⚠️ |
| `modules/dynamicisland/` | [sampple-korea/dynamicisland](https://github.com/sampple-korea/dynamicisland) | `0d52b9de77a64cbd6e073d688b240efba6a50643` | 2026-12-04 | 0.1.17 (123) | MIT |

## Prinsip porting yang dipakai

1. **Kode sumber disertakan utuh** — tidak ada perubahan logika/fitur. Semua
   fungsionalitas sama dengan upstream pada commit di atas.
2. **Package ID / namespace tidak diubah** — `org.elnix.dragonlauncher`,
   `com.fr.colorostools`, `dev.android.dynamicisland` tetap sama, agar:
   - konfigurasi Xposed scope & shared prefs tetap kompatibel;
   - merge update dari upstream tetap mudah;
   - backup/restore launcher tetap kompatibel.
3. **Hanya nama tampil (label) yang di-rebrand** ke "Manwha …" — file
   `strings.xml` level resource, risiko nol terhadap build.
4. **Media berat di-drop** (lihat daftar di bawah) — README upstream memakai URL
   absolut `raw.githubusercontent.com`, jadi tampilan README tidak rusak.
5. **Dokumen upstream dipertahankan** apa adanya (README, docs/, AGENTS.md,
   CONTRIBUTING.MD, dsb.), dengan banner port di bagian atas README.

## Perubahan per komponen

### `launcher/` (dari Dragon-Launcher)

Diubah:
- `core/i18n/src/main/res/values/strings.xml` — `app_name`: "Dragon Launcher" → "Manwha Launcher"
- `core/i18n/src/beta/res/values/strings.xml` — `app_name`: "Dragon Launcher Beta" → "Manwha Launcher Beta"
- `core/i18n/src/debug/res/values/strings.xml` — `app_name`: "Dragon Launcher Debug" → "Manwha Launcher Debug"
- `README.md` — ditambahkan banner port di atas.

Tidak disertakan (media berat, tidak dibutuhkan build; ~183 MB):
- `assets/images/` (demo GIF, 131 MB)
- `assets/user-screenshots/` (42 MB)
- `assets/dragon-launcher-icons-by-lucky/` (4.5 MB)
- `fastlane/metadata/*/images/` (screenshot F-Droid, ~4 MB)

Tetap disertakan:
- `fastlane/metadata/**/changelogs/*.txt` — **dibutuhkan build** (task
  `copyChangelogsToAssets` di `app/build.gradle.kts` menyalinnya ke APK).
- `assets/wikis/`, `assets/banner.png`, `assets/keep-android-open.jpg` (kecil).
- `.github/` upstream **tidak** disertakan (digantikan workflow CI Manwha di root).

Catatan: task Gradle `copyChangelogsToAssets` memakai path
`../fastlane/metadata/android/en-US/changelogs` — jangan hapus folder tersebut.

### `modules/coloros/` (dari FKColorOS)

Diubah:
- `app/src/main/res/values/strings.xml` — `app_name`: "FKColorOS" → "Manwha ColorOS";
  `xposeddescription` diberi prefix "Manwha ColorOS (port ColorOSTools)".
- `README.md` — ditambahkan banner port (termasuk peringatan lisensi).

Tidak disertakan: `.github/`, `.git/`. Semua sumber lain (termasuk
`hidden-api-stub/`, `tools/`, `docs/`) disertakan utuh.

### `modules/dynamicisland/` (dari dynamicisland)

Diubah:
- `app/src/main/res/values/strings.xml` — `app_name`: "Dynamic Island" → "Manwha Dynamic Island"
  (resource `translatable="false"`, cukup di file default saja).
- `README.md` — ditambahkan banner port. README bahasa lain
  (`README.ko/ja/zh/ru.md`) dibiarkan apa adanya.

Tidak disertakan: `.github/`, `.git/`. Semua sumber lain disertakan utuh,
termasuk `docs/` (gambar README), `scripts/`, `tools/` (framework stubs), dan
`app/libs/xposed-api-82.jar` (dibutuhkan compile).

## Port fitur no-root ke dalam launcher (APK gabungan)

Modul Xposed (FKColorOS & dynamicisland) **tidak bisa jalan tanpa root** — mereka
men-hook proses sistem lewat LSPosed. Untuk APK gabungan tanpa root, fiturnya
di-port sebagai implementasi baru di `launcher/core/services/island/`
(package `org.elnix.dragonlauncher.services.island`):

| Fitur asli | Sumber | Implementasi no-root di Manwha |
|---|---|---|
| Dynamic Island (pill + live cards) | dynamicisland (Xposed, hook SystemUI) | Overlay `TYPE_APPLICATION_OVERLAY` + `NotificationListenerService` + `MediaSessionManager` — **kode baru**, terinspirasi tampilan/behavior upstream |
| Kartu musik (waveform, kontrol, progress) | dynamicisland | MediaSession kartu (⏮ ▶/⏸ ⏭ + progress bar) |
| Kartu notifikasi | dynamicisland | Kartu dengan tombol Buka (contentIntent) / Tutup (cancelNotification) |
| Kartu charging | dynamicisland | `ACTION_POWER_CONNECTED/DISCONNECTED` receiver |
| 熄屏挂机 (fake screen-off) | FKColorOS (hook system_server) | Overlay hitam penuh + ketuk 3× / long-press / power button untuk keluar |
| Quick feedback tile | dynamicisland | `TileService` (Manwha Island & Layar Mati Palsu) |
| 流体云, iklan Weather, theme store, IME unlock, long-press menu desktop | FKColorOS | ❌ **Tidak mungkin tanpa root** (hook proses ROM) — hanya untuk modul Xposed di `modules/coloros/` |

Detail teknis: kode island hanya memakai framework API (minSdk 26), tanpa
dependensi tambahan selain `kotlin-stdlib` + `androidx.annotation`.
Dua `NotificationListenerService` dalam satu APK diperbolehkan Android — satu
toggle "notification access" mengaktifkan keduanya.

## Menyinkronkan dengan upstream

Karena package ID dan struktur tidak diubah, update dari upstream dapat di-merge
dengan cherry-pick atau patch:

```bash
git remote add upstream https://github.com/Elnix90/Dragon-Launcher
git fetch upstream
git diff <commit-lama> <commit-baru> -- . | (cd launcher && git apply -3)
# ulangi untuk FKColorOS → modules/coloros, dynamicisland → modules/dynamicisland
```

Setelah merge, pastikan perubahan rebrand berikut masih ada (lihat daftar di atas).

## Mengapa tiga proyek Gradle terpisah (bukan satu build gabungan)?

Ketiga upstream memakai toolchain yang tidak kompatibel satu sama lain:

| | launcher | coloros | dynamicisland |
|---|---|---|---|
| AGP | 9.4.1 | 9.5.3 | 8.9.1 |
| Bahasa | Kotlin 2.4.20 + Compose | Kotlin 2.5.0 + Compose | Java 17 |
| Gradle wrapper | sendiri | sendiri | 8.14.3 |
| Xposed API | — | libxposed 102 | XposedBridge 82 |
| compileSdk | — | 37 | 36 |
| minSdk | — | 30 | 35 |

Memaksa satu Gradle build untuk ketiganya akan memaksa penurunan/penaikan versi
AGP/Kotlin yang berisiko merusak kompilasi tanpa bisa diverifikasi di lingkungan
porting. Dengan tiga proyek mandiri + `scripts/build-all.sh`, masing-masing
dibangun dengan toolchain yang teruji oleh upstream-nya sendiri.

## Peringatan lisensi

- `launcher/` GPL-3.0: repo ini (sebagai karya gabungan yang mendistribusikan
  kodenya) memuat lisensi GPL-3.0 lengkap di root (`LICENSE`). Kewajiban
  copyleft berlaku untuk kode tersebut.
- `modules/dynamicisland/` MIT: dapat digabungkan ke karya GPL-3.0.
- `modules/coloros/` **tanpa lisensi**: tidak ada izin redistribusi dari penulis.
  Untuk penggunaan pribadi di perangkat sendiri relatif aman; **mendistribusikan
  repo ini ke publik memerlukan izin Mubai-meng** (atau keluarkan folder
  `modules/coloros/`). Lihat `NOTICE.md`.
