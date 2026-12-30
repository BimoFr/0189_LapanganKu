# LapanganKu — Aplikasi Mobile Android (`0189_LapanganKu`)

Aplikasi mobile Android **LapanganKu** (pemesanan lapangan futsal dan badminton) yang dikembangkan untuk Tugas Akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

- **Pengembang:** Bimo Fadhlurrahman (NIM: `20240140189`)
- **Repository Mobile:** `BimoFr/0189_LapanganKu`
- **Repository API:** `BimoFr/0189_API_LapanganKu`
- **Acuan Spesifikasi:** Final SRS LapanganKu v0.1 (`REQ-1` s.d. `REQ-30`)

---

## 1. Teknologi & Arsitektur

- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3 — *Light Theme Emerald Green*), Gradle Kotlin DSL (`libs.versions.toml`)
- **Minimum SDK:** API 24 (Android 7.0 Nougat)
- **Arsitektur:** MVVM (*Model–View–ViewModel*) dengan *Dependency Injection* manual (`ContainerApp` & `PenyediaViewModel`)
- **Navigasi:** Jetpack Navigation Compose (`navigation-compose`)
- **Jaringan & Serialisasi:** Retrofit, OkHttp + Logging Interceptor, dan `kotlinx.serialization`
- **Penyimpanan Sesi:** Preferences DataStore (tanpa Room, seluruh data operasional dari REST API MySQL)
- **Pemuatan Gambar & Media:** Coil Compose + `FileProvider` (galeri & kamera lokal)

---

## 2. Struktur Package Proyek (`com.example.lapanganku`)

- `modeldata/` — DTO JSON respons API & paginasi (`DataApi`), autentikasi (`DataAuth`), lapangan (`DataLapangan`), slot jadwal (`DataSlot`), pemesanan (`DataBooking`), pembayaran (`DataPembayaran`), serta ulasan & rating (`DataUlasan`, `DataDaftarUlasan`)
- `apiservice/` — Kontrak endpoint Retrofit ke backend REST API (`ServiceApiAuth`, `ServiceApiLapangan`, `ServiceApiSlot`, `ServiceApiBooking`, `ServiceApiPembayaran`, `ServiceApiUlasan`)
- `repositori/` — `TokenManager` (DataStore), `AuthInterceptor`, `TokenAuthenticator` (auto-refresh JWT `401`), `MediaHelper` (`FileProvider` galeri/kamera + validasi JPG/PNG maks. 2 MB), `RepositoriAuth`, `RepositoriLapangan`, `RepositoriSlot`, `RepositoriBooking`, `RepositoriPembayaran`, `RepositoriUlasan`, `ContainerApp`, dan `AplikasiLapanganKu`
- `viewmodel/` — `Helper` (parsing error API, formatter, & utilitas waktu WIB batas 92 hari), `LoginViewModel`, `RegisterViewModel`, `SesiViewModel` (reaktif DataStore), `DaftarLapanganViewModel` (`DaftarLapangan.kt`), `DetailLapanganViewModel`, `FormLapanganViewModel`, `AdminSlotViewModel`, `FormSlotViewModel`, `BuatBookingViewModel`, `DaftarBookingViewModel`, `KirimPembayaranViewModel`, `DaftarPembayaranViewModel`, `FormUlasanViewModel`, dan `PenyediaViewModel`
- `ui/theme/` — *Design System* terpusat *Light Theme Emerald Green* (`Color.kt`, `Shape.kt`, `Type.kt`, `Theme.kt`)
- `uicontroller/` — `PetaNavigasi.kt` (`LapanganKuApp`, `NavigasiAuth`, `NavigasiPelanggan`, `NavigasiAdmin`, `BarNavigasiBawah`) dan definisi destinasi rute (`route/`: Auth, Pelanggan, serta Admin)
- `view/` — Komponen reusable *Design System* (`LapanganTopAppBar`, `KomponenGlobal`, `KomponenLapangan`, `KomponenSlot`, `KomponenBooking`, `KomponenPembayaran`, `KomponenUlasan`), layar Autentikasi & Profil (`HalamanSplash`, `HalamanLogin`, `HalamanRegister`, `HalamanProfil`), layar Pelanggan (`HalamanBerandaPelanggan`, `HalamanDetailLapangan`, `HalamanBookingPelanggan`), serta layar Admin (`HalamanAdminLapangan`, `HalamanFormLapangan`, `HalamanAdminSlot`, `HalamanAdminBooking`, `HalamanAdminPembayaran`)

---

## 3. Cara Menjalankan Proyek

### Prasyarat
- Android Studio (mendukung Gradle Kotlin DSL & Jetpack Compose)
- Android Emulator / perangkat fisik minimal Android 7.0 (API 24)
- Backend **`0189_API_LapanganKu`** sedang berjalan di `http://localhost:3000` (diakses dari Emulator melalui `http://10.0.2.2:3000/api/`)

### Langkah Menjalankan
1. **Jalankan server backend terlebih dahulu:**
   Ikuti panduan pada repository `BimoFr/0189_API_LapanganKu` hingga server Express & MySQL aktif di port `3000`.
2. **Clone repository mobile dan buka di Android Studio:**
   ```bash
   git clone https://github.com/BimoFr/0189_LapanganKu
   ```
3. **Sinkronisasi Gradle:**
   Tunggu proses **Gradle Sync** selesai dan pastikan seluruh dependensi terunduh.
4. **Jalankan aplikasi:**
   Pilih perangkat Emulator (misalnya Pixel 8, API 24+) lalu klik **Run (`Shift + F10`)**.

---

## 4. Status Fitur Aplikasi terhadap Final SRS

| Modul Fitur | Cakupan SRS | Status Mobile |
| :--- | :--- | :--- |
| **Fondasi Proyek, Gradle, Manifest, Core Networking & Design System** | NFR 5.1, Bagian 4.3 | Selesai |
| **Autentikasi & Otorisasi Berbasis Peran** | REQ-1 s.d. REQ-9 | Selesai (terintegrasi & lolos uji Emulator) |
| **Manajemen Lapangan (CRUDS & Foto)** | REQ-10 s.d. REQ-13 | Selesai (CRUDS, pencarian, filter jenis, paginasi, upload galeri/kamera & lolos uji Emulator) |
| **Manajemen Slot Jadwal (CRUDS)** | REQ-14 s.d. REQ-16 | Selesai (input manual sesuai SRS, filter tanggal/status, pencarian jam, *DatePicker* terkunci 92 hari & *TimePicker* 24 jam, anti-overlap `409`, proteksi slot `dipesan` & lolos uji Emulator) |
| **Booking Lapangan (CRUDS)** | REQ-17 s.d. REQ-21 | Selesai (pesan slot + catatan, kode `BK-...`, pencarian kode/nama, filter status, ubah catatan, batal otomatis pulihkan slot, kelola status & hapus booking Admin, serta lolos uji Emulator) |
| **Pembayaran Transfer/Tunai & Verifikasi (CRUDS)** | REQ-22 s.d. REQ-26 | Selesai (pilih metode Transfer/Tunai, upload bukti transfer galeri/kamera maks. 2 MB, hapus pembayaran `menunggu`, unggah ulang jika ditolak, preview bukti & verifikasi terima/tolak wajib alasan oleh Admin, serta lolos uji Emulator) |
| **Ulasan & Rating Lapangan (CRUDS)** | REQ-27 s.d. REQ-30 | Selesai (tulis/ubah ulasan khusus Pelanggan pada booking `selesai`, filter rating 1–5 & pencarian komentar, hapus ulasan milik sendiri, moderasi hapus oleh Admin, hitung ulang rata-rata rating otomatis & lolos uji Emulator) |

---

## 5. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **LapanganKu Android** berdasarkan riwayat git commit aktual:

🗓️ **Minggu 1 (15 – 18 Desember 2026)**

- **Inisialisasi Proyek & Konfigurasi Gradle** (`ff1000a`, `131eb02`, `01830e8`, `7417e97`, `6d48cb8`, `8efc0ee`, `a0fdaeb`): Inisialisasi proyek Empty Activity Jetpack Compose (Kotlin DSL, `minSdk 24`), pembaruan katalog versi `libs.versions.toml`, aktivasi plugin `kotlin-serialization`, serta pemasangan dependensi `navigation-compose`, `lifecycle-viewmodel-compose`, `retrofit2-kotlinx-serialization-converter`, `kotlinx-serialization-json`, `okhttp`, `datastore-preferences`, `coil-compose`, dan `material-icons-extended`.
- **Konfigurasi Manifest, FileProvider & Resource UI** (`4546f5a`, `77c2d9a`, `0ef15b7`, `bd0a9ed`, `54f3988`, `b13c548`): Pembuatan `res/xml/file_paths.xml` untuk direktori media lokal dan cache kamera, penambahan izin `INTERNET`, `ACCESS_NETWORK_STATE`, `usesCleartextTraffic="true"`, registrasi `FileProvider` dan kelas `AplikasiLapanganKu` pada `AndroidManifest.xml`, serta penambahan `dimens.xml` dan seluruh label dasar bahasa Indonesia pada `strings.xml`.
- **Pemodelan Data API & Autentikasi (`modeldata/`)** (`dc0e094`, `fdf7016`, `2d56b1a`, `711af97`, `7f0ad9e`, `a02bf44`, `3e07a38`, `5423496`, `ff80cbd`): Implementasi DTO serialisasi JSON `ResponseApi`, `ResponseDasar`, `MetaPaginasi` (mendukung paginasi maks. 20 data per halaman sesuai NFR 5.1), `DataUser`, `RegisterRequest`, `RegisterData`, `LoginRequest`, `LoginData`, `RefreshTokenRequest`, `RefreshTokenData`, dan `LogoutRequest`.
- **Kontrak API Autentikasi (`apiservice/`)** (`40d81a4`): Implementasi interface `ServiceApiAuth` untuk endpoint `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh` (sinkron untuk `Authenticator`), dan `POST /api/auth/logout`.
- **Manajemen Sesi DataStore, Auto-Refresh JWT, Repositori Auth & DI (`repositori/`)** (`c464d21`, `7673cea`, `2b576cf`, `885dbd9`, `33beb87`, `e7c7c78`, `77e95c1`, `c99c464`, `a974b58`, `0029bd4`, `01d8908`, `5b30559`): Implementasi `TokenManager` berbasis Preferences DataStore (`sesiFlow`, simpan/perbarui/hapus sesi), `AuthInterceptor` untuk penyisipan header `Authorization: Bearer`, `TokenAuthenticator` untuk auto-refresh token saat respons `401` (maksimal 1 retry), `RepositoriAuth` & `JaringanRepositoriAuth`, `KonfigurasiApi` (`http://10.0.2.2:3000/api/`), `ContainerApp` & `DefaultContainerApp` (memisahkan klien polos `/auth/*` dengan `retrofitTerproteksi`), serta kelas `AplikasiLapanganKu`.
- **Dokumentasi Awal (`README.md`)** (`686c2ab`): Penambahan dokumentasi arsitektur proyek, panduan menjalankan aplikasi, dan pencatatan progres Minggu 1.
- **Hasil Verifikasi:** Gradle Sync berhasil tanpa error, plugin `kotlin-serialization` terverifikasi aktif untuk seluruh DTO di `modeldata/`, serta lapisan `apiservice/` dan `repositori/` siap disambungkan ke ViewModel dan layar Compose.

🗓️ **Minggu 2 (26 – 27 Desember 2026)**

- **Utilitas ViewModel & Formatter (`viewmodel/Helper.kt`)** (`31bf734`, `36a6705`, `4593799`, `9682853`, `79550b7`, `4dba851`, `06f8409`): Implementasi `InfoErrorApi`, `pesanDariKode`, `parseErrorResponse` (mendukung error per-field JSON dari backend), `pesanDariException`, serta utilitas `formatRupiah`, `formatJam`, `formatTanggal`, dan `formatLabelStatus`.
- **ViewModel Autentikasi, Sesi Reaktif & DI Factory (`viewmodel/`)** (`74248f6`, `fdcfe98`, `1b44547`, `916a654`, `e8f8461`, `93e90f4`): Implementasi `LoginViewModel` (`UIStateLogin`, validasi email/password, pemetaan error API), `RegisterViewModel` (`UIStateRegister`, validasi nama/email/no HP/password, penanganan `409 Conflict`), `SesiViewModel` (mengamati `sesiFlow` DataStore via `StateFlow` dan menangani proses logout), serta `PenyediaViewModel` (*manual ViewModelProvider factory*).
- **Definisi Rute Navigasi Berbasis Peran (`uicontroller/route/`)** (`3e8e5a8`, `c741c49`, `8232581`, `4661be1`): Pembuatan kontrak `DestinasiNavigasi` serta definisi rute terpisah untuk Autentikasi (`DestinasiLogin`, `DestinasiRegister`), Pelanggan (`DestinasiBerandaPelanggan`, `DestinasiBookingPelanggan`, `DestinasiProfilPelanggan`), dan Admin (`DestinasiAdminLapangan`, `DestinasiAdminSlot`, `DestinasiAdminBooking`, `DestinasiAdminPembayaran`, `DestinasiAdminProfil`).
- **Design System Terpusat *Light Theme Emerald Green* (`ui/theme/`) & Dokumentasi** (`ec5824c`, `36b1cb3`, `aa15c37`, `ca226d7`, `a958336`): Penerapan identitas visual *Modern Sporty Premium* pada `Color.kt`, `Shape.kt`, `Theme.kt`, dan `Type.kt` serta pembaruan dokumentasi `README.md`.
- **Komponen Global Reusable (`view/LapanganTopAppBar.kt` & `view/KomponenGlobal.kt`)** (`4ff30fb`, `4c3c567`, `769c0ea`, `08d4e0b`, `55480ba`, `a0ba90c`, `e8f8bc4`, `7053a60`, `eeb26ba`, `bee4136`, `e74e137`, `5ccf95c`, `f379ef2`): Implementasi `LapanganTopAppBar`, `TombolUtama`, `TombolSekunder`, `TombolDestruktif`, `InputTeksLapangan`, `InputPasswordLapangan`, `KartuPermukaan`, `BannerPesan`, `LencanaStatus`, `DialogKonfirmasi`, `LayarMemuat`, `LayarError`, dan `LayarKosong`.
- **Layar Autentikasi, Profil & Placeholder Tab (`view/`)** (`813a6a7`, `4f492c8`, `3929eff`, `2c42097`, `d7e9839`, `fbf8fe3`, `72a8001`, `fb2efb9`, `b7d4655`, `ca9d20b`, `694effb`, `63ed4ec`, `62b7494`, `91d8b75`, `82f8270`, `a49d27d`, `09a9bc7`, `84974d1`, `fb29185`, `0729e2e`, `8139ca0`, `19cb371`, `6083fa4`, `450325d`, `17a29fc`, `d13414b`): Implementasi `HalamanSplash` (pembacaan sesi DataStore), `HalamanLogin`, `HalamanRegister` (validasi per-field & toast berhasil), `HalamanProfil` (info sesi, inisial avatar, badge peran, dan tombol Logout dengan `DialogKonfirmasi`), serta `HalamanPlaceholderTab`.
- **Navigasi Berbasis Peran, Entry Point & Update Dokumentasi (`PetaNavigasi.kt`, `MainActivity.kt`, `README.md`)** (`2ed9f39`, `dfdac3e`, `388ed49`, `1b48aa3`, `dcdb436`, `bbb174b`, `f2fd811`, `7dfb5ab`, `844bac3`): Implementasi `LapanganKuApp` berbasis `StatusSesi`, `NavigasiAuth`, `NavigasiPelanggan` (3 tab bawah), `NavigasiAdmin` (5 tab bawah), `BarNavigasiBawah`, pembaruan `MainActivity.kt` dengan *edge-to-edge light system bars*, serta pencatatan selesai `REQ-1`–`REQ-9`.
- **Modul Lapangan — Data, API, MediaHelper & Repositori (`REQ-10`–`REQ-13`)** (`c5b6bdc`, `4adfd28`, `cd5b0c0`, `2607547`, `f3300ab`, `74b8ebf`, `fbc0c5f`, `df66b79`, `e29e470`): Implementasi `DataLapangan`, kontrak *multipart* & CRUDS `ServiceApiLapangan`, helper media reusable `MediaHelper` (`FileProvider` kamera & validasi JPG/PNG maks. 2 MB), `RepositoriLapangan` & `JaringanRepositoriLapangan`, serta pendaftaran `repositoriLapangan` pada `ContainerApp`.
- **Modul Lapangan — ViewModel & DI Factory (`viewmodel/`)** (`1cf33ba`, `01542b5`, `9010dfd`, `476cd02`, `6c0a57b`, `566f4f1`, `b8a7cd2`, `36e903a`, `b6ce68d`, `a5d73de`, `28645c3`): Implementasi `DaftarLapanganViewModel` (pencarian, filter jenis, paginasi maks. 20 item, dan hapus lapangan dengan penanganan `409`), `DetailLapanganViewModel`, `FormLapanganViewModel` (mode tambah/ubah, validasi per-field, persiapan upload *multipart*), serta pendaftaran initializer pada `PenyediaViewModel`.
- **Modul Lapangan — Rute, Komponen, Layar UI & Integrasi Navigasi (`uicontroller/` & `view/`)** (`75fe6a8`, `e80a1e4`, `9caa790`, `a8b6510`, `8f41a16`, `b9d8dd1`, `ea46a73`, `14d9558`, `7a845df`, `f20bbcb`, `ec5f96e`, `5d51bc0`, `b320ef4`, `1c8af41`, `d2cd009`, `7864b17`, `d0c7384`, `2f61b25`, `dbd423b`, `48006ff`, `36dcdc3`, `95ae2a6`, `5de3f14`, `7e93d61`, `0fcb7f8`, `8f752fd`, `166e29f`): Penambahan rute `DestinasiDetailLapangan`, `DestinasiTambahLapangan`, dan `DestinasiEditLapangan`; komponen `KomponenLapangan.kt` (`GambarLapangan`, `BarPencarianLapangan`, `BarFilterJenisLapangan`, `LencanaJenisOlahraga`, `BarisRating`, `KartuLapanganPelanggan`, `KartuLapanganAdmin`); layar `HalamanBerandaPelanggan`, `HalamanDetailLapangan`, `HalamanAdminLapangan` (dialog konfirmasi hapus & auto-refresh `SavedStateHandle`), `HalamanFormLapangan` (pilih galeri/kamera + preview foto); serta penyambungan penuh pada `PetaNavigasi.kt` dengan penyembunyian *bottom bar* di layar detail/form.
- **Penutupan Dokumentasi Minggu 2 (`README.md`)** (`9a88bd7`): Pencatatan progres akhir Minggu 2 dan pembaruan status selesai Modul Lapangan (`REQ-10`–`REQ-13`).
- **Hasil Verifikasi:** Build Gradle berhasil tanpa error dan seluruh skenario **Autentikasi (`REQ-1`–`REQ-9`)** serta **Manajemen Lapangan (`REQ-10`–`REQ-13`)** lolos uji *end-to-end* di Emulator Pixel 8 terhadap backend `0189_API_LapanganKu`.

🗓️ **Minggu 3 (28 – 30 Desember 2026)**

- **Modul Slot Jadwal — Data, API, Repositori & DI (`REQ-14`–`REQ-16`)** (`de88258`, `72aeabb`, `74a36cd`, `3704125`, `6fd143c`): Implementasi DTO `DataSlot` dan `SlotRequest`, kontrak CRUDS `ServiceApiSlot` (`GET/POST /api/lapangan/:id/slots`, `PUT/DELETE /api/slots/:id`), `RepositoriSlot` & `JaringanRepositoriSlot`, serta pendaftaran `serviceApiSlot` dan `repositoriSlot` pada `ContainerApp`.
- **Modul Slot Jadwal — Utilitas Waktu WIB, ViewModel & DI Factory (`viewmodel/`)** (`d2fee04`, `ba1cb6c`, `7a3574a`, `247986e`, `4676063`, `878806f`, `6c095db`, `73cc973`, `c97f6ce`): Penambahan konstanta `MAKS_HARI_SLOT` (92 hari) dan helper tanggal/jam WIB kompatibel `minSdk 24` (`Calendar` & `SimpleDateFormat`) di `Helper.kt`; perluasan `DetailLapanganViewModel` untuk memuat, memfilter, dan memilih slot; implementasi `AdminSlotViewModel` dan `FormSlotViewModel`; serta pembaruan initializer pada `PenyediaViewModel`.
- **Modul Slot Jadwal — Komponen UI, Layar, Navigasi & Dokumentasi (`view/`, `uicontroller/`, `README.md`)** (`adc997c`, `ae2ba0e`, `a96b012`, `08c2529`, `4ffe01f`, `24c6675`, `327df03`, `9e3ec61`, `c8cf7e8`, `5897d12`, `6041a18`, `f662a5f`, `8c57534`, `902be48`, `507ffc8`): Pembuatan `KomponenSlot.kt` (`DialogPilihTanggalSlot` terkunci hari ini s.d. +92 hari, `DialogPilihJamSlot` 24 jam, `BarFilterTanggalCepat`, `BarFilterStatusSlot`, `KartuSlotPelanggan`, `KartuSlotAdmin`); integrasi jadwal pada `HalamanDetailLapangan`; implementasi `HalamanAdminSlot` dengan penguncian otomatis slot berstatus `dipesan`; penyambungan rute tab `Slot` di `PetaNavigasi.kt`; serta pembaruan progres `README.md`.
- **Modul Booking — Data, API, Repositori & DI (`REQ-17`–`REQ-21`)** (`809cb97`, `a2a4cb3`, `8a07a2c`, `c305d74`): Implementasi DTO pemesanan (`DataBooking` lengkap dengan relasi user, slot, pembayaran, ulasan, dan request pembuatan/pembaruan), kontrak CRUDS `ServiceApiBooking`, `RepositoriBooking` & `JaringanRepositoriBooking`, serta pendaftaran `serviceApiBooking` dan `repositoriBooking` di `ContainerApp`.
- **Modul Booking — ViewModel & DI Factory (`viewmodel/`)** (`959c35f`, `b36bc9e`, `aec7108`, `9b96874`, `60d7b04`, `851e683`, `f358cdf`, `bdd03a6`, `7f7767c`, `f500373`, `ffbfd22`, `3060bf3`): Implementasi `BuatBookingViewModel` (validasi slot & catatan maks. 255 karakter, penanganan konflik `409`), `DaftarBookingViewModel` (pencarian kode `BK-...`/nama pelanggan, filter status, paginasi, ubah catatan, pembatalan Pelanggan, pembaruan status & hapus data oleh Admin), serta registrasi di `PenyediaViewModel`.
- **Modul Booking — Komponen UI, Layar & Navigasi (`view/` & `uicontroller/`)** (`9482c2e`, `173fa7a`, `87c6924`, `89daa6d`, `116fd0a`, `705f094`, `7cacb14`, `dc16d92`, `8c62f9a`, `fd0d5a5`, `eaa4ac3`): Pembuatan `KomponenBooking.kt` (`BarFilterStatusBooking`, `KartuBookingPelanggan`, `KartuBookingAdmin`, `SheetKonfirmasiBooking`, `DialogUbahCatatanBooking`); layar `HalamanBookingPelanggan` dan `HalamanAdminBooking`; integrasi konfirmasi pemesanan slot pada `HalamanDetailLapangan`; serta penyambungan rute tab Booking Pelanggan & Admin di `PetaNavigasi.kt`.
- **Modul Pembayaran & Verifikasi — Data, API, Repositori, ViewModel & DI (`REQ-22`–`REQ-26`)** (`b00f8cc`, `99a7c0a`, `118b004`, `4c87152`, `e5cd651`, `389de22`, `10bc479`, `d9f022b`, `1c7550f`, `bf7eb93`, `3a3c4d3`, `d04dfd5`, `15a8b2b`, `ceb1713`, `0497e8b`): Implementasi DTO `DataPembayaran` & `VerifikasiPembayaranRequest`, kontrak *multipart* & verifikasi `ServiceApiPembayaran`, `RepositoriPembayaran` & `JaringanRepositoriPembayaran`, `KirimPembayaranViewModel` (Transfer + bukti via `MediaHelper`, Tunai, serta hapus pembayaran `menunggu`), `DaftarPembayaranViewModel` (pencarian, filter status, paginasi, terima/tolak wajib alasan), serta pendaftaran di `ContainerApp` dan `PenyediaViewModel`.
- **Modul Pembayaran & Verifikasi — Komponen UI, Layar, Navigasi & Perapian Ikon (`view/` & `uicontroller/`)** (`8752d12`, `6f63adc`, `79535c2`, `5aedbc4`, `8482011`, `39c049a`, `592a5fc`, `c960b95`, `e073288`, `86790ff`, `5c6a865`): Pembuatan `KomponenPembayaran.kt` (`BarFilterStatusPembayaran`, `SheetKirimPembayaran` galeri/kamera, `KartuPembayaranAdmin`, `DialogPreviewBuktiTransfer`, `DialogTolakPembayaran`); integrasi tombol bayar, unggah ulang, dan batalkan pembayaran `menunggu` pada `HalamanBookingPelanggan`; layar `HalamanAdminPembayaran`; penyambungan rute tab Pembayaran di `PetaNavigasi.kt`; serta pembaruan ikon `AutoMirrored` pada `KomponenBooking` dan `KomponenPembayaran`.
- **Modul Ulasan & Rating — Data, API, Repositori, ViewModel & DI (`REQ-27`–`REQ-30`)** (`a0c07fa`, `af514f4`, `31b0103`, `eb16f71`, `3344b58`, `a5d439a`, `765cf10`, `ddbad6d`, `e5796b4`, `e8c8578`, `915118b`, `3720a28`, `6446778`, `28bad43`, `dcb8bbc`, `9153125`): Implementasi DTO `DataUlasan`, `DataDaftarUlasan` (menyesuaikan struktur respons objek backend), `CreateUlasanRequest`, & `UpdateUlasanRequest`; `ServiceApiUlasan` & `RepositoriUlasan`; pendaftaran di `ContainerApp`; `FormUlasanViewModel` (tambah/ubah rating `1–5` & komentar maks. 500 karakter); perluasan `DetailLapanganViewModel` (daftar ulasan, pencarian komentar, filter bintang, paginasi, moderasi/hapus ulasan + refresh otomatis `rata_rata_rating`); serta pendaftaran di `PenyediaViewModel`.
- **Modul Ulasan & Rating — Komponen UI, Integrasi Layar & Navigasi (`view/` & `uicontroller/`)** (`4490695`, `ebb9eff`, `e90f2fa`, `767b015`, `1a69a47`, `6942d1e`, `9d6769a`, `f1b0cad`): Pembuatan `KomponenUlasan.kt` (`BarFilterRatingUlasan`, `BarisBintangStatis`, `PemilihBintangRating`, `KartuUlasan`, `SheetFormUlasan`); integrasi tombol **Tulis Ulasan** & **Ubah Ulasan** pada booking berstatus `selesai` di `HalamanBookingPelanggan`; integrasi daftar ulasan, pencarian, filter rating, edit/hapus milik sendiri, serta **Hapus (Moderasi)** khusus Admin pada `HalamanDetailLapangan`; serta pengiriman `userIdSaatIni` di `PetaNavigasi.kt`.
- **Perapian Akhir & Pembersihan Kode (`view/`)** (`fba9269`, `ba3e1b6`): Pembaruan `LapanganTopAppBar.kt` menggunakan `TopAppBarDefaults.topAppBarColors` untuk menghilangkan *warning deprecated* Material 3 serta penghapusan `HalamanPlaceholderTab.kt` yang sudah tidak digunakan setelah seluruh tab terhubung.
- **Hasil Verifikasi Akhir:** Build Gradle berhasil tanpa error maupun *warning*, dan seluruh cakupan Final SRS (**`REQ-1` s.d. `REQ-30`** — Autentikasi, Manajemen Lapangan, Manajemen Slot Jadwal, Booking, Pembayaran & Verifikasi Transfer/Tunai, hingga Ulasan & Rating + Moderasi Admin) lolos uji *end-to-end* di Emulator Pixel 8 terhadap backend `0189_API_LapanganKu`.