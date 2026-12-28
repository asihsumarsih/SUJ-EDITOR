# SUJ EDITOR — Tahap 3: pemetaan foto & inspeksi transform

## Yang ditambahkan
- Slot foto dibuat otomatis dari sumber `fillImage` unik di XML.
- Pengguna dapat memilih file lokal terpisah untuk setiap sumber foto.
- Layer yang menggunakan sumber XML yang sama akan mengacu pada satu slot foto yang sama.
- Parser membaca keyframe lokasi/posisi, scale, rotation, dan opacity.
- Ringkasan jumlah keyframe posisi, zoom, dan rotasi ditampilkan setelah analisis.

## Penting
- File lokal yang dipilih belum disalin ke folder aset proyek CapCut.
- Persistable URI permission belum diterapkan.
- Nilai waktu keyframe AM belum dikonversi ke waktu absolut; beberapa XML memakai waktu relatif yang dapat negatif atau melebihi 1.
- Belum dilakukan baking keyframe per-frame ke format CapCut karena perlu validasi konversi waktu, koordinat, dan format keyframe CapCut terhadap ZIP referensi.
- Efek AM tetap tidak diproses.
- Belum menghasilkan draft CapCut atau APK siap instal.

## Membuka
Buka folder ini di Android Studio, lakukan Gradle Sync, lalu jalankan app.
