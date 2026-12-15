# Audit sebelum membangun — Manwha Launcher (1 aplikasi)

Tanggal audit: **14 Desember 2026**. Prinsip: **tidak asal buat** —
setiap fitur di bawah punya bukti dari GitHub/resmi, dan yang tidak
terbukti/lisensinya tidak jelas **ditolak** (bukan diam-diam disalin).

Yang diminta digabung jadi 1 aplikasi:
1. Launcher iOS + Dynamic Island (tanpa root)
2. Launcher lingkaran melayang yang bisa digeser ke mana saja
3. ColorOS 17 launcher di-"port" jadi satu + bisa jadi launcher utama
4. Animasi bintang-bintang gaya HarmonyOS saat Control Center dibuka

---

## A. Audit HarmonyOS + animasi bintang Control Center

### Yang ditemukan di GitHub
| Repo | Fakta (cek API GitHub 14 Des 2026) | Vonis |
|---|---|---|
| `ClosedHarmony/harmirror` | Fork scrcpy untuk mirroring; bukan launcher/animasi UI | Tidak relevan |
| `alejandrosanchezcabana/ControlCenter` → pindah ke `ThreefoldLauncher` | Launcher minimalis (teks, widget stack, RSS), Apache-2.0, nama "ControlCenter" tapi **tidak ada animasi bintang** | Konsep widget-stack saja |
| `triagesouth/MyAndroid` | 66 file Kotlin, gaya iPhone, Control Center swipe; **tanpa lisensi** di GitHub | Referensi konsep, kode tidak dipakai |
| Video "HarmonyOS NEXT Control Center Animation" (YouTube) | Ada animasinya, **tidak ada kode sumbernya** | Tidak bisa di-port |

### Kesimpulan audit Harmony ❌ tidak ada kode yang bisa diambil
Tidak ditemukan repo Android yang mengimplementasikan "animasi bintang
saat Control Center dibuka" ala HarmonyOS. Yang terdokumentasi dari
HarmonyOS NEXT (Wikipedia): bahasa desain "Harmonious aesthetics" —
kaca/blur/glow spasial, folder yang bisa diperbesar langsung berisi app,
dan *service card* (widget) yang bisa ditumpuk.

**Keputusan:** animasi bintang dibuat **orisinal dengan Compose Canvas**
— 3 lapisan bintang (kecil/sedang/besar) berkelap-kelip (twinkle),
bergerak naik perlahan (parallax drift), sesekali bintang jatuh
(shooting star), bintang besar berbentuk sparkle 4-sisi. Pola lapisan
bintang ini pola umum animasi (mis. komponen StarsBackground publik
memakai 3 lapisan 1–3px + mode *reduced motion*), jadi kita terapkan
versi Android-nya sendiri + saklar on/off di Pengaturan dan menghormati
skala animasi sistem (`Settings.Global.ANIMATOR_DURATION_SCALE = 0`).
Ini **terinspirasi**, bukan klaim sebagai port HarmonyOS resmi.

## B. Audit ColorOS 17 di GitHub

### Fakta resmi ColorOS 17 (Oppo, Okt 2026)
Bahasa desainnya **Living Flow Design**, tiga unsur:
- **Luminous Effect** — material translusen, cahaya lembut mengikuti sentuhan; Fluid Cloud (capsule live-activity ala Dynamic Island) lebih transparan dengan highlight tepi + glow;
- **Fluid Motion** — elemen menyatu/bertransformasi antar-state; **Living Clock** bisa digeser & diubah ukuran, mengalir dari AOD → lock screen → home screen;
- **Flexible Feedback** — tombol/ikon *memampat-membal* (squash & rebound) mengikuti kecepatan gesture, plus haptik.

Sumber: OPPO Global "ColorOS 17: Flow Everywhere" & liputan rilisnya.

### Repo GitHub yang diklaim ColorOS 17/16 — hasil audit per repo
| Repo | Fakta | Vonis |
|---|---|---|
| `h21975340-creator/Color-os-17-launcher` | ⭐78, isi repo **hanya 1 APK binary 11 MB, 0 file kode, tanpa lisensi**; sumber disebut dari TikTok `kyyrick_tech` | ❌ **Ditolak di-embed** — tidak ada source/lisensi, APK tak dikenal tidak boleh disisipkan ke aplikasi kita |
| `kirilltitov777z-dotcom/MyLauncher` | Menggabungkan Expressive Launcher (MIT) + APK ColorOS 17 di atas **sebagai file terpisah**; CREDITS.md-nya sendiri menulis: *"mengintegrasikan APK ini secara teknis tidak mungkin — ia contoh terpisah"* | ✅ Bukti pola benar: binary tak berlisensi **tidak** dicampur kode MIT |
| `Feenna0ss/Coloros-17-launcher-for-any-android` | ⭐2, repo hanya berisi README.md, 0 kode | ❌ Vapor/concept saja |
| `hussein0-ux/FlowLauncher` | 1 file Kotlin 604 baris (Views), gaya ColorOS 17: jam tipis besar, dock kaca, drawer blur; tanpa lisensi | Referensi ciri visual saja |
| `minegamer9099-creator/Mlaucher` | Views/RecyclerView + `FluidCloudService` (overlay capsule ala Fluid Cloud Oppo); tanpa lisensi, README mengaku belum ter-compile di lingkungannya | Referensi pola Fluid Cloud saja |
| `marcosabelino039-beep/...ColorOS-16` | Klaim v0.6.0 lengkap, tapi source di repo hanya 1 file 885 baris di folder tersembunyi `.launcher-overrides/`; tanpa lisensi | Referensi izin tidak ada → tidak disalin |
| `zerodotx/LiteHome` | Kecil (242 baris), MIT, tanpa izin runtime — terlalu minimal untuk jadi basis | Pola `<queries>`-nya saja |
| `iput-object/Oplus-Launcher` | Saat dicek ulang repo **tidak ditemukan lagi**; isinya module Magisk **root** berisi APK Oppo proprietary | ❌ Ditolak: butuh root + binary proprietary |
| `mostrowski123/homesnap` | Bukan launcher: tool Shizuku untuk menghilangkan delay gesture Home di ColorOS 17 asli | ⚠️ Info penting: di HP ColorOS 17 asli, launcher pihak ketiga bisa kena delay animasi Home dari sistem |
| `kotlalipopus/Expressive-launcher` | ⭐59, MIT, 87 file Kotlin, push hari ini (14 Des 2026), Liquid Glass Material 3 | Basis legal ada, tapi 87 file terlalu besar untuk digabung buta tanpa SDK lokal |

### Kesimpulan audit ColorOS ✅ port *bahasa desain*, ❌ bukan port APK
"Port ColorOS 17" yang sah & teknis mungkin adalah **mengimplementasikan
Living Flow Design secara orisinal** sebagai mode gaya kedua:
Living Clock tipis-besar, dock capsule melayang dengan tepi bercahaya,
Fluid Cloud glow pada island, dan Flexible Feedback (ikon memampat-membal
saat ditekan). APK Oppo/ColorOS asli tidak bisa dan tidak boleh
di-port ke dalam aplikasi pihak ketiga (binary proprietary, tanpa lisensi).

## C. Audit 3 fitur sebelumnya (untuk digabung)

| Fitur | Repo sumber (lisensi) | Cara gabung yang dipilih | Alasan |
|---|---|---|---|
| iOS launcher + island | `khadijahcollege-afk/infinix-ios27-launcher` (MIT, Kotlin Compose) | Tulis ulang pola terbuktinya di package kita: Activity HOME + `NotificationListenerService` + overlay `TYPE_APPLICATION_OVERLAY` yang melayang di bawah status bar | Pola kecil (listener ±225 baris), terbukti jalan tanpa root; menulis ulang menghindari menyalin 2.800 baris kode orang lain mentah-mentah |
| Dynamic Island lengkap | `ajitpal/dynamic-island-android` (MIT, ⭐22, push 12 Des 2026) | **Tidak** di-graft (51 file + Accessibility service + sistem modul — terlalu besar & risiko konflik). Kita ambil pola standarnya (listener+overlay) untuk fase 1; musik/panggilan/timer = roadmap fase 2 | Menghindari dua Accessibility service tabrakan |
| iOS launcher rapi | `jcbc03/ios-launcher` (OFL-1.1 font, rilis v1.0.0) | Acuan kelengkapan fitur (jiggle/folder/widget = roadmap), tidak disalin | Lisensi font saja; kode launcher-nya tidak ada island melayangnya |
| Lingkaran geser | `NDeekshithaReddy/Circular-Launcher` (MIT, Java, CustomView + Foreground Service overlay) & `Marco-Hazan/CircleLauncher` (Kotlin, tanpa lisensi) | Implementasi ulang: bubble melayang (Service `WindowManager`, bisa digeser & nempel tepi, ketuk membuka) + menu cincin 3 lapis yang bisa diputar pakai drag (Compose Canvas) | Java↔Compose beda stack; pola overlay-nya sama persis dengan island, jadi satu izin melayani dua fitur |

## D. Keputusan arsitektur final (hasil audit)

Satu aplikasi baru yang bersih — `com.manwha.launcher` — Kotlin + Jetpack
Compose, mengikuti stack yang **terbukti ter-compile** di repo
`jcbc03/ios-launcher` & `khadijah.../infinix-ios27-launcher`:
AGP 8.5.2 · Kotlin 2.0.20 · Compose BOM 2024.09.00 · Gradle 8.9 ·
compileSdk/targetSdk 35 · minSdk 29. Sandbox ini tidak punya Java/Android
SDK, jadi build diverifikasi lewat **GitHub Actions** (workflow di repo),
bukan dikarang hasilnya.

- **Launcher utama aktif:** `MainActivity` didaftarkan sebagai HOME
  (`MAIN + HOME + DEFAULT`) **dan** ada tombol resmi `RoleManager.ROLE_HOME`
  + fallback `ACTION_HOME_SETTINGS` untuk menjadikannya launcher default
  dari dalam app (onboarding + Pengaturan). Ini satu-satunya cara legal
  Android — app tidak bisa memaksa dirinya jadi default.
- **Tanpa root:** izin yang dipakai hanya Notification Access, Display
  over other apps, dan foreground-service `specialUse` untuk bubble.
  Tidak ada Shizuku/Magisk/su di kode.
- **Batas jujur Android:** Wi-Fi/Bluetooth/Airplane di Control Center
  membuka panel sistem (Android modern melarang toggle langsung oleh
  app biasa); lock screen & shade sistem tidak diganti; di HP ColorOS 17/
  HyperOS asli island sistem OEM bisa muncul bersaing (matikan per-app).

Detail atribusi: lihat `THIRD_PARTY.md`.


---

## Addendum audit v0.2 (14 Des 2026) — Feenna ColorOS 17 + CircleLauncher

### Feenna0ss/Coloros-17-launcher-for-any-android (tautan khusus dari user)
Cek ulang GitHub API 14 Des 2026: repo dibuat & terakhir push 7 Des 2026,
⭐2, ukuran 2 KB, **isi tepat 1 file: `README.md` (1.055 byte), 0 file kode,
tanpa lisensi**. Seluruh klaimnya hanya berupa teks README:
"Snap Key quick-action triggers", "Custom lock screen clocks & widgets",
"Smart AI home screen features", "Authentic ColorOS 17 settings UI".
**Tidak ada yang bisa di-port secara kode** — maka keempat konsep itu
diimplementasikan orisinal di v0.2:

| Klaim README Feenna | Implementasi orisinal v0.2 | Batas jujur |
|---|---|---|
| Snap Key quick-action triggers | Sheet **Snap Key** perangkat lunak (tile di Control Center + tahan-tekan bola lingkaran melayang) berisi trigger Kamera/Senter/Lingkaran/Cari/Kontrol/Layar Kunci/Pengaturan | App pihak ketiga tidak bisa menyadap tombol hardware Snap Key fisik; yang dibuat adalah tombol perangkat lunaknya |
| Custom lock screen clocks & widgets | **Layar kunci gaya** di dalam launcher: 3 gaya jam (ColorOS tipis / iOS tebal / klasik, bisa diganti dengan ketukan), kartu baterai+tanggal, pintasan Telepon/Kamera, geser ke atas untuk membuka. Gaya jam tersimpan di prefs | Android memiliki secure lock screen sistem — app biasa tidak bisa menggantinya; ini overlay launcher, bukan bypass PIN/biometrik |
| Smart AI home screen features | Baris **"Untuk kamu · saran saat ini"** di halaman pertama: heuristik waktu-aktif di perangkat (pagi/siang/sore/malam) memilih app jam/kalender/chat/kamera/musik yang terpasang | Bukan AI/cloud dan tanpa izin usage-stats — murni aturan lokal dari nama package + jam |
| Authentic ColorOS 17 settings UI | Pengaturan menyesuaikan latar dengan gaya terpilih (ColorOS: biru luminous, Circle: hitam pekat) + kartu gaya yang sama | Bukan reproduksi UI proprietary OPPO; hanya adaptasi tema orisinal |

### Marco-Hazan/CircleLauncher ("circle launcher kamu gabungkan")
Fakta: Kotlin, 3 file (1.102 baris), push 6 Des 2026, **tanpa lisensi**
(→ kode tidak disalin). Konsepnya diimplementasikan ulang sebagai
**gaya home ketiga "Circle"** di app yang sama:
layar hitam + jam (ketuk = alarm), lingkaran grup berwarna dengan label,
ketuk lingkaran membuka **cincin maks. 8 app** di sekeliling lingkaran
tengah, **tahan lama lingkaran tengah** untuk menambah banyak app sekaligus
(picker multi-pilih + pencarian), **tahan lama app di cincin** untuk
mengeluarkan/memindahkannya ke grup lain, **tahan lama tanpa bergerak**
pada lingkaran untuk ganti nama/warna/hapus grup, **tahan lama lalu geser**
lingkaran ke lingkaran lain untuk menukar posisi, bar bawah
Telepon (kiri) / Opsi (tengah) / Kamera (kanan). Grup tersimpan sebagai
JSON di SharedPreferences (model datanya konsep umum, kode orisinal).


---

## Addendum audit v0.3 (14 Des 2026) — bukti sumber ColorOS, tema ColorOS kedua, One UI

### Dari mana tema ColorOS 17 kita? (bukan karangan)
Sumbernya halaman **resmi OPPO** tentang ColorOS 17:
- https://www.oppo.com/en/newsroom/stories/oppo-color-os-17-smooth/
- https://www.oppo.com/en/newsroom/press/oppo-color-os-17/

Traits yang diambil dari halaman itu dan sudah diimplementasikan orisinal:
**Living Flow Design** = Luminous Effect (translusensi lembut, cahaya mengikuti sentuhan),
Fluid Motion (**Living Clock** yang bisa berubah ukuran/posisi mengikuti state),
Flexible Feedback (elemen memampat-membal mengikuti kecepatan gesture), dan
**Fluid Cloud** (kapsul progresi bercahaya di musik/alarm/panggilan).
Tidak ada kode/aset proprietary OPPO yang disalin; istilah publik ini ditulis ulang
dengan kata-kata & kode sendiri. Repo `Feenna0ss` hanya README (0 kode) — bukan sumber tema ini.

### Apa tema ColorOS lain di GitHub? Ada — dan traits-nya ditambahkan sebagai gaya ke-5
| Repo | Fakta audit | Keputusan |
|---|---|---|
| `marcosabelino039-beep/Android-launcher-inspired-by-OPPO-ColorOS-16` (Kotlin/Compose, ColorOS 16-inspired, v0.6 claim) | Tanpa lisensi; source sangat kecil (1 file Kotlin) — **kode tidak disalin** | Traits generiknya diimplementasikan orisinal sebagai gaya **ColorOS 16 (tema kedua)**: palet aksen (mint/biru/violet/pink/oranye/netral), bentuk ikon squircle/rounded/lingkaran, label bisa dimatikan, grid/dock dapat diatur palsu lewat Pengaturan |
| `creolben/Oppo_N6_Louncher` (Flutter/Dart, tanpa lisensi) | Aksen mengikuti palet Material You sistem (`system_accent*`, API 31+) | Konsepnya diimplementasikan orisinal: aksen "Sistem" = `android.R.color.system_accent1_200` via `resolveAccentColor()` |
| `educasag83/gpt` (CALMA icon packs ColorOS 16) | Icon pack monokrom, bukan launcher | Trait monokrom diimplementasikan orisinal: bitmap ikon diubah grayscale di perangkat (`toMonochrome()`) |
| `Xposed-Modules-Repo/moe.shiomi.hometint` | Module LSPosed/Xposed | ❌ Ditolak: butuh framework root-adjacent, melanggar syarat tanpa root |

### One UI (gaya ke-4)
| Kandidat | Lisensi GitHub API | Keputusan |
|---|---|---|
| `SysAdminDoc/one-ui-home-clone` (Kotlin/Compose, ⭐7, 54 file .kt) | MIT | **Tidak di-graft**: butuh API 37 & stack besar — cukup jadi bukti clone One UI bisa tanpa root; pola umum (grid, folder, dock, widget) dibuat ulang sendiri |
| `deciocrytek/Launchii` (One UI 8.5 Home,font Inter OFL bukan font Samsung) | **GPL-3.0** | ❌ Kode **tidak** disalin (copyleft vs MIT kita); hanya traits publiknya yang dipakai |
| `Woodjamesley201/OneOS`, `samohl99/Sam-s-Home-Base` | tanpa lisensi | Konsep saja, tidak disalin |

Traits One UI diambil dari **halaman resmi Samsung** (https://www.samsung.com/in/one-ui/features/):
kurva & lingkaran, blur lembut, ikon segar, widget dengan ukuran/bentuk konsisten,
folder lebih besar, grid standar 4 kolom, label di bawah ikon yang bisa diatur.
Diimplementasikan orisinal sebagai `LauncherStyle.ONEUI`: header widget-card One UI,
latar biru dalam, grid 4×5, dock kaca putih, aksen + bentuk ikon + label dari Pengaturan.

### Yang ditambahkan di v0.3.0
- Gaya **One UI** dan **ColorOS 16 (tema kedua)** — total 5 gaya dalam 1 APK, tetap bisa jadi HOME default.
- Pengaturan **aksen** (Sistem Material You / Biru / Mint / Violet / Pink / Oranye / Langit / Netral)
  dipakai di header chip, dock, tepi ikon ColorOS, tile senter Control Center aktif, dan island Fluid Glow.
- Pengaturan **bentuk ikon** (Squircle/Rounded/Lingkaran), **label aplikasi**, dan **ikon monokrom**
  (memuat ulang daftar app dengan bitmap grayscale).
- Batas jujur: ini *inspired by*, bukan port One UI Home/Good Lock Samsung maupun ColorOS proprietary OPPO;
  font/ikon/kode Samsung & OPPO tidak disertakan. Widget asli AppWidgetHost tetap roadmap.
