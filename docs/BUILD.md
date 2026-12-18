# BUILD — Panduan Build Manwha

Setiap komponen adalah proyek Gradle mandiri dengan wrapper sendiri.
Build membutuhkan **Android SDK** dan **akses internet** ke `google()` /
`mavenCentral()` / `gradle-plugin-portal` untuk mengunduh dependensi.

## Build lewat GitHub Actions (tanpa PC)

Workflow **Manwha APK** (`.github/workflows/manwha-apk.yml`) membangun APK
gabungan (Launcher + Island + Layar Mati Palsu) langsung di cloud GitHub:

1. Push repo ke GitHub → tab **Actions** → **Manwha APK** → **Run workflow**.
2. Unduh APK dari **Artifacts** (`manwha-apk`) setelah job selesai.
3. Ototrigger: push ke `main` (perubahan di `launcher/`) dan tag `v*`.
4. Tag `v*` otomatis membuat **GitHub Release** berisi APK.
5. **Signing (opsional):** tambahkan repository secrets
   `KEYSTORE_BASE64` (base64 file keystore), `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
   `KEY_PASSWORD` — workflow otomatis membangun `assembleBeta` yang sudah
   ditandatangani. Tanpa secrets, yang diunggah adalah APK debug (tetap
   bisa diinstal).

## Prasyarat umum

- Android Studio (atau command-line tools + `ANDROID_HOME` / `local.properties`)
- JDK 17 (launcher, dynamicisland) dan **JDK 21** (coloros)
- Git

| Komponen | Perintah build | Output APK | JDK | Catatan toolchain |
|---|---|---|---|---|
| launcher | `cd launcher && ./gradlew assembleDebug` | `launcher/app/build/outputs/apk/…` | 17+ | AGP 9.4.1, Kotlin 2.4.20, Compose |
| coloros | `cd modules/coloros && ./gradlew assembleDebug` | `modules/coloros/app/build/outputs/apk/…` | **21** | AGP 9.5.3, Kotlin 2.5.0, compileSdk 37, build-tools 37.0.0, arm64-v8a only |
| dynamicisland | `cd modules/dynamicisland && ./gradlew assembleDebug` | `modules/dynamicisland/app/build/outputs/apk/…` | 17 | AGP 8.9.1, Gradle 8.14.3, Java 17, compileSdk 36 |

## Build semua sekaligus

```bash
./scripts/build-all.sh          # assembleDebug ketiga komponen
./scripts/build-all.sh --clean  # bersihkan lalu build
./scripts/build-all.sh --release  # assembleRelease (butuh signing config masing-masing)
```

Script berhenti di komponen pertama yang gagal dan menampilkan log-nya.

## Catatan per komponen

### launcher (Manwha Launcher)

- Multi-modul (app, core/*, data/*, ui/*) + included build `build-logic`.
- Task `copyChangelogsToAssets` menyalin `fastlane/metadata/android/en-US/changelogs/*.txt`
  ke `app/src/main/assets/changelogs` saat build — folder fastlane **jangan dihapus**.
- Build type tambahan: `beta`, `playstore` (lihat `app/build.gradle.kts`).
- Signing release dibaca dari env / file `.env` (`KEYSTORE_FILE`, `KEYSTORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD`) — tanpa itu, APK release unsigned.

### modules/coloros (Manwha ColorOS)

- **Wajib JDK 21.** compileSdk/targetSdk 37, build-tools `37.0.0`, minSdk 30.
- Hanya `arm64-v8a` (ndk.abiFilters).
- Signing release memakai `keystore`/`keystore.properties` via `rootProject.extra`
  (lihat `app/build.gradle.kts`) — tanpa itu `assembleDebug` memakai debug key,
  dan `assembleRelease` di CI menolak diam-diam memakai debug key.
- Plugin build: `lsplugin.resopt`, `lsplugin.lsparanoid` (LSPosed tooling).
- Ada unit test: `./gradlew test`.

### modules/dynamicisland (Manwha Dynamic Island)

- Java 17 murni (tanpa Kotlin), Gradle 8.14.3, AGP 8.9.1, compileSdk 36, minSdk 35.
- `app/libs/xposed-api-82.jar` disertakan sebagai `compileOnly` — jangan hapus.
- Ada compile task tambahan untuk framework stub
  (`tools/framework-stubs/android/view/CompositionSamplingListener.java`).
- Unit test (Robolectric) bisa jalan offline dengan
  `./gradlew test -ProbolectricDir=<folder android-all-instrumented jars>`.
- Ada alat generate gambar README: `python3 scripts/readme_images.py` (opsional).

## Instalasi ke perangkat

1. **Launcher** — install APK, set sebagai Home default.
   > Jika Google Play Protect memblokir, nonaktifkan sementara saat instalasi
   > (sensitif permissions — perilaku normal untuk launcher).
2. **Modul ColorOS** — install, buka LSPosed → aktifkan **Manwha ColorOS**,
   centang scope (12 host, otomatis ter-precheck) → reboot.
3. **Modul Dynamic Island** — install, buka LSPosed → aktifkan untuk
   `com.android.systemui` → buka app settings untuk mengatur posisi pil.

## Catatan lingkungan porting

Build **tidak** dapat dijalankan di dalam sandbox Arena (tanpa akses ke
repositori Maven Google). Dokumen ini mengasumsikan build dijalankan di mesin
pengembangan normal dengan Android SDK terpasang.
