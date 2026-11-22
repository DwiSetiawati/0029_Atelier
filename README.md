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

**Atelier** adalah aplikasi Android untuk membantu desainer dan butik mengelola pesanan busana custom yang selama ini masih dicatat secara manual. Aplikasi ini menyimpan data klien beserta ukuran badannya, katalog desain, stok bahan, dan pesanan, sekaligus memantau status pengerjaan pesanan (**Menunggu → Dikerjakan → Selesai → Diambil**).

Aplikasi memiliki dua peran pengguna:
- **Owner** – pemilik butik/desainer, memiliki akses penuh.
- **Staff** – penjahit, hanya dapat melihat katalog dan mengerjakan pesanan yang ditugaskan kepadanya.

---

## 📄 Dokumen SRS

Dokumen *Software Requirement Specification* (SRS) menjadi acuan pengembangan aplikasi ini.

| Dokumen | Versi | File |
|---|---|---|
| SRS Bahasa Indonesia | 1.2 | [PDF](docs/SRS_Atelier_Bahasa_Indonesia.pdf) · [DOCX](docs/SRS_Atelier_Bahasa_Indonesia.docx) |
| SRS English | 1.2 | [PDF](docs/SRS_Atelier_English.pdf) · [DOCX](docs/SRS_Atelier_English.docx) |

**Riwayat revisi SRS:**

| Versi | Tanggal | Keterangan |
|---|---|---|
| 1.0 | 19/11/2026 | Versi awal SRS Atelier |
| 1.1 | 22/11/2026 | Penyederhanaan cakupan dan dokumen; database diganti PostgreSQL |
| 1.2 | 22/11/2026 | Penetapan backend Node.js + Express.js dan Supabase; pelengkapan lembar pengesahan |

---

## 🛠️ Teknologi

| Bagian | Teknologi |
|---|---|
| Aplikasi Mobile | Kotlin, Jetpack Compose, Material 3 |
| Arsitektur | MVVM (ViewModel + StateFlow + Repository) |
| Navigasi | Navigation Compose |
| Koneksi API | Retrofit + OkHttp |
| Penyimpanan Lokal | DataStore (token), Internal Storage (foto sketsa) |
| Backend | Node.js + Express.js (REST API, JWT, bcrypt) |
| Database | PostgreSQL (Supabase), dikelola dengan pgAdmin |
| Tools | Android Studio, GitHub, Postman |

---

## ✅ Status Fitur

Keterangan: ⬜ Belum · 🔄 Dikerjakan · ✅ Selesai

| No | Fitur | Peran | Status |
|---|---|---|---|
| F1 | Autentikasi (Register, Login, JWT Access & Refresh Token, Logout) | Semua | ⬜ Belum |
| F2 | Otorisasi berbasis peran (Owner & Staff) | Semua | ⬜ Belum |
| F3 | Beranda (ringkasan pesanan) | Owner, Staff | ⬜ Belum |
| F4 | CRUDS Klien | Owner | ⬜ Belum |
| F5 | CRUDS Ukuran Badan | Owner | ⬜ Belum |
| F6 | CRUDS Katalog Desain + simpan & baca foto lokal | Owner (Staff: lihat) | ⬜ Belum |
| F7 | CRUDS Bahan | Owner | ⬜ Belum |
| F8 | CRUDS Pesanan + ubah status | Owner, Staff | ⬜ Belum |

---

## 🗓️ Timeline Project

| Tahap | Periode | Status |
|---|---|---|
| Penentuan Tema & Judul | 5 – 13 November 2026 | ✅ Selesai (judul dikumpulkan 13 November 2026) |
| Penyusunan SRS | 12 – 28 November 2026 | 🔄 Berjalan (SRS v1.2 selesai 22 November 2026) |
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
- ✅ Menyusun SRS v1.0 dalam Bahasa Indonesia dan Inggris sesuai template (19 November).
- ✅ Revisi SRS v1.1: menyederhanakan cakupan fitur dan mengganti database ke PostgreSQL (22 November).
- ✅ Revisi SRS v1.2: menetapkan backend Node.js + Express.js dengan Supabase dan melengkapi lembar pengesahan (22 November).
- ✅ Membuat repository GitHub dan README progress (22 November).

### Minggu 4 (26 November – 2 Desember 2026)
- ⬜ Finalisasi SRS paling lambat 28 November 2026.
- ⬜ *(progress lainnya diisi minggu depan)*

---

## 📁 Struktur Repository saat ini

```
0029_Atelier/
├── app/                 # Source code aplikasi Android (Kotlin + Jetpack Compose)
├── gradle/              # Konfigurasi Gradle
├── docs/                # Dokumen SRS (PDF & DOCX)
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```
