# Buka Router (Android & iOS)

Saat aplikasi dibuka, IP gateway dari Wi-Fi yang tersambung dibaca otomatis,
lalu halaman router langsung terbuka di browser. Tidak ada tebakan dan tidak perlu memilih IP.

- **Android**: rute default jaringan Wi-Fi (cadangan: data DHCP Wi-Fi). Langsung membuka Chrome/browser bawaan.
- **iOS**: tabel routing sistem untuk Wi-Fi (en0). Langsung membuka Safari.
  Kalau tabel routing tidak bisa dibaca, aplikasi memakai alamat pertama subnet Wi-Fi
  dan menuliskannya di layar.

Tombol di aplikasi: **Buka Router**, **Deteksi Ulang**, **Salin Alamat**.

---

## Cara mendapatkan file aplikasinya (gratis, tanpa Android Studio / Mac)

1. Buat akun di **github.com**, lalu klik **New repository** (boleh Private).
2. Klik **uploading an existing file**, lalu seret **seluruh isi** folder `BukaRouter`
   (termasuk folder `.github`). Klik **Commit changes**.
   > Folder `.github` kadang tersembunyi. Di Windows aktifkan *View → Hidden items*;
   > di Mac tekan `Cmd + Shift + .`
3. Buka tab **Actions**. Proses build berjalan otomatis (±5–10 menit).
4. Setelah tanda centang hijau muncul, klik proses build itu dan unduh di bagian **Artifacts**:
   - `BukaRouter-Android` → berisi **BukaRouter.apk**
   - `BukaRouter-iOS` → berisi **BukaRouter.ipa**

## Memasang di Android

1. Kirim `BukaRouter.apk` ke HP (WhatsApp, Drive, kabel).
2. Ketuk file-nya, lalu izinkan **Instal dari sumber tidak dikenal** saat diminta.
3. Buka **Buka Router**. Halaman router langsung terbuka.

## Memasang di iPhone / iPad

Apple tidak mengizinkan pemasangan aplikasi di luar App Store tanpa tanda tangan.
File `.ipa` dari GitHub belum ditandatangani, jadi pasangnya lewat sideload:

1. Di laptop, pasang **Sideloadly** (Windows/Mac) atau **AltStore**.
2. Sambungkan iPhone pakai kabel, seret `BukaRouter.ipa` ke Sideloadly, lalu masuk dengan Apple ID.
3. Di iPhone: **Pengaturan → Umum → VPN & Manajemen Perangkat**, lalu percayai Apple ID tersebut.
   Di iOS 16 ke atas, aktifkan juga **Pengaturan → Privasi & Keamanan → Mode Pengembang**.

Dengan Apple ID gratis, aplikasi berlaku **7 hari** lalu perlu dipasang ulang.
Supaya permanen atau bisa dibagikan lewat App Store/TestFlight, perlu akun
Apple Developer (USD 99/tahun) dan Mac dengan Xcode.

## Struktur

```
android/   proyek Android (Java, tanpa pustaka tambahan)
ios/       proyek iOS (SwiftUI, dibuat dengan XcodeGen dari project.yml)
.github/workflows/build.yml   build otomatis APK + IPA
```
