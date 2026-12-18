<div align="center">

# Manwha

**Suite kustomisasi Android — launcher gesture + modul LSPosed (ColorOS & Dynamic Island)**

Launcher dari [Dragon Launcher](https://github.com/Elnix90/Dragon-Launcher) ·
Modul dari [FKColorOS](https://github.com/Mubai-meng/FKColorOS) ·
Dynamic Island dari [sampple-korea/dynamicisland](https://github.com/sampple-korea/dynamicisland)

</div>

---

## Tentang

Manwha adalah monorepo yang menggabungkan tiga komponen hasil porting:

| Komponen | Path | Sumber (upstream) | Tipe | Lisensi |
|---|---|---|---|---|
| **Manwha Launcher** | [`launcher/`](launcher/) | [Elnix90/Dragon-Launcher](https://github.com/Elnix90/Dragon-Launcher) @ `fcd81c3` | Aplikasi launcher (Kotlin + Compose) | GPL-3.0 |
| **Manwha ColorOS** | [`modules/coloros/`](modules/coloros/) | [Mubai-meng/FKColorOS](https://github.com/Mubai-meng/FKColorOS) @ `204da9c` | Modul LSPosed (libxposed API 102) | ⚠️ Tanpa lisensi upstream |
| **Manwha Dynamic Island** | [`modules/dynamicisland/`](modules/dynamicisland/) | [sampple-korea/dynamicisland](https://github.com/sampple-korea/dynamicisland) @ `0d52b9d` | Modul LSPosed (Xposed API 82) | MIT |

Detail provenance dan perubahan yang dilakukan saat porting ada di [`docs/PORTING.md`](docs/PORTING.md).

## ⭐ APK Gabungan (All-in-One, Tanpa Root)

**Satu APK** berisi launcher + Dynamic Island + fitur ColorOS yang bisa jalan **tanpa root**:

| Fitur | Cara kerja (no-root) |
|---|---|
| 🚀 Launcher gesture Manwha | Aplikasi home biasa |
| 🏝️ Dynamic Island (pill + kartu live) | Overlay (`SYSTEM_ALERT_WINDOW`) + Notification Listener + MediaSession |
| 🎵 Kartu musik (waveform, play/pause/next, progress) | MediaSessionManager (butuh akses notifikasi) |
| 🔔 Kartu notifikasi (Buka/Tutup) | Notification Listener |
| 🔋 Kartu charging | Broadcast receiver |
| ⬛ Layar Mati Palsu (port 熄屏挂机 FKColorOS) | Overlay hitam penuh — aplikasi tetap jalan; ketuk 3× / tekan lama / tombol power untuk keluar |
| 🎛️ Quick Settings tile | Tile "Manwha Island" & "Layar Mati Palsu" |

Semuanya berjalan dalam `launcher/` sebagai module `core:services:island` —
tidak perlu LSPosed/Magisk/root sama sekali. Pengaturan dibuka dari app drawer
(**Manwha Island**) atau long-press pil island.

> ⚠️ **Yang TIDAK bisa di-port tanpa root:** fitur Xposed yang menyentuh sistem
> ROM (iklan Weather, Fluid Cloud `com.oplus.metis`, theme store, input method,
> long-press menu desktop ColorOS) — semuanya butuh LSPosed. Modul Xposed asli
> tetap tersedia di `modules/` untuk perangkat **yang sudah di-root**.

**Build via GitHub Actions (tinggal klik):**
1. Push repo ini ke GitHub, buka tab **Actions** → **Manwha APK** → **Run workflow**.
2. Tunggu selesai, unduh APK dari bagian **Artifacts**.
3. (Opsional) Pasang secrets `KEYSTORE_BASE64` + `KEYSTORE_PASSWORD` + `KEY_ALIAS` + `KEY_PASSWORD` untuk APK release bertanda tangan; push tag `v*` untuk otomatis membuat GitHub Release berisi APK.

## Fitur tiap komponen

### 🚀 Manwha Launcher
Launcher berbasis gesture untuk Android:
- Buka aplikasi cepat lewat gesture yang bisa dikustomisasi
- App drawer, widget, profil, backup, badge notifikasi, dan lainnya
- 100% offline, privacy-first, Jetpack Compose
- Port dari Dragon Launcher 4.7.4 (versionCode 83), package `org.elnix.dragonlauncher`

### 🎨 Manwha ColorOS (modul)
Modul LSPosed untuk **ColorOS 17 / OnePlus** yang mengubah perilaku sistem yang "seharusnya bisa dikonfigurasi":
- 流体云 (Fluid Cloud) kustom, long-press menu desktop, sembunyikan aplikasi
- Sembunyikan iklan kartu Weather, iklan theme store
- 熄屏挂机 (fake screen-off), input-method unlock, tile USB debug, dan lainnya
- Scope 12 host (system, launcher, systemui, settings, weather, metis, dsb.)
- Port dari FKColorOS 1.6.2 (192), package `com.fr.colorostools`, minSdk 30, arm64-v8a

### 🏝️ Manwha Dynamic Island (modul)
Dynamic Island untuk **Samsung One UI** — pil di sekitar kamera yang membuka live cards:
- Live notifications sebagai cards (panggilan, musik, timer, navigasi, screen recording)
- Notifikasi biasa jadi cards (pesan, kode verifikasi, unduhan, status pengiriman)
- Musik player dengan waveform berwarna dari album art
- Aturan (rules) berbasis data untuk kartu pengiriman/ride/route
- Crash guard & settings app bergaya One UI
- Port dari dynamicisland 0.1.17 (versionCode 123), package `dev.android.dynamicisland`, minSdk 35

## Struktur repo

```
Manwha/
├── README.md                 ← kamu di sini
├── NOTICE.md                 ← atribusi pihak ketiga
├── LICENSE                   ← GPL-3.0 (untuk glue code Manwha)
├── docs/
│   ├── PORTING.md            ← provenance & perubahan porting
│   └── BUILD.md              ← cara build tiap komponen
├── scripts/
│   └── build-all.sh          ← build ketiga komponen sekaligus
├── launcher/                 ← Manwha Launcher + Island (satu APK, proyek Gradle mandiri)
│   └── core/services/island/ ←   Dynamic Island no-root + Layar Mati Palsu
├── modules/
│   ├── coloros/              ← modul ColorOS (proyek Gradle mandiri, butuh LSPosed/root)
│   └── dynamicisland/        ← modul Dynamic Island Xposed (proyek Gradle mandiri, butuh LSPosed/root)
└── .github/workflows/        ← CI + build APK gabungan (Manwha APK)
```

Tiap komponen adalah **proyek Gradle mandiri** (wrapper sendiri) karena memakai toolchain berbeda:

| Komponen | AGP | Kotlin | Gradle | JDK | SDK |
|---|---|---|---|---|---|
| launcher | 9.4.1 | 2.4.20 | wrapper proyek | 17+ | compileSdk 36+ |
| coloros | 9.5.3 | 2.5.0 | wrapper proyek | 21 | compileSdk/targetSdk 37, minSdk 30 |
| dynamicisland | 8.9.1 | Java 17 | 8.14.3 | 17 | compileSdk 36, minSdk 35 |

## Cara build

Lihat [`docs/BUILD.md`](docs/BUILD.md) untuk detail. Singkatnya:

```bash
# semua komponen
./scripts/build-all.sh

# atau per komponen
cd launcher && ./gradlew assembleDebug
cd modules/coloros && ./gradlew assembleDebug
cd modules/dynamicisland && ./gradlew assembleDebug
```

> Build membutuhkan Android SDK + akses internet ke google()/mavenCentral untuk dependensi.

## Cara pakai

### Tanpa root (APK gabungan)
1. Build APK via **GitHub Actions** (tab Actions → *Manwha APK* → *Run workflow*) atau `cd launcher && ./gradlew assembleDebug`.
2. Install APK **Manwha Launcher**, jadikan default home.
3. Buka **Manwha Island** dari app drawer → beri izin *overlay* + *akses notifikasi* → aktifkan island.
4. (Opsional) Tambah tile **Layar Mati Palsu** / **Manwha Island** di Quick Settings.

### Dengan root (modul Xposed, opsional)
1. **Manwha ColorOS** — untuk perangkat **ColorOS 17 / OnePlus**: install APK, aktifkan di LSPosed, centang scope yang disarankan (otomatis ter-precheck), reboot.
2. **Manwha Dynamic Island** — untuk perangkat **Samsung One UI (Android 15+)**: install APK, aktifkan untuk `com.android.systemui` di LSPosed, atur posisi pil di settings.

> Catatan: modul ColorOS dan Dynamic Island (Xposed) menargetkan ROM yang berbeda (ColorOS vs One UI). APK gabungan (launcher + island no-root) berjalan di semua perangkat Android 8.0+.

## Perubahan terhadap upstream (ringkas)

- Nama tampil aplikasi diubah: `Manwha Launcher`, `Manwha ColorOS`, `Manwha Dynamic Island` (package ID tetap sama dengan upstream).
- Media berat (demo GIF, screenshot, ikon) tidak disertakan — README upstream tetap menampilkan gambar via URL absolut.
- Struktur monorepo + dokumentasi + build script + CI ditambahkan oleh Manwha.

Detail lengkap: [`docs/PORTING.md`](docs/PORTING.md).

## Lisensi & Atribusi

- `launcher/` — **GPL-3.0**, © Elnix90 dan kontributor Dragon Launcher.
- `modules/dynamicisland/` — **MIT**, © 2026 sampple-korea.
- `modules/coloros/` — **upstream tanpa lisensi** (© Mubai-meng). Disertakan untuk keperluan pribadi/edukasi; semua hak tetap milik penulis asli. Jangan distribusikan ulang tanpa izin.
- Glue code Manwha (dokumentasi, skrip, CI) — **GPL-3.0**.

Lihat [`NOTICE.md`](NOTICE.md).

---

## English summary

**Manwha** is an Android customization suite combining three ported components in one monorepo:
a gesture launcher ported from [Dragon Launcher](https://github.com/Elnix90/Dragon-Launcher) (`launcher/`),
a ColorOS LSPosed module ported from [FKColorOS](https://github.com/Mubai-meng/FKColorOS) (`modules/coloros/`),
and a Samsung One UI Dynamic Island LSPosed module ported from [sampple-korea/dynamicisland](https://github.com/sampple-korea/dynamicisland) (`modules/dynamicisland/`).

**All-in-one APK (no root):** the launcher also ships `core/services/island/` — a
rootless re-implementation of the Dynamic Island (overlay pill + live cards,
music/notification/charging) and a fake screen-off feature ported from FKColorOS,
all bundled into a single APK. Build it with the **Manwha APK** GitHub Actions
workflow (Actions tab → Run workflow → download artifact). Xposed-only ROM hooks
cannot work without root and remain available as optional modules.

Each component is a standalone Gradle project with its own wrapper — see [`docs/BUILD.md`](docs/BUILD.md).
Provenance and porting changes are documented in [`docs/PORTING.md`](docs/PORTING.md).
Display names were rebranded to "Manwha …" while package IDs stay identical to upstream.
The ColorOS module's upstream has **no license** — it is included for personal/educational use only; all rights remain with the original author.
