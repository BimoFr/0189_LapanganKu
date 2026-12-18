# LapanganKu — Aplikasi Mobile Android (`0189_LapanganKu`)

Aplikasi mobile Android **LapanganKu** (pemesanan lapangan futsal dan badminton) yang dikembangkan untuk Tugas Akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

* **Pengembang:** Bimo Fadhlurrahman (NIM: `20240140189`)
* **Repository Mobile:** `BimoFr/0189_LapanganKu`
* **Repository API:** `BimoFr/0189_API_LapanganKu`
* **Acuan Spesifikasi:** Final SRS LapanganKu v0.1 (`REQ-1` s.d. `REQ-30`)

---

## 1. Teknologi & Arsitektur

* **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3), Gradle Kotlin DSL (`libs.versions.toml`)
* **Minimum SDK:** API 24 (Android 7.0 Nougat)
* **Arsitektur:** MVVM (*Model–View–ViewModel*) dengan *Dependency Injection* manual (`ContainerApp` & `PenyediaViewModel`)
* **Navigasi:** Jetpack Navigation Compose (`navigation-compose`)
* **Jaringan & Serialisasi:** Retrofit, OkHttp + Logging Interceptor, dan `kotlinx.serialization`
* **Penyimpanan Sesi:** Preferences DataStore (tanpa Room, seluruh data operasional dari REST API MySQL)
* **Pemuatan Gambar & Media:** Coil Compose + `FileProvider` (galeri & kamera lokal)

---

## 2. Struktur Package Proyek (`com.example.lapanganku`)

* `modeldata/` — DTO JSON respons API, paginasi (`MetaPaginasi`), dan model autentikasi *(sudah dibuat)*
* `apiservice/` — Kontrak endpoint Retrofit ke backend REST API (`ServiceApiAuth`) *(sudah dibuat)*
* `repositori/` — `TokenManager` (DataStore), `AuthInterceptor`, `TokenAuthenticator` (auto-refresh 401), `RepositoriAuth`, `ContainerApp`, dan `AplikasiLapanganKu` *(sudah dibuat)*
* `ui/theme/` — Konfigurasi tema, warna, dan tipografi Material 3 *(sudah dibuat)*
* `viewmodel/` — ViewModel per layar, `Helper.kt`, dan `PenyediaViewModel.kt` *(tahap berikutnya)*
* `uicontroller/` — `PetaNavigasi.kt` dan definisi destinasi rute (`route/`) *(tahap berikutnya)*
* `view/` — Layar Compose untuk peran Pelanggan & Admin serta komponen reusable *(tahap berikutnya)*

---

## 3. Cara Menjalankan Proyek

### Prasyarat
* Android Studio (mendukung Gradle Kotlin DSL & Jetpack Compose)
* Android Emulator / perangkat fisik minimal Android 7.0 (API 24)
* Backend **`0189_API_LapanganKu`** sedang berjalan di `http://localhost:3000` (diakses dari Emulator melalui `http://10.0.2.2:3000/api/`)

### Langkah Menjalankan
1. **Jalankan server backend terlebih dahulu:**
   Ikuti panduan pada repository `BimoFr/0189_API_LapanganKu` hingga server Express & MySQL aktif di port `3000`.
2. **Clone repository mobile dan buka di Android Studio:**
   ```bash
   git clone [https://github.com/BimoFr/0189_LapanganKu.git](https://github.com/BimoFr/0189_LapanganKu.git)
   ```
3. **Sinkronisasi Gradle:**
   Tunggu proses **Gradle Sync** selesai dan pastikan seluruh dependensi terunduh.
4. **Jalankan aplikasi:**
   Pilih perangkat Emulator (misalnya Pixel 8, API 24+) lalu klik **Run (`Shift + F10`)**.

---

## 4. Status Fitur Aplikasi terhadap Final SRS

| Modul Fitur | Cakupan SRS | Status Mobile |
| :--- | :--- | :--- |
| **Fondasi Proyek, Gradle, Manifest & Core Networking** | NFR 5.1, Bagian 4.3 | Selesai |
| **Autentikasi & Otorisasi Berbasis Peran** | REQ-1 s.d. REQ-9 | Sedang dikerjakan (`modeldata/`, `apiservice/`, & `repositori/` selesai) |
| **Manajemen Lapangan (CRUDS & Foto)** | REQ-10 s.d. REQ-13 | Belum dikerjakan |
| **Manajemen Slot Jadwal (CRUDS)** | REQ-14 s.d. REQ-16 | Belum dikerjakan |
| **Booking Lapangan (CRUDS)** | REQ-17 s.d. REQ-21 | Belum dikerjakan |
| **Pembayaran Transfer/Tunai & Verifikasi (CRUDS)** | REQ-22 s.d. REQ-26 | Belum dikerjakan |
| **Ulasan & Rating Lapangan (CRUDS)** | REQ-27 s.d. REQ-30 | Belum dikerjakan |

---

## 5. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **LapanganKu Android** berdasarkan riwayat git commit aktual:

🗓️ **Minggu 1 (15 – 18 Desember 2026)**

* **Inisialisasi Proyek & Konfigurasi Gradle** (`ff1000a`, `131eb02`, `01830e8`, `7417e97`, `6d48cb8`, `8efc0ee`, `a0fdaeb`): Inisialisasi proyek Empty Activity Jetpack Compose (Kotlin DSL, `minSdk 24`), pembaruan katalog versi `libs.versions.toml`, aktivasi plugin `kotlin-serialization`, serta pemasangan dependensi `navigation-compose`, `lifecycle-viewmodel-compose`, `retrofit2-kotlinx-serialization-converter`, `kotlinx-serialization-json`, `okhttp`, `datastore-preferences`, `coil-compose`, dan `material-icons-extended`.
* **Konfigurasi Manifest, FileProvider & Resource UI** (`4546f5a`, `77c2d9a`, `0ef15b7`, `bd0a9ed`, `54f3988`, `b13c548`): Pembuatan `res/xml/file_paths.xml` untuk direktori media lokal dan cache kamera, penambahan izin `INTERNET`, `ACCESS_NETWORK_STATE`, `usesCleartextTraffic="true"`, registrasi `FileProvider` dan kelas `AplikasiLapanganKu` pada `AndroidManifest.xml`, serta penambahan `dimens.xml` dan seluruh label dasar bahasa Indonesia pada `strings.xml`.
* **Pemodelan Data API & Autentikasi (`modeldata/`)** (`dc0e094`, `fdf7016`, `2d56b1a`, `711af97`, `7f0ad9e`, `a02bf44`, `3e07a38`, `5423496`, `ff80cbd`): Implementasi DTO serialisasi JSON `ResponseApi`, `ResponseDasar`, `MetaPaginasi` (mendukung paginasi maks. 20 data per halaman sesuai NFR 5.1), `DataUser`, `RegisterRequest`, `RegisterData`, `LoginRequest`, `LoginData`, `RefreshTokenRequest`, `RefreshTokenData`, dan `LogoutRequest`.
* **Kontrak API Autentikasi (`apiservice/`)** (`40d81a4`): Implementasi interface `ServiceApiAuth` untuk endpoint `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh` (sinkron untuk `Authenticator`), dan `POST /api/auth/logout`.
* **Manajemen Sesi DataStore, Auto-Refresh JWT, Repositori Auth & DI (`repositori/`)** (`c464d21`, `7673cea`, `2b576cf`, `885dbd9`, `33beb87`, `e7c7c78`, `77e95c1`, `c99c464`, `a974b58`, `0029bd4`, `01d8908`, `5b30559`): Implementasi `TokenManager` berbasis Preferences DataStore (`sesiFlow`, simpan/perbarui/hapus sesi), `AuthInterceptor` untuk penyisipan header `Authorization: Bearer`, `TokenAuthenticator` untuk auto-refresh token saat respons `401` (maksimal 1 retry), `RepositoriAuth` & `JaringanRepositoriAuth`, `KonfigurasiApi` (`http://10.0.2.2:3000/api/`), `ContainerApp` & `DefaultContainerApp` (memisahkan klien polos `/auth/*` dengan `retrofitTerproteksi`), serta kelas `AplikasiLapanganKu`.
* **Hasil Verifikasi:** Gradle Sync berhasil tanpa error, plugin `kotlin-serialization` terverifikasi aktif untuk seluruh DTO di `modeldata/`, serta lapisan `apiservice/` dan `repositori/` (termasuk DataStore, Bearer Interceptor, Auto-Refresh Authenticator, dan `AplikasiLapanganKu`) siap disambungkan ke ViewModel dan layar Compose.
* **Rencana Lanjutan:** Implementasi package `viewmodel/` (`Helper.kt`, `PenyediaViewModel.kt`, `LoginViewModel`, `RegisterViewModel`, `SesiViewModel`), `uicontroller/` (`PetaNavigasi.kt` + `route/`), dan `view/` (Login, Register, Profil/Logout, serta Bottom Navigation berbasis peran Admin & Pelanggan) dilanjutkan uji coba end-to-end di Emulator.