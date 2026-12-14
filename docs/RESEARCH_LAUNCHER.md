# Manwha — Cari Launcher iOS + Dynamic Island + Lingkaran Geser (Tanpa Root)

Hasil pencarian GitHub, dicek **14 Desember 2026**. Semua repo di bawah ini
**open-source, tanpa root, tanpa Shizuku** — cukup izin normal Android:
*Notification Access*, *Display over other apps*, dan kadang *Accessibility*.

> Catatan jujur: di iPhone, Dynamic Island itu bagian sistem. Di Android,
> app pihak ketiga hanya bisa meniru lewat overlay (`TYPE_APPLICATION_OVERLAY`
> / Accessibility) yang melayang di sekitar lubang kamera. Tidak bisa
> mengganti lock screen / notification shade sistem secara penuh.

---

## Ringkasan cepat

| Kebutuhan | Repo paling cocok | Dynamic Island nyatu? | Lingkaran geser? | APK siap unduh? |
|---|---|---|---|---|
| **iOS launcher + Dynamic Island jadi satu** | `khadijahcollege-afk/infinix-ios27-launcher` | ✅ Ya, melayang di atas app lain | ❌ Belum | ✅ v0.14.0 (2,2 MB) |
| **Dynamic Island saja, paling lengkap/aktif** | `ajitpal/dynamic-island-android` | ✅ Ya (app terpisah, bukan launcher) | ❌ | ✅ v2.4.2 (2,7 MB) |
| **iOS launcher murni, paling rapi** | `jcbc03/ios-launcher` | ❌ (Control Center hanya di dalam launcher) | ❌ | ✅ v1.0.0 |
| **Launcher lingkaran melayang bisa digeser** | `NDeekshithaReddy/Circular-Launcher` | ❌ | ✅ 3 cincin, overlay bisa digeser ke mana-mana | ❌ Build sendiri |
| **Launcher utama bentuk lingkaran** | `Marco-Hazan/CircleLauncher` | ❌ | ✅ Ketuk lingkaran → cincin app, bisa drag/swap | ❌ via GitHub Actions |

**Belum ada satu repo yang menggabungkan ketiganya sekaligus.**
Yang paling dekat adalah **iOS 27 Launcher** (launcher iOS + island).
Fitur lingkaran melayang bisa ditambahkan dari Circular-Launcher —
keduanya sama-sama pakai overlay `SYSTEM_ALERT_WINDOW`.

---

## 1. iOS 27 Launcher — launcher iOS + Dynamic Island jadi satu ⭐

- **Repo:** https://github.com/khadijahcollege-afk/infinix-ios27-launcher
- **Isi:** tampilan iOS 27 (Liquid Glass, Smart Stack widget, App Library,
  Control Center, ikon squircle 4 mode: Default/Dark/Clear/Tinted),
  **plus Dynamic Island** — popup melayang di atas WhatsApp/game/browser
  saat notifikasi masuk (mode: Popup / Selalu / Off). Island-nya sengaja
  melayang *di bawah* status bar agar tidak menutupi kamera punch-hole.
- **Teknologi:** Kotlin 2.0 + Jetpack Compose, MIT, minSdk 29 (Android 10+),
  targetSdk 35. `NotificationListenerService` + `WindowManager` overlay.
- **Tanpa root/Shizuku:** ditegaskan di README dan kode
  (`FreezerManager.kt`: "TANPA Shizuku"). Fitur Freezer-nya meniru XOS
  Freezer Infinix lewat saklar Disable sistem — repo ini memang dibuat
  untuk Infinix Note 12 (XOS/Android 13), tapi jalan juga di Android 10+.
- **APK siap:** di folder `dist/iOS27Launcher-v0.14.apk` dan di Releases.
  Hash SHA-256 sudah diverifikasi cocok dengan README repo:
  `53e7d8b0fd3ad3c51a05641fd92cf93be3195cedd847ce7e79cecf7a07347031`
- **Kelemahan:** 0 bintang, dibuat satu orang (22 Okt 2026), ditandatangani
  debug keystore bawaan repo, meminta `QUERY_ALL_PACKAGES` + `INTERNET`
  (cuaca dari Open-Meteo). Untuk HP non-Infinix bagian Freezer XOS-nya
  tidak relevan — sisanya tetap berfungsi sebagai launcher iOS.

```bash
git clone https://github.com/khadijahcollege-afk/infinix-ios27-launcher.git
cd infinix-ios27-launcher
# Butuh JDK 17 + Android SDK 35
./gradlew assembleRelease
```

## 2. Dynamic Island for Android — island terpisah, paling aktif ⭐

- **Repo:** https://github.com/ajitpal/dynamic-island-android
- **Isi:** Dynamic Island untuk semua Android 12+ (punch-hole/notch):
  musik, panggilan (bisa jawab/tolak dari island), timer, preview pesan
  + balas cepat inline, navigasi/ojek/pengiriman (Live Updates Android 16),
  charging, senter, dll. Ada mode kalibrasi agar pas dengan lubang kamera.
- **Kenapa bagus:** paling baru & teraktif dari semua yang dicari
  (push terakhir 12 Des 2026, rilis v2.4.2), 22 bintang, MIT, dan app
  utamanya **tidak punya izin INTERNET sama sekali** (privasi). APK 2,7 MB
  di GitHub Releases + modul opsional (Calendar, Weather, Scanner, dll).
- **Bukan launcher** — ini app pendamping. Pasangan yang masuk akal:
  pakai launcher iOS no. 3 + island ini.
- **Setup:** izinkan *Notification access* + *Accessibility service*.
  Di Android 13+ app dari file sering diblokir ("restricted settings") —
  buka App info → ⋮ → *Allow restricted settings*, atau via adb:
  `adb shell appops set com.ajit.dynamicisland ACCESS_RESTRICTED_SETTINGS allow`

```bash
git clone https://github.com/ajitpal/dynamic-island-android.git
cd dynamic-island-android
./gradlew assembleDebug
```

## 3. iOS Launcher (jcbc03) — launcher iOS murni paling lengkap

- **Repo:** https://github.com/jcbc03/ios-launcher
- **Isi:** grid squircle ala iOS (diatur 3–6 kolom), dock frosted-glass,
  jiggle mode (geser antar-halaman/dock, buat folder), App Library,
  Spotlight (swipe bawah), Control Center (swipe kanan-atas),
  Notification Center (swipe kiri-atas), widget asli via AppWidgetHost,
  ikon pack, APK rilis hanya ±2 MB.
- **Batasnya:** Control/Notification Center hanya hidup *di dalam*
  launcher, tidak melayang di atas app lain — jadi tidak ada Dynamic
  Island di sini. Lisensi OFL-1.1 (font Inter).
- MinSdk 26 (Android 8+), Kotlin + Compose, rilis v1.0.0 (30 Okt 2026).

Alternatif iOS launcher lain yang juga ketemu (semua Kotlin/Compose, tanpa root):

| Repo | Terakhir push | Catatan |
|---|---|---|
| https://github.com/egip31/ios-launcher | 28 Apr 2026 | Versi awal iOS 18-style; yang paling awal/paling sederhana |
| https://github.com/matiassoto510-ui/ios-style-launcher | 25 Nov 2026 | Ada App Library, widget, mode kunci device-owner (opsional) |
| https://github.com/rupta1/iOS-Launcher | 20 Nov 2026 | Control Center digambar ulang mirip iOS, ikon iOS 18 |
| https://github.com/arrowloki/poco-ios-launcher | 4 Nov 2026 | Dioptimalkan khusus POCO/Xiaomi |

## 4. Launcher lingkaran yang bisa digeser-geser

### 4a. Circular-Launcher — lingkaran melayang di atas semua app ⭐

- **Repo:** https://github.com/NDeekshithaReddy/Circular-Launcher
- **Isi:** 3 cincin konsentris berisi ikon app; **drag untuk memutar
  cincin**, dan **seluruh launcher-nya bisa digeser/dipindah ke mana saja
  di layar** (overlay lewat Foreground Service + `WindowManager
  TYPE_APPLICATION_OVERLAY`). Ketuk ikon untuk membuka app.
- Java, MIT, minSdk 26 / targetSdk 35. Belum ada APK rilis —
  build sendiri dengan Android Studio / `./gradlew assembleDebug`.
- Terakhir push 23 Des 2025, 6 file sumber. Video demo ada di README repo.

### 4b. CircleLauncher — lingkaran sebagai launcher utama

- **Repo:** https://github.com/Marco-Hazan/CircleLauncher
- **Isi:** homescreen hitam dengan lingkaran-lingkaran grup. Ketuk lingkaran
  → membuka cincin berisi maks. 8 app. Tekan lama + drag ke lingkaran lain
  untuk menukar, tekan lama tanpa gerak untuk ganti nama/warna/hapus.
- Kotlin (3 file, ±1.100 baris), terdaftar sebagai HOME launcher.
  Push terakhir 6 Des 2026. Tidak ada rilis APK — README-nya menyarankan
  build lewat GitHub Actions (artifact `CircleLauncher-apk`, ±5 menit).

### 4c. AssistiveTouch — bola melayang gaya iOS (bonus)

- **Repo:** https://github.com/akashgupta0001/AssistiveTouch
- Tombol melayang translusen yang **bisa digeser ke mana saja**, nempel ke
  tepi layar, meredup saat idle. Ketuk → menu Notifikasi, Control Centre,
  Screenshot, Home, Recents, senter, dll. (bukan daftar app lingkaran).
  Build APK via GitHub Actions.

---

## Cara pasang (semua tanpa root)

1. Unduh APK dari **Releases** repo (atau build dari kode, lihat perintah
   `git clone` di atas — butuh JDK 17 + Android SDK 34/35).
2. Pasang APK (izinkan "install from unknown source" bila diminta).
3. Jadikan launcher utama: **Settings → Apps → Default apps → Home app**,
   atau tekan tombol Home lalu pilih app-nya → *Always*.
4. Izinkan sekali ini:
   - **Notification Access** — untuk badge, Notification Center, Dynamic Island.
   - **Display over other apps** — agar island / lingkaran melayang tampil
     di atas aplikasi lain.
   - **Accessibility** — khusus Dynamic Island by AjitPal (no. 2).
5. HP Android 13+ yang saklarnya abu-abu: App info → ⋮ → *Allow restricted settings*.
6. Agar tidak dimatikan baterai-saver OEM (XOS/HyperOS/One UI): set baterai
   app ke **Unrestricted** dan izinkan autostart. Island sistem bawaan HP
   (mis. Hyper Island di HyperOS) matikan per-app supaya tidak dobel.

## Rekomendasi saya

- **Mau langsung pakai, semua jadi satu:** pasang **iOS 27 Launcher (no. 1)**.
- **Mau Dynamic Island paling bagus + launcher iOS rapi:** kombinasi
  **no. 2 (AjitPal) + no. 3 (jcbc03)** — dua APK terpisah, sama-sama tanpa root.
- **Mau lingkaran geser-geser:** **Circular-Launcher (4a)** untuk lingkaran
  melayang, atau CircleLauncher (4b) kalau lingkaran mau jadi homescreen utama.
- **Mau proyek dibangun/digabung di repo ini:** kabari saja — langkah teknisnya
  adalah memindahkan overlay lingkaran dari 4a ke dalam launcher no. 1
  (keduanya sudah pakai `SYSTEM_ALERT_WINDOW` + `WindowManager` yang sama).
