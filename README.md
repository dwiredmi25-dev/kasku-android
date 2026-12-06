# Kasku

**Catat uang, jaga kantong.**
Kasku adalah aplikasi Android untuk mencatat pemasukan dan pengeluaran harian, dilengkapi ringkasan keuangan dan pengingat harian.

## Download APK

[**Unduh kasku-v1.2.apk**](https://github.com/dwiredmi25-dev/kasku-android/releases/download/v1.2/kasku-v1.2.apk )

Semua versi rilis: [Releases](https://github.com/dwiredmi25-dev/kasku-android/releases)

### Cara memasang
1. Unduh file `kasku-v1.2.apk` di HP Android.
2. Buka file tersebut, lalu izinkan **Instal dari sumber tidak dikenal** jika diminta.
3. Jika muncul peringatan Google Play Protect, pilih **Detail lainnya > Tetap instal**.
4. Buka Kasku, daftar akun baru atau masuk, lalu mulai mencatat.

> Aplikasi membutuhkan koneksi internet untuk masuk dan menyinkronkan transaksi.

## Fitur
- Daftar dan masuk dengan email dan password (Firebase Authentication)
- Tambah, ubah, lihat detail, dan hapus transaksi
- Pencarian, filter tipe (pemasukan/pengeluaran), kategori, dan bulan
- Saldo, total pemasukan, dan total pengeluaran
- Ringkasan per bulan dan grafik 6 bulan terakhir
- Pengingat harian pukul 20.00 dengan notifikasi
- Mode gelap
- Foto profil dari kamera atau galeri
- Tampilan tetap aman saat layar diputar dan saat internet mati

## Teknologi
- Kotlin, ViewBinding, Material Design
- Arsitektur ViewModel dan LiveData
- Firebase Authentication dan Cloud Firestore
- WorkManager untuk pengingat harian

## Menjalankan dari source code
1. Clone repository:
   ```
   git clone https://github.com/dwiredmi25-dev/kasku-android.git
   ```
2. Buka folder project di Android Studio.
3. Tambahkan file `google-services.json` milik proyek Firebase kamu ke folder `app/`.
4. Sync Gradle, lalu jalankan di emulator atau HP.

## Pembuat
Zhahira
