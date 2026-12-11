# Sumber kode dan fitur Manwha

Manwha adalah fork pembaca Android **DropSauce**. Dokumen ini membedakan kode yang diwarisi, kode yang diport, referensi desain fitur, dan dependensi SDK. Manwha tidak menggabungkan basis data, engine, atau APK dari semua proyek berikut.

| Proyek | Hubungan dengan Manwha | Yang dipakai |
| --- | --- | --- |
| [DropSauce · `c4e6575`](https://github.com/HuzaifaKhalid1311/DropSauce/tree/c4e65751e70e96279d093a9c920c209e7e98b656) | **Basis kode langsung** | Proyek Android, pembaca halaman dan webtoon, pemuat/cache gambar, basis data, koleksi, riwayat, bookmark, statistik, unduhan, impor lokal, dan dukungan ekstensi. |
| [Kotatsu](https://github.com/KotatsuApp/Kotatsu) | **Asal kode tidak langsung** melalui DropSauce | Fondasi reader dan sejumlah paket `org.koitharu.kotatsu` yang masih digunakan DropSauce. Bukan impor Kotatsu yang terpisah. |
| [Mochiku · `90623c1`](https://github.com/sky4302/mochiku/tree/90623c138e89abf72936bd647ca614f4f10e0f82) | **Port sebagian kode** | Logika dan tampilan utama Studio Sampul 3×3, ekspor gambar resolusi tinggi, dan aturan stempel Paspor Baca. Potong Panel dan Rekap Bacaan terinspirasi Mochiku tetapi ditulis ulang. |
| [Kototoro](https://github.com/Kototoro-app/Kototoro) | **Referensi fitur; tidak ada file/modul kode yang diimpor** | Alur OCR pada gambar halaman dan penggunaan kotak hasil OCR untuk menempatkan hasil. |
| [Tachiyomi AT](https://github.com/LegendZ69/TachiyomiAT) | **Referensi fitur; tidak ada file/modul kode yang diimpor** | Alur memindai, menyiapkan model terjemahan ML Kit, menerjemahkan teks, lalu menampilkan terjemahan dalam konteks halaman. |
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

## Kototoro dan Tachiyomi AT: apa yang sudah ada?

**Fitur setara versi dasar sudah ada, tetapi kode upstream kedua proyek itu belum diport langsung.** Manwha punya implementasi tersendiri:

1. [`ReaderViewModel.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/ReaderViewModel.kt) memuat gambar halaman yang dipilih memakai pemuat DropSauce.
2. [`ScanPageImage.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ScanPageImage.kt) dan [`ScanGeometry.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ScanGeometry.kt) membatasi ukuran gambar dan membagi halaman panjang menjadi beberapa area OCR dengan bagian bertumpang tindih.
3. [`OnDevicePageTranslation.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/OnDevicePageTranslation.kt) menjalankan OCR dan menerjemahkan blok teks ke Indonesia dengan ML Kit. Internet diperlukan untuk pengunduhan awal model untuk bahasa yang dipilih. Aplikasi tidak mengirim gambar ke API terjemahan cloud dalam alur ini.
4. [`ScanPageView.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ScanPageView.kt) dan [`ScanPageActivity.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/reader/ui/scan/ScanPageActivity.kt) menampilkan overlay, pilihan gambar asli, transkrip lengkap, dan ekspor potongan PNG.

**Belum ada:** pemindaian otomatis satu bab, deteksi bahasa otomatis, penghapusan teks asli dari balon, penataan teks mengikuti bentuk balon, atau penyedia terjemahan alternatif seperti Gemini dan OpenRouter. Overlay tampil di layar **Alat halaman** dan tidak menulis ulang gambar asli.

## Lisensi dan build

- Basis DropSauce dan proyek Manwha mengikuti [GPL v3](../LICENSE). Bagian kode yang berasal dari Mochiku menyertakan [lisensi Apache 2.0](../licenses/Mochiku-Apache-2.0). SDK ML Kit dan dependensi lain mengikuti ketentuan masing-masing. Manwha bukan rilis resmi proyek-proyek tersebut.
- Workflow [`Android debug APK`](../.github/workflows/android.yml) membangun APK debug dan menjalankan uji unit. Lihat [build APK terakhir yang diverifikasi di GitHub Actions](https://github.com/suryaningratrid-cell/Manwha/actions/runs/48782846047) dan [artefaknya](https://github.com/suryaningratrid-cell/Manwha/actions/runs/48782846047/artifacts/16522082471). Lulus build dan uji unit tidak berarti semua fitur telah diuji manual di HP.
