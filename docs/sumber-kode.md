# Sumber kode dan fitur Manwha

Manwha adalah fork pembaca Android **DropSauce**. Dokumen ini membedakan kode yang diwarisi, kode yang diport, referensi desain fitur, dan dependensi SDK. Manwha tidak menggabungkan basis data, engine, atau APK dari semua proyek berikut.

| Proyek | Hubungan dengan Manwha | Yang dipakai |
| --- | --- | --- |
| [DropSauce · `c4e6575`](https://github.com/HuzaifaKhalid1311/DropSauce/tree/c4e65751e70e96279d093a9c920c209e7e98b656) | **Basis kode langsung** | Proyek Android, pembaca halaman dan webtoon, pemuat/cache gambar, basis data, koleksi, riwayat, bookmark, statistik, unduhan, impor lokal, dan dukungan ekstensi. |
| [Kotatsu](https://github.com/KotatsuApp/Kotatsu) | **Asal kode tidak langsung** melalui DropSauce | Fondasi reader dan sejumlah paket `org.koitharu.kotatsu` yang masih digunakan DropSauce. Bukan impor Kotatsu yang terpisah. |
| [Mochiku · `90623c1`](https://github.com/sky4302/mochiku/tree/90623c138e89abf72936bd647ca614f4f10e0f82) | **Port sebagian kode** | Logika dan tampilan utama Studio Sampul 3×3, ekspor gambar resolusi tinggi, dan aturan stempel Paspor Baca. Potong Panel dan Rekap Bacaan terinspirasi Mochiku tetapi ditulis ulang. |
| [Kototoro · `21b3f63`](https://github.com/Kototoro-app/Kototoro/tree/21b3f63a32aa7da0d8de33d1e3d48aa3146c7495) | **Port sebagian kode** | Pemilihan pengenal aksara dan pemetaan koordinat blok OCR dari gambar atau potongan. |
| [Tachiyomi AT · `99f8457`](https://github.com/LegendZ69/TachiyomiAT/tree/99f8457feee7ad173e418576d256ddbbe4efeee8) | **Port sebagian kode** | Klien terjemahan ML Kit, pemrosesan bab berurutan, penggabungan blok teks, dan pencarian ukuran teks overlay. |
| [Google ML Kit](https://developers.google.com/ml-kit) | **Dependensi SDK langsung** | Text Recognition untuk aksara Latin, Hangul, Jepang, dan Tionghoa; Translation untuk target bahasa Indonesia. Versi artefak dicantumkan di [`gradle/libs.versions.toml`](../gradle/libs.versions.toml). |

## DropSauce: basis yang dipertahankan

- **Pembaca:** mode halaman dan gulir vertikal webtoon, pengaturan baca, serta pemuatan gambar dari file lokal, cache, atau sumber yang dipilih pengguna.
- **Koleksi:** favorit, riwayat, lanjut baca, penanda halaman, statistik, dan dukungan ekstensi Mihon yang diwarisi. Tidak ada katalog komik atau repositori ekstensi yang disertakan otomatis.
- **File dan cadangan:** impor file lokal seperti CBZ/PDF, unduhan untuk sumber yang mendukungnya, serta fitur cadangan dan pemulihan yang diwarisi. Integrasi akun yang bergantung pada identitas aplikasi resmi DropSauce belum diverifikasi untuk paket Manwha.
- **Infrastruktur:** Gradle, Room, Jetpack Compose, Coil, dan pemuatan gambar DropSauce tetap menjadi fondasi. Kode JPEG XL dan dependensinya diambil dari revisi yang dipatok dalam [`scripts/fetch-libjxl.sh`](../scripts/fetch-libjxl.sh).

## Mochiku: bagian yang benar-benar diport

| Berkas sumber Mochiku | Kode yang diadaptasi di Manwha |
| --- | --- |
| `MangaGridModels.kt` | [`MangaGridModels.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/ui/grid/MangaGridModels.kt): slot, urutan, ukuran ekspor, nama file, dan rasio. |
| `MangaGridDialog.kt` | [`MangaGridPoster.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/ui/grid/MangaGridPoster.kt): kisi sampul dan legenda judul. [`MangaGridStudio.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/ui/grid/MangaGridStudio.kt) menghubungkannya ke favorit, statistik, dan pemilih file Android. |
| `MochikuExportHelper.kt` | [`GridExportLayer.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/ui/grid/GridExportLayer.kt): tangkap kisi melalui Compose GraphicsLayer untuk PNG resolusi tinggi. |
| `PassportStamp.kt` dan `ComputePassportStats.kt` | [`PassportStamp.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/domain/PassportStamp.kt) dan [`ComputePassportStats.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/stats/domain/ComputePassportStats.kt): delapan stempel, ambang pencapaian, streak, dan waktu buka. Data dibaca dari statistik lokal DropSauce. |

**Yang berbeda:** Manwha memakai pemuat sampul Coil dan data lokal DropSauce, bukan engine Mochiku. Kartu identitas 3D, pengumuman stempel, Library Spotlight, tata letak Hero 1+8, dan tema warna otomatis dari sampul belum dipindahkan. Lihat juga [catatan port Mochiku](mochiku-port.md).

## Kototoro dan Tachiyomi AT: bagian kode yang diport

| Berkas sumber | Adaptasi di Manwha |
| --- | --- |
| Kototoro `MlKitReaderOcrEngine.kt` | [`MlKitReaderOcrEngine.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/MlKitReaderOcrEngine.kt): pengenal Korea, Jepang, Tionghoa dan Latin; posisi blok dari area pilihan dikembalikan ke koordinat halaman. |
| Tachiyomi AT `MLKitTranslator.kt` | [`MLKitTranslator.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/MLKitTranslator.kt): klien ML Kit lokal dengan target Indonesia dan model yang dipakai ulang selama satu pemindaian. |
| Tachiyomi AT `ChapterTranslator.kt` | [`ChapterTranslation.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ChapterTranslation.kt): loop halaman yang dapat dibatalkan. Manwha memakai `PageLoader` DropSauce; hasil sesi dipakai ulang dan transkrip bisa diekspor manual sebagai JSON. |
| Tachiyomi AT `PageTranslationHelper.kt` dan `SmartTranslationBlock.kt` | [`PageTranslationHelper.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/PageTranslationHelper.kt) dan [`ScanPageView.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ScanPageView.kt): penggabungan blok berdekatan dan pencarian ukuran teks yang muat. |

Ini tetap **port selektif**, bukan perpindahan semua modul atau layanan. Pilihan **Otomatis** membandingkan bukti aksara dari empat model OCR lokal. Pilihan manual tetap tersedia; kanji tanpa kana dapat sulit dibedakan dari Mandarin. Overlay hanya tampil di layar **Alat halaman**, memakai kotak dengan warna dari sekitar teks, dan tidak mengubah gambar sumber. Mode **Bersihkan teks asli** menghapus piksel kontras di kotak OCR jika tepi area menunjukkan latar polos. Pratinjau bisa diekspor sebagai PNG terpisah; mode ini bukan inpainting AI dan bukan detektor balon penuh. Tidak ada penyedia cloud seperti Gemini/OpenRouter. Model bahasa diunduh pertama kali; gambar tidak dikirim ke API terjemahan cloud oleh alur ML Kit.

## Lisensi dan build

- Basis DropSauce dan proyek Manwha mengikuti [GPL v3](../LICENSE). Bagian yang diadaptasi menyertakan salinan Apache 2.0 dari [Mochiku](../licenses/Mochiku-Apache-2.0), [Kototoro](../licenses/Kototoro-Apache-2.0), dan [Tachiyomi AT](../licenses/TachiyomiAT-Apache-2.0). SDK ML Kit dan dependensi lain mengikuti ketentuan masing-masing. Manwha bukan rilis resmi proyek-proyek tersebut.
- Workflow [`Android debug APK`](../.github/workflows/android.yml) membangun APK dan menjalankan uji unit. Push penerbitan menerbitkan [prarilis Manwha](https://github.com/suryaningratrid-cell/Manwha/releases/tag/manwha-v0.3.2) hanya setelah kedua langkah itu lulus. Kelulusan tersebut tidak sama dengan pengujian manual di perangkat.

- [Port Moon Reader dan peta integrasi lintas aplikasi](integrasi-reader.md).
