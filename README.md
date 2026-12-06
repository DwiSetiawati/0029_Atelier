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

---

## 📌 Deskripsi Singkat

**Atelier** adalah aplikasi Android untuk membantu desainer dan butik mengelola pesanan busana custom yang selama ini masih dicatat secara manual. Atelier mencatat pesanan beserta data klien dan riwayat ukuran badannya, katalog desain, stok bahan beserta riwayat penggunaannya, invoice, feedback pengerjaan, serta progres produksi:

**Desain → Potong Kain → Jahit → Fitting → Selesai**

Aplikasi memiliki tiga peran pengguna:
- **Super Admin** – pengelola tertinggi. Dapat memakai seluruh fitur, mendaftarkan dan mengelola akun, serta melihat laporan pendapatan.
- **Staff** – pegawai operasional. Mengelola pesanan, katalog desain, bahan, invoice, feedback, dan progres pesanan.
- **Desainer** – perancang busana. Hanya dapat melihat dan memantau pesanan, progres, feedback, dan katalog desain.

---

## 📄 Dokumen SRS

Dokumen *Software Requirement Specification* (SRS) menjadi acuan pengembangan aplikasi ini.

| Dokumen | Versi | File |
|---|---|---|
| SRS Atelier (terbaru) | 2.0 | [PDF](docs/Atelier_SRS_0029_v2.0_final.pdf) |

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

## 🛠️ Teknologi

| Bagian | Teknologi |
|---|---|
| Aplikasi Mobile | Kotlin 2.0+, Jetpack Compose (BOM 2025.x), Material 3 |
| Arsitektur | MVVM (ViewModel + StateFlow + Repository) |
| Navigasi | Navigation Compose 2.8 |
| Koneksi API | Retrofit 2.11 + OkHttp 4.12 |
| Penyimpanan Lokal | DataStore (token & peran), Internal Storage (foto sketsa, foto referensi, PDF invoice, CSV laporan) |
| Pembuatan PDF | PdfDocument (Android SDK) |
| Backend | Node.js 20 LTS + Express.js 4.21 (jsonwebtoken, bcrypt, mysql2) |
| Database | MySQL 8.0, dikelola dengan MySQL Workbench |
| Tools | Android Studio, Visual Studio Code, GitHub, Postman |

---

## ✅ Status Fitur

Keterangan: ⬜ Belum · 🔄 Dikerjakan · ✅ Selesai

| No | Fitur | Peran | Status |
|---|---|---|---|
| F1 | Autentikasi (Login, pembaruan sesi dengan refresh token, Logout di halaman Profil) | Semua | ⬜ Belum |
| F2 | Registrasi dan Manajemen Akun (CRUDS akun) | Super Admin | ⬜ Belum |
| F3 | Otorisasi tiga peran (Super Admin, Staff, Desainer) | Semua | ⬜ Belum |
| F4 | Beranda (ringkasan sesuai peran) | Semua | ⬜ Belum |
| F5 | CRUDS Pesanan + data klien, ukuran badan, dan foto referensi | Staff, Super Admin | ⬜ Belum |
| F6 | Pemantauan pesanan, progres, dan feedback | Desainer | ⬜ Belum |
| F7 | Progres Produksi (Desain → Potong Kain → Jahit → Fitting → Selesai) | Staff, Super Admin | ⬜ Belum |
| F8 | CRUDS Feedback pesanan | Staff, Super Admin | ⬜ Belum |
| F9 | CRUDS Katalog Desain + simpan & baca foto sketsa lokal | Staff, Super Admin (Desainer: lihat) | ⬜ Belum |
| F10 | CRUDS Bahan + pengurangan stok otomatis | Staff, Super Admin | ⬜ Belum |
| F11 | Riwayat Penggunaan Bahan | Staff, Super Admin | ⬜ Belum |
| F12 | CRUDS Invoice + ekspor PDF | Staff, Super Admin | ⬜ Belum |
| F13 | Laporan Pendapatan + ekspor CSV | Super Admin | ⬜ Belum |

---

## 🗓️ Timeline Project

| Tahap | Periode | Status |
|---|---|---|
| Penentuan Tema & Judul | 5 – 13 November 2026 | ✅ Selesai (judul dikumpulkan 13 November 2026) |
| Penyusunan SRS | 12 – 28 November 2026 | ✅ Selesai (SRS v1.4 dikumpulkan 28 November 2026) |
| Perbaikan SRS hasil pemeriksaan | 4 Desember 2026 | ✅ Selesai (SRS v2.0) |
| Pengembangan Aplikasi | *menyusul* | ⬜ Belum |

---

## 📅 Progress Mingguan

### Minggu 1 (5 – 11 November 2026) – Penentuan Tema & Judul
- ✅ Mempelajari Pedoman Project Akhir PAM 2026.
- ✅ Membandingkan beberapa ide project dan memilih tema **Bisnis** dengan ide aplikasi manajemen pesanan busana custom (11 November).

### Minggu 2 (12 – 18 November 2026) – Finalisasi Judul & Mulai SRS
- ✅ Menetapkan nama aplikasi **Atelier** beserta judul dan deskripsi singkat (12 November).
- ✅ Mengumpulkan tema, judul, dan deskripsi melalui formulir pengumpulan Tugas Project Akhir (13 November).
- ✅ Memasuki tahap penyusunan SRS (dibuka 12 November).

### Minggu 3 (19 – 25 November 2026) – Penyusunan & Revisi SRS
- ✅ Menyusun SRS v1.0 sesuai template (19 November).
- ✅ Revisi SRS v1.1: menyederhanakan cakupan fitur dan dokumen (22 November).
- ✅ Revisi SRS v1.2: menetapkan backend Node.js + Express.js dan melengkapi lembar pengesahan (22 November).
- ✅ Membuat repository GitHub dan README progress (22 November).

### Minggu 4 (26 November – 2 Desember 2026) – Melengkapi SRS
- ✅ Revisi SRS v1.3: menambahkan diagram UML, ERD, dan kamus data (26 November).
- ✅ Menyelesaikan SRS v1.4 dan mengunggahnya ke repository (28 – 29 November).

### Minggu 5 (3 – 9 Desember 2026) – Perbaikan SRS Hasil Pemeriksaan
- ✅ Revisi SRS v1.5: memperbaiki hasil pemeriksaan kesesuaian SRS, antara lain gambar arsitektur, activity diagram, use case diagram, ERD, urutan stimulus/respons, versi komponen, akronim, dan referensi (4 Desember).
- ✅ Revisi SRS v2.0: perombakan menyeluruh menjadi tiga peran (Super Admin, Staff, Desainer), registrasi akun oleh Super Admin, serta penambahan fitur feedback, invoice, riwayat penggunaan bahan, dan laporan pendapatan (4 Desember).
- ✅ Mengunggah SRS v2.0 ke repository dan memperbarui README (6 Desember).
- ⬜ *(progress lainnya diisi minggu depan)*

---

## 📁 Struktur Repository Saat Ini

```
0029_Atelier/
├── app/                 # Source code aplikasi Android (Kotlin + Jetpack Compose)
├── gradle/              # Konfigurasi Gradle
├── docs/                # Dokumen SRS
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```
