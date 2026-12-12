# Integrasi pembaca dan ukuran APK

Manwha tetap menggunakan DropSauce untuk perpustakaan, sumber, histori, pembaca, dan akun. Menggabungkan fitur dilakukan lewat adaptasi ke model data tersebut, bukan dengan menumpuk atau mengganti aplikasi. Ini juga menjaga agar satu fitur (misalnya deteksi Webtoon) tidak dibuat dua kali.

| Proyek | Ada di Manwha | Belum dipindah atau berbeda |
|---|---|---|
| DropSauce | Mode Webtoon (termasuk deteksi berdasarkan dimensi halaman), CBZ/PDF, ekstensi, unduhan, favorit, riwayat, tombol Lanjut Baca, feed pembaruan pustaka, related titles dari sumber yang mendukung | Tetap basis utama |
| Mochiku | Kode model/fitur Studio Sampul 3×3 (termasuk Hero 1+8) dan Paspor Baca diadaptasi. Tombol Lanjut Baca juga sudah ada di DropSauce | Pipeline Library Spotlight, kartu profil 3D, gaya grid tambahan tidak ikut |
| Kototoro, Tachiyomi AT | Kode pengenal OCR, penggabungan blok, scan bab, dan terjemahan diadaptasi; deteksi aksara otomatis dan pembersih teks latar polos milik Manwha | Tidak memindahkan platform video, pipeline AI/cloud, atau semua antarmuka terjemahan |
| Moon Reader | Port `ContinueReadingWidget.kt`: heuristik jumlah slot dan deretan sampul yang bisa diketuk, dihubungkan ke riwayat dan posisi pembaca Manwha. Widget menyembunyikan judul saat kunci aktif | Tidak membawa database Moon, UI reader penuh, atau dukungan 7z baru |
| Komikku | Webtoon otomatis sudah tersedia dari basis. Manwha juga punya feed pembaruan koleksi dan judul terkait | Feed pencarian tersimpan lintas sumber, saran komik dari tracker, dan penggabungan entri belum dipindah |
| Nyora | Manwha punya OCR/overlay lokal di layar pindai, bukan port kode Nyora | Inpainting lanjutan, typesetting langsung di reader utama, dan Nyora Cloud tidak ikut |
| Shin Saikou | Manwha bisa mengunduh bab; DropSauce mempunyai integrasi sinkronisasi sendiri | Mesin antrian unduhan dan sinkronisasi Shin Saikou belum dipindah |

## Asal kode Moon Reader

- Repo dan revisi: [Moon-Ecosystem/MoonReader, `4675856`](https://github.com/Moon-Ecosystem/MoonReader/tree/46758561d33c9ce215e21314c55d21359c1272ba).
- Sumber: [`ContinueReadingWidget.kt`](https://github.com/Moon-Ecosystem/MoonReader/blob/46758561d33c9ce215e21314c55d21359c1272ba/app/src/main/java/com/example/widget/ContinueReadingWidget.kt). Tujuan: `MoonWidgetSlots.kt` (algoritme responsif), `ContinueReadingWidget.kt`, `widget_moon_resume*.xml`. Kueri riwayat, penyaring judul, rendering, dan intent pembaca disesuaikan dengan DropSauce.
- Lisensi dan kredit: [MIT](../licenses/MoonReader-MIT), Copyright © 2026 Varun Fatehpuria and contributors. Port lain dicatat di [sumber kode](sumber-kode.md).

## Kenapa APK universal besar?

APK 0.3.1 berukuran 94.309.516 byte (94,31 MB atau 89,94 MiB). Itu build debug dengan implementasi OCR ML Kit yang dibundel untuk empat bahasa/aksara, pustaka aplikasi, dan kode native untuk beberapa prosesor. Paket terjemahan yang baru diunduh setelah dipakai tidak dihitung dalam ukuran APK. Ukuran unduhan berbeda dari penyimpanan setelah instalasi.

Mulai 0.3.2, GitHub Release menyediakan APK debug universal **dan** APK standalone per prosesor. Misalnya `arm64-v8a` tidak berisi pustaka `armeabi-v7a`, `x86`, atau `x86_64`. Bagian umum seperti model OCR yang dibundel dan kode Kotlin/Java tetap ada. GitHub Actions menghitung ukuran dari file APK yang dihasilkan dan memeriksa ABI di dalamnya; lihat `apk-sizes.md` di aset rilis.

Jika ingin mengurangi lebih jauh, pilihan berikutnya adalah paket OCR yang diunduh saat dibutuhkan, atau build R8 dengan tanda tangan distribusi yang konsisten. OCR unduhan mengurangi fungsi offline untuk pengguna baru dan varian Google Play Services dapat merugikan perangkat tanpa layanan Google; kebijakan rilis ini tidak mengorbankan dukungan OCR yang ada.

```bash
./scripts/fetch-libjxl.sh
./gradlew :app:assembleGithubDebug -PmanwhaAbiApks=true
python3 scripts/stage-android-apks.py app/build/outputs/apk/github/debug/output-metadata.json release-apk
```
