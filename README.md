# SUJ PROJECT — Alight Motion XML to CapCut Converter

Aplikasi Android untuk mengonversi proyek Jedag-Jedug (JJ) dari format **XML Alight Motion** menjadi proyek siap edit di **CapCut** (`draft_content.json`).

## Fitur Utama
- Konversi otomatis struktur timeline, keyframe, grafik kurva (easing), dan efek JJ dari XML Alight Motion ke JSON CapCut.
- **Smart Auto-Save ke Proyek CapCut:** Menyuntikkan hasil konversi langsung ke direktori proyek CapCut (`newdrafts`) tanpa perlu memindahkan file secara manual.

## Cara Menggunakan Fitur Simpan Langsung ke CapCut
Karena kebijakan keamanan *Scoped Storage* pada Android 11 ke atas menyembunyikan folder `/Android/data/`, aplikasi ini mendukung 3 metode penyimpanan otomatis:

1. **Mode Otomatis Penuh (Direkomendasikan):**
   - Instal dan aktifkan aplikasi **Shizuku** di perangkat Anda.
   - Berikan izin Shizuku saat diminta oleh aplikasi SUJ PROJECT.
   - Tekan tombol **Simpan**, dan proyek akan langsung muncul di beranda CapCut dalam sekali klik.
2. **Mode Izin Folder (Tanpa Shizuku):**
   - Pada penyimpanan pertama, aplikasi akan mengarahkan langsung ke folder sistem CapCut (`newdrafts`).
   - Tekan **Gunakan folder ini** di bagian bawah layar. Penyimpanan berikutnya akan berjalan otomatis.
3. **Mode Cadangan (Fallback):**
   - Jika perangkat memblokir akses folder sistem dan Shizuku tidak aktif, proyek otomatis diamankan ke `Internal Storage/Download/SUJ_PROJECT/`.

## Tech Stack
- **Bahasa:** Kotlin
- **Minimum SDK:** Android 8.0 (API 26)
- **Integrasi:** Shizuku API (`dev.rikka.shizuku`) & Android Storage Access Framework (SAF)
-
