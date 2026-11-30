# Catatan Proyek: Buka Router (SandiWifi)

Terakhir diperbarui: 30 November 2026

> **Cara melanjutkan di akun Claude lain:** unggah file ini ke percakapan baru, lalu tulis:
> "Ini catatan proyek saya. Tolong lanjutkan dari bagian *Langkah berikutnya*."

---

## 1. Ringkasan proyek

- **Nama aplikasi:** Buka Router (Android & iOS)
- **Fungsi:** saat aplikasi dibuka, IP gateway Wi-Fi yang tersambung dibaca otomatis, lalu halaman router langsung terbuka di browser (Chrome di Android, Safari di iOS).
- **Tombol di aplikasi:** Buka Router, Deteksi Ulang, Salin Alamat.
- **Repository GitHub:** https://github.com/yusufkaharudin/SandiWifi (branch `main`)

## 2. Struktur repository

```
.github/workflows/main.yml   build otomatis APK (Android) + IPA (iOS) lewat GitHub Actions
android/                     proyek Android (Java, tanpa pustaka tambahan)
ios/                         proyek iOS (SwiftUI, dibuat dengan XcodeGen dari project.yml)
README.md                    panduan pemasangan
```

Catatan: README menyebut file workflow `build.yml`, tapi file yang ada di repo bernama `main.yml`. Isinya sama-sama workflow "Build Buka Router".

## 3. Riwayat perbaikan

| Tanggal | Masalah | Perbaikan |
|---|---|---|
| 30 Nov 2026 | Build #1 dibatalkan. Job iOS gagal: runner `macos-14` sudah tidak didukung GitHub ("configuration 'macos-14-arm64-us-default' is not supported"). Job Android sebenarnya sukses. | Di `.github/workflows/main.yml`, `runs-on: macos-14` diganti `runs-on: macos-latest`. Commit `3fef6ba`: "Ganti runner iOS ke macos-latest (macos-14 tidak didukung)". |

## 4. Status saat ini

- **Build #2 (commit 3fef6ba): SUKSES** (total 10 menit 28 detik, sebagian besar antre runner macOS)
  - Link run: https://github.com/yusufkaharudin/SandiWifi/actions/runs/46438426684
  - Artifact **BukaRouter-Android** (11 KB) berisi `BukaRouter.apk`
  - Artifact **BukaRouter-iOS** (34,6 KB) berisi `BukaRouter.ipa` (**belum ditandatangani**)
- Artifact GitHub Actions biasanya terhapus otomatis setelah 90 hari. Kalau sudah hilang, jalankan ulang workflow (tab Actions → Build Buka Router → Run workflow).
- Peringatan yang tersisa tidak menggagalkan build:
  - Node.js 20 sudah usang (actions/checkout@v4, setup-java@v4, upload-artifact@v4, gradle/actions/setup-gradle@v4)
  - `actions/setup-java@v4` sebaiknya dinaikkan ke `@v5`
- Aplikasi **belum diuji** di HP sungguhan (Android maupun iPhone).

## 5. Memasang aplikasi

### Android
1. Unduh artifact BukaRouter-Android, ekstrak zip-nya.
2. Kirim `BukaRouter.apk` ke HP, ketuk file-nya, lalu izinkan "Instal dari sumber tidak dikenal".

### iPhone / iPad
File `.ipa` belum ditandatangani, jadi tidak bisa langsung dipasang. Menunggu juga tidak akan membuatnya tertandatangani. Ada dua pilihan:

**A. Sideload dengan Apple ID gratis (tanpa biaya)**
1. Unduh artifact BukaRouter-iOS, ekstrak sampai dapat `BukaRouter.ipa`.
2. Di laptop, pasang Sideloadly. Di Windows, pasang juga iTunes dan iCloud versi dari situs Apple.
3. Sambungkan iPhone pakai kabel, lalu pilih Trust/Percayai.
4. Seret `.ipa` ke Sideloadly, masukkan Apple ID, klik Start.
5. iPhone: Pengaturan → Umum → VPN & Manajemen Perangkat → percayai Apple ID.
6. iOS 16 ke atas: Pengaturan → Privasi & Keamanan → Mode Pengembang (iPhone akan restart).

Batasan: berlaku 7 hari lalu harus dipasang ulang, dan maksimal 3 aplikasi sideload per Apple ID gratis.

**B. Akun Apple Developer (USD 99/tahun)**
Aplikasi berlaku setahun dan bisa dibagikan lewat TestFlight atau App Store. Workflow perlu ditambah sertifikat dan provisioning profile (disimpan sebagai GitHub Secrets).

**Alternatif tanpa aplikasi di iPhone:** buka Pengaturan → Wi-Fi → ikon (i) di jaringan yang tersambung, catat alamat di baris "Router", buka alamat itu di Safari, lalu simpan sebagai bookmark atau "Add to Home Screen". Bookmark ini tidak menyesuaikan kalau pindah ke Wi-Fi dengan alamat router yang berbeda.

## 6. Langkah berikutnya (belum dikerjakan)

- [ ] Uji APK di HP Android: apakah halaman router benar-benar terbuka?
- [ ] Uji IPA di iPhone lewat Sideloadly.
- [ ] (Opsional) Naikkan versi actions di `main.yml` supaya peringatan Node.js 20 hilang:
      `actions/checkout@v5`, `actions/setup-java@v5`, `actions/upload-artifact@v5`, `gradle/actions/setup-gradle@v5`. Cek dulu versi terbaru masing-masing.
- [ ] (Opsional) Samakan nama workflow di README (`build.yml`) dengan file sebenarnya (`main.yml`).
- [ ] (Kalau memilih opsi B) Tambahkan workflow penandatanganan iOS dengan akun Apple Developer.

## 7. Isi `.github/workflows/main.yml` saat ini (ringkas)

- Pemicu: `push` dan `workflow_dispatch` (bisa dijalankan manual).
- Job **android** (`ubuntu-latest`): checkout → cari folder yang punya `settings.gradle` + `app/build.gradle` → Java 17 (temurin) → Gradle 8.10.2 → `gradle assembleDebug` → salin `app-debug.apk` jadi `BukaRouter.apk` → upload artifact `BukaRouter-Android`.
- Job **ios** (`macos-latest`): checkout → cari `project.yml` → `brew install xcodegen` → `xcodegen generate` → `xcodebuild` target BukaRouter, sdk iphoneos, Release, tanpa code signing → kemas `Payload/BukaRouter.app` jadi `BukaRouter.ipa` → upload artifact `BukaRouter-iOS`.
- Kedua job sama-sama bisa mengekstrak file `.zip` di root repo dulu, kalau ada.
