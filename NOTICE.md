# NOTICE — Atribusi Pihak Ketiga

Proyek **Manwha** menyertakan kode dari proyek-proyek open source berikut.
Masing-masing komponen mempertahankan lisensi upstream-nya sendiri.

---

## 1. Dragon Launcher (`launcher/`)

- **Upstream:** https://github.com/Elnix90/Dragon-Launcher
- **Commit yang di-port:** `fcd81c31069ea92f30f9fab9dd59642623ada43d` (2026-12-15)
- **Versi:** 4.7.4 (versionCode 83)
- **Lisensi:** GNU General Public License v3.0 (lihat `launcher/LICENSE`)
- **Hak cipta:** © Elnix90 dan kontributor Dragon Launcher
- **Perubahan di port ini:** nama tampil aplikasi → "Manwha Launcher"; media berat tidak disertakan; README diberi banner port. Lihat `docs/PORTING.md`.

Karena GPL-3.0 bersifat copyleft, distribusi gabungan yang memuat komponen ini
harus memenuhi ketentuan GPL-3.0 untuk kodenya (source tersedia di repo ini).

## 2. FKColorOS (`modules/coloros/`)

- **Upstream:** https://github.com/Mubai-meng/FKColorOS
- **Commit yang di-port:** `204da9cca7538e38ad222baea470859aa51bdec6` (2026-12-10)
- **Versi:** 1.6.2 (192)
- **Lisensi:** ⚠️ **Upstream tidak mencantumkan lisensi apa pun.**
- **Hak cipta:** © Mubai-meng (semua hak tetap milik penulis asli)
- **Perubahan di port ini:** nama tampil aplikasi → "Manwha ColorOS"; README diberi banner port.

**Peringatan:** Tanpa lisensi, secara hukum tidak ada izin redistribusi.
Komponen ini disertakan dalam Manwha untuk keperluan pribadi/edukasi.
Jika Anda mendistribusikan repo ini, minta izin penulis asli terlebih dahulu
atau keluarkan komponen ini dari distribusi Anda.

## 3. dynamicisland (`modules/dynamicisland/`)

- **Upstream:** https://github.com/sampple-korea/dynamicisland
- **Commit yang di-port:** `0d52b9de77a64cbd6e073d688b240efba6a50643` (2026-12-04)
- **Versi:** 0.1.17 (versionCode 123)
- **Lisensi:** MIT License (lihat `modules/dynamicisland/LICENSE`)
- **Hak cipta:** © 2026 sampple-korea
- **Perubahan di port ini:** nama tampil aplikasi → "Manwha Dynamic Island"; README diberi banner port.

## Xposed API

- `modules/dynamicisland/app/libs/xposed-api-82.jar` — API Xposed (LSPosed), disertakan sebagai `compileOnly` oleh upstream dynamicisland.
- `modules/coloros` memakai libxposed API 102 sebagai dependensi build.

## Glue code Manwha

Dokumentasi root (`README.md`, `docs/`, `NOTICE.md`), `scripts/`, dan `.github/workflows/`
ditulis untuk proyek Manwha dan dilisensikan **GPL-3.0** (lihat `LICENSE`).

**Manwha Island** (`launcher/core/services/island/`) — implementasi no-root
Dynamic Island + Layar Mati Palsu yang ditulis ulang dari nol untuk Manwha
(GPL-3.0), terinspirasi tampilan dan perilaku modul `sampple-korea/dynamicisland`
(MIT) dan fitur 熄屏挂机 FKColorOS. Tidak ada kode sumber upstream yang disalin
ke dalamnya.
