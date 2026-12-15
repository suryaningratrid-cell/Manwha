# Manwha Launcher 0.3.0

Satu aplikasi Android (tanpa root) yang menggabungkan:

1. **Launcher iOS 27** — home screen squircle, dock kaca, App Library, Spotlight/search, badge notifikasi;
2. **Dynamic Island** — pill hitam melayang di bawah status bar (tidak menutupi kamera), muncul di atas aplikasi lain saat notifikasi masuk. Mode: Popup / Selalu / Mati. Gaya kedua: **Fluid Glow** ala Fluid Cloud ColorOS;
3. **ColorOS 17 style (Living Flow)** — mode gaya kedua di app yang sama: Living Clock tipis besar, dock capsule bercahaya, island luminous, dan Flexible Feedback (ikon memampat-membal saat ditekan);
4. **Launcher lingkaran melayang** — bola lingkaran yang bisa digeser ke mana saja (nempel tepi layar), ketuk untuk membuka menu 3 cincin aplikasi yang bisa diputar;
5. **Control Center dengan animasi bintang** — saat Control Center dibuka (swipe bawah dari kanan atas, atau tombol "Kontrol ★"), latar langit malam ala HarmonyOS berkelip: 3 lapisan bintang twinkle + bintang jatuh. Implementasi Canvas orisinal;
6. **Gaya Circle** — layar hitam ala CircleLauncher: lingkaran grup berwarna, ketuk membuka cincin maks. 8 app, tahan lama lingkaran tengah untuk menambah app, tahan lama app untuk memindah/keluarkan, tahan lama lalu geser lingkaran untuk menukar;
7. **Snap Key perangkat lunak + layar kunci gaya + saran pintar** — konsep dari README repo `Feenna0ss/Coloros-17-launcher-for-any-android` (repo itu hanya README tanpa kode — lihat `AUDIT.md` addendum): sheet Snap Key (tile Control Center / tahan bola lingkaran), layar kunci gaya dengan jam berganti (ColorOS/iOS/klasik), dan baris saran app sesuai waktu di halaman pertama;
8. **One UI style** — gaya keempat: header kartu widget One UI, latar biru, grid standar 4×5, dock kaca, label di bawah ikon. Traits dari halaman resmi Samsung (kurva/blur/widget konsisten), diimplementasikan orisinal;
9. **Tema ColorOS kedua (ColorOS 16-inspired) + aksen & ikon** — gaya kelima dengan palet aksen (Sistem Material You / Biru / Mint / Violet / Pink / Oranye / Langit / Netral), bentuk ikon Squircle/Rounded/Lingkaran, label aplikasi bisa dimatikan, dan mode ikon monokrom. Traits diaudit dari repo ColorOS 16-inspired di GitHub, kode tetap orisinal (repo itu tanpa lisensi);
10. **Aktif sebagai launcher utama** — tombol "Jadikan launcher utama" memakai `RoleManager` resmi Android (dan tombol Home langsung membuka app ini setelah dipilih).

Semua itu digabung **setelah audit GitHub** — bukan asal buat.
Alasan tiap keputusan, repo yang ditolak (mis. APK ColorOS 17 binary tanpa
source/lisensi **tidak** disisipkan), dan batas jujurnya ada di
**[`AUDIT.md`](AUDIT.md)**. Riset launcher sebelumnya:
[`docs/RESEARCH_LAUNCHER.md`](docs/RESEARCH_LAUNCHER.md) ·
Atribusi: [`THIRD_PARTY.md`](THIRD_PARTY.md) · Lisensi app ini: MIT.

> Manwha Launcher adalah proyek komunitas independen. Bukan produk resmi
> Apple, OPPO, Samsung, atau Huawei, dan tidak mengandung kode/ikon/font mereka.
> "ColorOS 17", "ColorOS 16", "One UI", dan "HarmonyOS" di sini adalah nama gaya visual yang
> diimplementasikan ulang dari nol berdasarkan dokumentasi publik.

## Cara memakai (semua tanpa root)

1. Pasang APK (build di bawah / artifact GitHub Actions).
2. Buka app → ketuk **"Aktifkan launcher utama"** (dialog sistem Android),
   atau tekan tombol Home lalu pilih **Manwha Launcher → Always**.
3. Di Pengaturan app, izinkan:
   - **Notification Access** — isi notifikasi, badge, Dynamic Island;
   - **Display over other apps** — island melayang di atas app lain + bola lingkaran.
4. Android 13+: bila saklar abu-abu karena "restricted settings", buka
   App info → ⋮ → **Allow restricted settings**.
5. Biar tidak dibunuh battery-saver (XOS/HyperOS/One UI): set baterai app
   ke **Unrestricted** + izinkan autostart. Matikan island sistem OEM
   (mis. Hyper Island) per-app agar tidak dobel.

Gesture: swipe bawah dari **kanan atas** = Control Center (bintang!),
dari **kiri atas** = Notifikasi. Semua fitur juga bisa diketuk dari
baris tombol bawah (Lingkaran / Cari / Kontrol ★ / Setelan), jadi tidak
wajib hafal gesture.

## Build

Butuh JDK 17 + Android SDK 35. Cara termudah: push ke GitHub lalu buka
tab **Actions → Build Manwha Launcher APK → ManwhaLauncher-debug-apk**
(workflow ada di `.github/workflows/build.yml`).

Build lokal:

```bash
git clone https://github.com/suryaningratrid-cell/Manwha.git
cd Manwha
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Teknologi: Kotlin 2.0.20 · Jetpack Compose (BOM 2024.09.00) · AGP 8.5.2 ·
Gradle 8.9 · minSdk 29 (Android 10) · targetSdk 35 — kombinasi versi yang
terbukti ter-compile di repo acuan audit (`jcbc03/ios-launcher`,
`khadijahcollege-afk/infinix-ios27-launcher`).

Struktur kode:

```
app/src/main/java/com/manwha/launcher/
├── MainActivity.kt                  HOME launcher activity
├── data/  AppRepository, Prefs      daftar app, gaya, favorites lingkaran
├── island/ IslandStore, IslandNotificationListener   Dynamic Island (overlay)
├── circle/ CircleBubbleService, CircleMenuActivity   bola geser + menu cincin
├── ui/    LauncherRoot, ControlCenter, StarfieldCanvas,
│          CircleMenuScreen, SettingsScreen
└── util/  SystemHelpers             RoleManager HOME, izin-izin
```

## Batas yang jujur (bukan janji palsu)

- Wi-Fi/Bluetooth/mode pesawat di Control Center **membuka panel sistem**
  — Android modern melarang app biasa men-toggle langsung. Senter sungguhan
  bisa (CameraManager). Slider kecerahan mengatur jendela launcher;
  kecerahan global butuh izin "Ubah setelan sistem".
- Lock screen, shade notifikasi sistem, dan status bar sistem tidak bisa
  diganti app pihak ketiga; Control Center & Notifikasi Manwha hidup di
  dalam launcher + tombolnya.
- Dynamic Island tahap ini menampilkan notifikasi terbaru & jumlahnya.
  Roadmap tahap 2 (dari audit AjitPal): kontrol musik/media session,
  panggilan, timer, dan balasan cepat.
- Belum ada: folder drag-and-drop di gaya iOS/ColorOS (gaya Circle punya grupnya sendiri), AppWidgetHost widget asli, jiggle mode.
  Itu tahap 2 — sengaja tidak diklaim selesai sebelum teruji di HP fisik.
- Di HP yang menjalankan **ColorOS 17 asli**, sistem Oppo diketahui
  menahan launcher pihak ketiga sesaat saat gesture Home (lihat audit
  `homesnap`); itu perilaku sistem, bukan bug app ini.

## Roadmap tahap 2

Folder di gaya iOS/ColorOS (termasuk folder besar ala ColorOS/Harmony), widget asli via
AppWidgetHost, island kaya (musik/panggilan/timer), wallpaper picker,
icon pack, gesture mapping.
