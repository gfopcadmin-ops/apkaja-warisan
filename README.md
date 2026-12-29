# Kalkulator Warisan — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/kalkulator-warisan/). Hitungan fiqih ringkas untuk kasus umum (tanpa kakek/nenek, saudara, wasiat, utang, anak angkat, atau anak luar nikah). Hasil edukasi, bukan penetapan pengadilan agama. Tanpa iklan, tanpa pelacakan.

## Fitur

- Menghitung **pembagian harta warisan (faraidh)** untuk ahli waris utama: suami/istri, ayah, ibu, anak laki-laki, dan anak perempuan.
- Menampilkan **bagian furud** (1/2, 1/4, 1/8, 1/3, 1/6, 2/3), **asabah** anak (2 : 1) dan ayah, **aul** (bagian melebihi harta lalu disesuaikan proporsional), serta **radd** (sisa dikembalikan ke ahli waris selain suami/istri).
- Hasil ditampilkan dalam **pecahan, persen, dan rupiah** untuk setiap ahli waris, plus total yang harus sama dengan 100%.
- Menolak masukan tidak valid (harta 0, tanpa ahli waris, anak/orang negatif) dengan pesan yang jelas.
- Isian tersimpan otomatis; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Suami | 1/2 bila tidak ada anak; 1/4 bila ada anak |
| Istri | 1/4 bila tidak ada anak; 1/8 bila ada anak |
| Ayah | 1/6 bila ada anak (+ sisa bila tidak ada anak laki-laki); asabah (sisa) bila tidak ada anak |
| Ibu | 1/6 bila ada anak; 1/3 bila tidak ada anak; 1/3 dari sisa bila ada suami/istri + ayah (umariyatain) |
| Anak | laki-laki : perempuan = 2 : 1 (asabah); anak perempuan tunggal 1/2, dua atau lebih 2/3 (bila tanpa anak laki-laki) |
| Aul / Radd | jumlah bagian > 1 → semua bagian dibagi proporsional; sisa tanpa asabah → dikembalikan ke ahli waris selain suami/istri |



## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-warisan-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/kalkulator-warisan/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-warisan-1.0.0.apk
```

Bandingkan dengan isi `apkaja-warisan-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.warisan` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua isian disimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun (termasuk internet) dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/warisan/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/warisan-1.0.0.apk + dist/warisan-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Islamic Inheritance Calculator (Faraidh)** — offline Android app for the common heirs: husband/wife, father, mother, sons and daughters, with furud, asabah, aul and radd. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
