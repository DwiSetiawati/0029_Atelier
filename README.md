# Atelier – Aplikasi Manajemen Pesanan Busana Custom

Tugas Project Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**
Program Studi Teknologi Informasi – Universitas Muhammadiyah Yogyakarta

| | |
|---|---|
| **Nama** | Dwi Setiawati |
| **NIM** | 20240140029 |
| **Tema** | Bisnis |
| **Dosen Pengampu** | Haris Setyawan, S.T., M.Eng. |
| **Instruktur** | Pascal Pahlevi Pasha |
| **Asisten** | Gibran Fathoni Belva |

| Repository | Link |
|---|---|
| Mobile (Kotlin + Jetpack Compose) | https://github.com/DwiSetiawati/0029_Atelier |
| API (Node.js + Express.js + MySQL) | https://github.com/DwiSetiawati/0029_API_Atelier |

---

## 1. Deskripsi Singkat

**Atelier** adalah aplikasi Android untuk membantu desainer dan butik mengelola pesanan busana custom yang selama ini masih dicatat secara manual. Atelier mencatat pesanan beserta data klien dan riwayat ukuran badannya, katalog desain, stok bahan beserta riwayat penggunaannya, invoice, feedback pengerjaan, serta progres produksi:

**Desain → Potong Kain → Jahit → Fitting → Selesai**

Aplikasi memiliki tiga peran pengguna:
- **Super Admin** – pengelola tertinggi. Dapat memakai seluruh fitur, mendaftarkan dan mengelola akun, serta melihat laporan pendapatan.
- **Staff** – pegawai operasional. Mengelola pesanan, katalog desain, bahan, invoice, feedback, dan progres pesanan.
- **Desainer** – perancang busana. Hanya dapat melihat dan memantau pesanan, progres, feedback, dan katalog desain.

---

## 2. Dokumen SRS

Dokumen *Software Requirement Specification* (SRS) menjadi acuan pengembangan aplikasi ini.

| Dokumen | Versi | File |
|---|---|---|
| SRS Atelier (terbaru) | 2.0 | [PDF](docs/Atelier_SRS_0029_v2.0%20(final).pdf) |

Semua versi SRS sebelumnya dapat dilihat di folder [`docs`](docs).

**Riwayat revisi SRS:**

| Versi | Tanggal | Keterangan |
|---|---|---|
| 1.0 | 19/11/2026 | Versi awal SRS Atelier |
| 1.1 | 22/11/2026 | Penyederhanaan cakupan dan dokumen |
| 1.2 | 22/11/2026 | Penetapan backend Node.js + Express.js; pelengkapan lembar pengesahan |
| 1.3 | 26/11/2026 | Penambahan diagram UML, ERD, dan kamus data |
| 1.4 | 28/11/2026 | Versi sebelum perbaikan hasil pemeriksaan kesesuaian SRS |
| 1.5 | 04/12/2026 | Perbaikan hasil pemeriksaan: menambah gambar arsitektur; memperbaiki activity diagram, use case diagram, dan ERD; menambah urutan stimulus/respons, versi komponen, akronim, dan referensi |
| 2.0 | 04/12/2026 | Perombakan menyeluruh: tiga peran (Super Admin, Staff, Desainer); registrasi akun oleh Super Admin; logout di halaman Profil; fitur feedback, invoice, dan riwayat penggunaan bahan; use case dengan include/extend dan skenario; ERD, RAT, dan kamus data dengan kolom Constraint; semua diagram diperbarui |

---

## 3. Teknologi

| Bagian | Teknologi |
|---|---|
| Aplikasi Mobile | Kotlin 2.0+, Jetpack Compose (BOM 2025.06), Material 3 |
| Arsitektur | MVVM (ViewModel + Repository), state di ViewModel, Composable tidak memanggil API langsung |
| Navigasi | Navigation Compose 2.8 |
| Koneksi API | Retrofit 2.11 + OkHttp 4.12, parsing JSON dengan kotlinx.serialization |
| Autentikasi | JWT access token (15 menit) + refresh token (7 hari), pembaruan sesi otomatis |
| Penyimpanan Lokal | DataStore (token & peran), internal storage (foto sketsa, foto referensi, PDF invoice, CSV laporan) |
| Pembuatan PDF | PdfDocument (Android SDK) |
| Backend | Node.js 20+ & Express.js 4.21 (jsonwebtoken, bcrypt, mysql2, express-validator) |
| Database | MySQL 8.0 (9 tabel), tanpa Room |
| Tools | Android Studio, Visual Studio Code, GitHub, Postman, MySQL Workbench |

---

## 4. Status Fitur

Keterangan: ⬜ Belum · 🔄 Dikerjakan · ✅ Selesai

| No | Fitur | Peran | Status |
|---|---|---|---|
| F1 | Autentikasi (Login, pembaruan sesi dengan refresh token, Logout di halaman Profil) | Semua | ✅ Selesai |
| F2 | Registrasi dan Manajemen Akun (CRUDS akun) | Super Admin | ✅ Selesai |
| F3 | Otorisasi tiga peran (menu & hak akses berbeda, diperiksa juga di server) | Semua | ✅ Selesai |
| F4 | Beranda (ringkasan sesuai peran) | Semua | ✅ Selesai |
| F5 | CRUDS Pesanan + data klien, ukuran badan (riwayat ukuran), dan foto referensi | Staff, Super Admin | ✅ Selesai |
| F6 | Pemantauan pesanan, progres, dan feedback (hanya-baca) | Desainer | ✅ Selesai |
| F7 | Progres Produksi (Desain → Potong Kain → Jahit → Fitting → Selesai) | Staff, Super Admin | ✅ Selesai |
| F8 | CRUDS Feedback pesanan | Staff, Super Admin | ✅ Selesai |
| F9 | CRUDS Katalog Desain + simpan & baca foto sketsa lokal | Staff, Super Admin (Desainer: lihat) | ✅ Selesai |
| F10 | CRUDS Bahan + pengurangan stok otomatis | Staff, Super Admin | ✅ Selesai |
| F11 | Riwayat Penggunaan Bahan | Staff, Super Admin | ✅ Selesai |
| F12 | CRUDS Invoice + ekspor PDF | Staff, Super Admin | ✅ Selesai |
| F13 | Laporan Pendapatan + ekspor & baca CSV | Super Admin | ✅ Selesai |

---

## 5. Pemenuhan Persyaratan Minimal Pedoman

| Persyaratan | Pemenuhan di Atelier |
|---|---|
| Authentication | Login, registrasi akun oleh Super Admin, JWT access token & refresh token |
| Authorization | Tiga peran (Super Admin, Staff, Desainer) dengan menu berbeda; server menolak 401/403 |
| Navigasi | Navigation Compose (`uicontroller/PetaNavigasi.kt`) |
| State Management | MVVM (`viewmodel/`, `repositori/`, `view/`) |
| Minimal 4 entitas | 9 tabel: users, refresh_tokens, desain, bahan, pesanan, riwayat_progres, feedback, invoice, riwayat_bahan |
| Minimal 5 CRUDS | Akun, pesanan, feedback, desain, bahan, invoice (6 CRUDS) |
| REST API | Backend buatan sendiri (repo `0029_API_Atelier`), JSON |
| Database | MySQL 8.0, tanpa Room |
| File Storage | Simpan & baca foto sketsa, foto referensi, PDF invoice, dan CSV laporan di internal storage |
| UI/UX | Seluruh tampilan Jetpack Compose + Material 3 |

---

## 6. Struktur Project (MVVM)

```
app/src/main/java/com/example/atelier/
├── apiservice/      # Interface Retrofit seluruh endpoint REST API
├── modeldata/       # Data class JSON & enum (Model)
├── repositori/      # Repository, SessionManager (DataStore), interceptor & authenticator JWT,
│                    # penyimpanan lokal (foto, PDF, CSV), ContainerApp (dependency injection)
├── viewmodel/       # State & logika setiap halaman (ViewModel)
├── view/            # Halaman Jetpack Compose (View)
│   └── komponen/    # Komponen UI yang dipakai ulang
├── uicontroller/    # Navigation Compose & rute halaman
├── utilitas/        # Format rupiah, angka, dan tanggal
└── ui/theme/        # Warna, gradien, tipografi, dan tema Material 3
```

---

## 7. Cara Menjalankan

### a. Backend & Database
1. Clone repo API `0029_API_Atelier`, lalu jalankan `npm install`.
2. Salin `.env.example` menjadi `.env`, lalu isi password MySQL dan secret JWT.
3. Buat database, tabel, dan data demo: `npm run db:demo`.
4. Jalankan server: `npm start` (catat alamat "jaringan lokal" yang tampil, contoh `http://192.168.1.10:3000/api/`).

### b. Aplikasi Android
1. Buka project ini di Android Studio dan tunggu Gradle Sync selesai.
2. **Emulator:** langsung jalankan (otomatis memakai `http://10.0.2.2:3000/api/`).
3. **HP fisik:** HP dan laptop harus satu Wi-Fi. Tambahkan baris berikut di `local.properties`, lalu Sync Gradle:
   ```
   api.base.url=http://192.168.1.10:3000/api/
   ```
4. Klik **Run ▶**.

---

## 8. Akun Demo

| Peran | Email | Password |
|---|---|---|
| Super Admin | superadmin@atelier.com | atelier123 |
| Staff | staff@atelier.com | atelier123 |
| Desainer | desainer@atelier.com | atelier123 |

---

## 9. Tangkapan Layar

> Tangkapan layar diambil dari emulator dengan login sebagai **Super Admin** dan disimpan di folder `docs/screenshots/`.

| Login | Beranda | Pesanan | Detail Pesanan |
|---|---|---|---|
| ![Login](docs/screenshots/login.png) | ![Beranda](docs/screenshots/beranda.png) | ![Pesanan](docs/screenshots/pesanan.png) | ![Detail Pesanan](docs/screenshots/detail_pesanan.png) |

| Katalog | Detail Desain | Bahan | Detail Bahan |
|---|---|---|---|
| ![Katalog](docs/screenshots/katalog.png) | ![Detail Desain](docs/screenshots/detail_desain.png) | ![Bahan](docs/screenshots/bahan.png) | ![Detail Bahan](docs/screenshots/detail_bahan.png) |

| Invoice | Detail Invoice | Laporan | Feedback |
|---|---|---|---|
| ![Invoice](docs/screenshots/invoice.png) | ![Detail Invoice](docs/screenshots/detail_invoice.png) | ![Laporan](docs/screenshots/laporan.png) | ![Feedback](docs/screenshots/feedback.png) |

| Akun |
|---|
| ![Akun](docs/screenshots/akun.png) |

---

## 10. Timeline Project

| Tahap | Periode | Status |
|---|---|---|
| Penentuan Tema & Judul | 5 – 13 November 2026 | ✅ Selesai (judul dikumpulkan 13 November 2026) |
| Penyusunan SRS | 12 – 28 November 2026 | ✅ Selesai (SRS v1.4 dikumpulkan 28 November 2026) |
| Perbaikan SRS hasil pemeriksaan | 4 Desember 2026 | ✅ Selesai (SRS v2.0) |
| Pengembangan Backend REST API | 5 – 7 Desember 2026 | ✅ Selesai |
| Pengembangan Aplikasi Android | 13 – 30 Desember 2026 | ✅ Selesai |
| Pengujian & Presentasi | Januari 2027 | 🔄 Dikerjakan |

---

## 11. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek Atelier yang disusun berdasarkan riwayat git commit.

### 🗓️ Minggu 1 (5 – 11 November 2026) – Penentuan Tema & Judul
- **Studi Pedoman & Pemilihan Ide**: mempelajari Pedoman Project Akhir PAM 2026, lalu memilih tema **Bisnis** dengan ide aplikasi manajemen pesanan busana custom (11 November).

### 🗓️ Minggu 2 (12 – 18 November 2026) – Finalisasi Judul & Mulai SRS
- **Finalisasi Judul**: menetapkan nama aplikasi **Atelier** beserta judul dan deskripsi singkat, lalu mengumpulkannya melalui formulir Tugas Project Akhir (12 – 13 November).

### 🗓️ Minggu 3 (19 – 25 November 2026) – Penyusunan & Revisi SRS
- **SRS v1.0 – v1.2**: menyusun SRS sesuai template, menyederhanakan cakupan, dan menetapkan backend Node.js + Express.js (19 – 22 November).
- **Inisialisasi Repository** (`ae499e1`, `69f56df`, `3bf5f15`, `aa90e93`, `3c38433`): initial commit, mengunggah SRS v1.2 (Bahasa Indonesia & Inggris), dan README progress (22 November).

### 🗓️ Minggu 4 (26 November – 2 Desember 2026) – Melengkapi SRS
- **SRS v1.3 – v1.4** (`c2d660e`): menambahkan diagram UML, ERD, dan kamus data, lalu mengunggah SRS v1.4 (26 – 29 November).

### 🗓️ Minggu 5 (3 – 9 Desember 2026) – Perbaikan SRS & Backend REST API
- **SRS v1.5 & v2.0** (`61fa8f0`, `aaa81ac`): memperbaiki hasil pemeriksaan kesesuaian SRS, merombak menjadi tiga peran, serta menambah fitur feedback, invoice, riwayat penggunaan bahan, dan laporan pendapatan; memperbarui README (4 – 6 Desember).
- **Skema Database** (repo `0029_API_Atelier`: `6c34050`): skema MySQL 9 tabel sesuai kamus data SRS pada `schema.sql` (5 Desember).
- **Setup Backend, Utilitas & Middleware** (repo `0029_API_Atelier`: `7019989`): setup project Express.js, konfigurasi koneksi database & transaksi, utilitas response/error/token JWT, middleware autentikasi & otorisasi peran, serta validasi dasar (6 Desember).
- **Service, Controller & Routes Backend** (repo `0029_API_Atelier`: `6a1eac4`): validasi, service, controller, dan routes untuk autentikasi, akun, pesanan, desain, bahan, riwayat bahan, feedback, invoice, laporan, dan dashboard, entry point server, seeder akun demo, serta README backend (7 Desember).

### 🗓️ Minggu 6 (10 – 16 Desember 2026) – Resource UI & Model Awal
- **String Resource per Fitur** (`adceacf`, `b8989d1`, `c2c1b9d`, `78e7cc9`, `7ad05f0`, `3bb3890`, `0a7c1a1`, `6bc6f0e`, `cb52070`, `ca36e0b`, `b86020e`, `c91ca09`, `d32098a`, `1a43d14`, `0e303a6`, `f4f5cde`): string tombol, state data, pesan error, dialog, peran & menu, login, profil, akun, beranda, tahap progres, pesanan, feedback, katalog, bahan, riwayat bahan, invoice, laporan, dan aksesibilitas pada `strings.xml`.
- **Konfigurasi Project** (`9bf2111`, `d0641fc`): sinkronisasi dengan repository GitHub dan konfigurasi project Android Studio.
- **Model Data Dasar** (`cb2757f`, `798f6a0`): format response API serta enum peran, tahap, kategori, jenis feedback, status, dan metode bayar.

### 🗓️ Minggu 7 (17 – 23 Desember 2026) – Model Data Autentikasi & Desain
- **Model Data** (`a6f7268`, `8f6d46c`): model login, refresh token, data user, serta data dan request desain.

### 🗓️ Minggu 8 (24 – 30 Desember 2026) – Aplikasi Android
- **Model Data Lanjutan** (`27d5293`, `ed13226`, `6185289`, `a26e5fe`, `78a99f7`, `7e42ecb`): bahan & riwayat bahan, pesanan & ukuran badan, feedback, invoice, laporan, dan ringkasan beranda.
- **Koneksi API & Utilitas** (`ca12734`, `7f28899`): interface Retrofit seluruh endpoint serta format rupiah, angka, dan tanggal.
- **Sistem Autentikasi & Sesi** (`a8c6fa6`, `3ffd3a9`, `1633e65`, `2fa9017`): penyimpanan token dengan DataStore, header Bearer token, pembaruan access token otomatis, dan repository login/profil/logout.
- **Penyimpanan Lokal** (`507702e`): simpan & baca foto sketsa dan foto referensi, ekspor PDF invoice (PdfDocument), serta ekspor & baca CSV laporan.
- **Repository & Dependency Injection** (`c4ea251`, `bcab69d`, `65e52a8`, `e6bdbd4`, `10f0e70`, `baa66a9`, `c69c995`, `9e15366`, `0da5a38`, `bad780d`): repository seluruh fitur, ContainerApp (Retrofit & OkHttp), dan konversi pesan error.
- **Konfigurasi, Resource & Tema** (`fb39512`, `bdc8a89`, `bb5a46e`, `aa24bd0`, `0be044a`, `0b768da`, `7d3a73c`, `9ed54a7`, `4f71c6b`, `b778549`, `c45dca0`, `49b38cf`, `cb24ee4`, `f7b04d6`): dependency Gradle, minSdk 26, base URL API, palet warna, gradien, tipografi, tema Material 3, izin internet, dan FileProvider.
- **Navigasi** (`8500096`, `4198c98`, `71536a6`, `aaa848d`, `e8391d2`, `52c59f7`, `5039132`, `9d548a2`, `0931b9e`, `e9a7399`, `915d4c2`, `8393228`, `feee5b5`, `0004987`, `280d8bd`, `ccb836c`, `2b7e7d3`, `7a9a848`, `17c49a4`): rute seluruh halaman, Navigation Compose, menu bawah sesuai peran, dan pengalihan sesi login/logout.
- **ViewModel (MVVM)** (`97490da`, `35a8880`, `af0d5ec`, `7c8b878`, `6d84844`, `21e701d`, `913e536`, `1a20227`, `3805e3e`, `0a6a652`, `b17948a`, `d9c3770`, `645aa42`, `b37505a`): state dan logika login, profil, beranda, akun, desain, bahan, pesanan, feedback, invoice, dan laporan.
- **Komponen UI** (`2ebaefa`, `4a4b97d`, `3120f55`, `f6ae907`, `29b9994`, `b39b4cb`, `db3a371`, `0839f4f`, `f937356`, `95dd872`): header, kartu & item daftar, badge status, pencarian & filter, tampilan memuat/kosong/gagal, dialog, form bottom sheet, pemilih foto, contoh warna kain, dan grafik.
- **Halaman Autentikasi & Beranda** (`ad3a73f`, `477dbfe`, `84b0921`, `6800a38`): splash, login, profil & logout, dan beranda sesuai peran.
- **Halaman Pesanan, Progres & Feedback** (`7969ffd`, `22a5ee5`, `9327ab7`, `4ae3c78`): CRUDS pesanan, riwayat ukuran badan, majukan tahap, dan CRUDS feedback.
- **Halaman Katalog & Bahan** (`466ddd6`, `276b165`, `ee10c16`, `8baef0a`, `7d58731`, `a439326`, `21b5119`): CRUDS desain dengan foto sketsa, CRUDS bahan, dan riwayat penggunaan bahan.
- **Halaman Invoice, Akun, Laporan & Lainnya** (`607b016`, `62793f7`, `6aa3c1a`, `cbd17f5`, `4ece906`, `46d1093`): CRUDS invoice & ekspor PDF, registrasi & manajemen akun, laporan pendapatan & ekspor CSV, menu lainnya, dan MainActivity.

---

## 12. Struktur Repository

```
0029_Atelier/
├── app/                 # Source code aplikasi Android (Kotlin + Jetpack Compose)
├── gradle/              # Konfigurasi Gradle & versi library
├── docs/                # Dokumen SRS dan tangkapan layar
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```
