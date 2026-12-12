# Manwha

Pembaca manhwa, manga, dan webtoon untuk **Android 8.0+**. Manwha memakai kode sumber **DropSauce** sebagai basis, bukan menggabungkan empat aplikasi Android menjadi satu APK.

**[Unduh Manwha 0.3.2 di GitHub Releases](https://github.com/suryaningratrid-cell/Manwha/releases/tag/manwha-v0.3.2)** · **[Sumber kode dan fitur yang diport](docs/sumber-kode.md)** · [Integrasi Moon Reader dan ukuran APK](docs/integrasi-reader.md)

## Unduh dan pasang

1. Buka GitHub Releases, lalu unduh `Manwha-v0.3.2-debug-arm64-v8a.apk` (HP ARM 64-bit) atau `Manwha-v0.3.2-debug-universal.apk` (jika ragu) dari **Assets**. File ini berupa APK langsung, bukan ZIP.
2. Buka APK di perangkat Android. Jika Android menolak pembaruan karena tanda tangan build debug berbeda, cadangkan koleksi dan riwayat sebelum menghapus versi lama.

Ini prarilis debug. Workflow penerbitan hanya berjalan setelah APK dan uji unit berhasil. Uji manual pemindaian pada perangkat tetap disarankan.

## Fitur

- **Baca dan kelola koleksi:** pewarisan dari DropSauce, termasuk mode Webtoon gulir vertikal, mode halaman, unduhan, favorit, riwayat, lanjut baca, bookmark, statistik, impor CBZ/PDF, dan dukungan ekstensi Mihon. Tidak ada komik atau repositori ekstensi yang dipaketkan. Pilih file atau sumber yang boleh kamu gunakan.
- **Pindai halaman, panel, atau bab → bahasa Indonesia:** OCR ML Kit untuk teks Korea, Inggris, Jepang, atau Mandarin. Terjemahan ditampilkan di atas kotak teks di layar **Alat halaman**. Bisa beralih ke gambar asli atau melihat transkrip lengkap (terjemahan + asli).
- **Potong panel ala Mochiku:** pilih bagian dari gambar asli dan simpan sebagai PNG melalui pemilih file Android. Tidak mengubah halaman sumber.
- **Studio Sampul 3×3 (port kode Mochiku):** pilih dan tukar sampul dari favorit atau statistik, atur format dan tema, lalu simpan poster PNG.
- **Paspor Baca (port kode Mochiku):** delapan stempel lokal, termasuk target bab, streak, pembaca malam, dan penamat seri. Stempel yang sudah tersimpan tidak ikut terhapus saat statistik dikosongkan.
- **Rekap bacaan ala Mochiku:** pratinjau dan bagikan ringkasan periode statistik yang dipilih. Nama judul disembunyikan kecuali kamu memilih untuk menyertakannya.

## Cara pakai

1. Impor CBZ atau folder gambar dari menu impor DropSauce, atau tambahkan ekstensi Mihon tepercaya. Buka bab dan tunggu halaman tampil.
2. Ketuk layar untuk membuka kontrol pembaca. Pilih ikon pindai atau buka menu ⋮ → **Pindai atau potong halaman**.
3. Pilih **Otomatis** atau bahasa asli pada gambar, lalu ketuk **Pindai ke Indonesia**. Pengunduhan awal model terjemahan membutuhkan internet. Setelah model bahasa yang dipilih tersedia, OCR dan terjemahan berjalan di perangkat, tanpa mengirim gambar halaman ke API terjemahan cloud.
4. Ketuk **Asli** / **Terjemahan** untuk berganti tampilan, atau **Baca teks** jika hasilnya terlalu kecil. Untuk potongan panel, gulir ke panel dulu, pilih **Potong panel**, seret kotak, lalu **Simpan PNG**. Geser bilah tombol ke samping bila tombol tidak muat di layar.

Pilih **Pindai satu bab** untuk menjalankan pemindaian berurutan, lalu gunakan **Sebelumnya/Berikutnya** untuk melihat hasil. Hasil overlay tersedia selama layar pemindaian tetap terbuka; **Ekspor teks bab** menyimpan transkrip JSON jika diperlukan. Pada **Potong panel**, tombol **Pindai area pilihan** menerjemahkan area yang dibingkai. Untuk halaman webtoon yang sangat tinggi, gambar dapat diperkecil dahulu agar penggunaan memori tetap terbatas; hasil OCR pada teks kecil, tulisan dekoratif, atau teks vertikal bisa kurang akurat. **Bersihkan teks asli** menghapus piksel teks pada latar yang relatif polos di pratinjau; latar rumit dilewati. **Simpan PNG bersih** membuat salinan. Ini bukan inpainting AI atau typesetting berdasarkan bentuk balon. EPUB yang berupa teks tetap memakai pembaca novel. Studio Sampul dan Paspor Baca tersedia di **Statistik → Studio bacaan**. Kartu profil 3D, Library Spotlight, dan beberapa gaya lain Mochiku belum diport. Studio Sampul juga menyediakan Hero 1+8. Integrasi akun warisan yang bergantung pada identitas aplikasi upstream belum diverifikasi dengan ID paket Manwha yang baru.

## Build APK debug

Siapkan JDK 17+, Android SDK Platform 37, NDK `28.2.13676358`, dan CMake `3.31.6`. Build memerlukan akses ke Gradle, Google Maven, Maven Central, JitPack, dan GitHub. Penerjemahan memakai SDK ML Kit; varian bernama `fdroid` bukan build bebas ML Kit atau klaim kompatibilitas F-Droid.

```sh
./scripts/fetch-libjxl.sh
./gradlew :app:testGithubDebugUnitTest :app:assembleGithubDebug
```

APK ada di `app/build/outputs/apk/github/debug/` (`id.manwha.reader.debug`). Workflow **Android debug APK** juga menjalankan build ini dan mengunggah artefak bila berhasil. Untuk uji emulator/perangkat yang terhubung, jalankan `./gradlew :app:connectedGithubDebugAndroidTest`.

### Cek di perangkat

- Impor CBZ berisi dua halaman berbeda. Pindai halaman dengan teks Korea lalu halaman berbahasa Inggris; periksa overlay dan transkrip tidak tertukar antarhalaman.
- Selesai mengunduh model, matikan internet dan ulangi pada halaman lokal dengan pasangan bahasa yang sama. Buka gambar kosong juga untuk menguji pesan “Teks tidak ditemukan”.
- Di halaman webtoon panjang, gulir ke tengah, potong panel, pilih lokasi simpan, dan buka PNG hasilnya. Pastikan gambar asli tidak berubah.
- Buka **Statistik → Rekap bacaan** dan periksa isi yang dibagikan tidak menyertakan judul sebelum opsi tersebut diaktifkan.

## Kredit dan lisensi

- [DropSauce](https://github.com/HuzaifaKhalid1311/DropSauce) (berbasis Kotatsu), sumber basis pada commit `c4e65751e70e96279d093a9c920c209e7e98b656`. Riwayat rilis upstream tetap di `CHANGELOG.md`.
- [Kototoro](https://github.com/Kototoro-app/Kototoro): bagian kode pemilihan model OCR dan koordinat hasil diadaptasi. [Tachiyomi AT](https://github.com/LegendZ69/TachiyomiAT): bagian kode antrean terjemahan bab, klien ML Kit, penggabungan blok, dan ukuran teks overlay diadaptasi. Keduanya memakai pemuat halaman DropSauce di Manwha.
- [Mochiku](https://github.com/sky4302/mochiku): sumber kode Studio Sampul dan aturan stempel Paspor Baca, serta inspirasi Potong Panel dan Rekap Bacaan. Lihat [catatan port](docs/mochiku-port.md) untuk sumber dan lisensi.

Lihat [peta sumber kode](docs/sumber-kode.md) untuk daftar lengkap yang diwarisi, diport, ditulis ulang, dan belum tersedia. Kode mengikuti [GNU GPL v3](LICENSE), dengan lisensi dependensi masing-masing. Ini bukan rilis resmi proyek-proyek di atas.
