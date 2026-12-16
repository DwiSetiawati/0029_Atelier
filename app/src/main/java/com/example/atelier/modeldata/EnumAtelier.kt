package com.example.atelier.modeldata

import androidx.annotation.StringRes
import com.example.atelier.R

/*
 * Nilai ENUM mengikuti Kamus Data SRS Lampiran B.4. Nama konstanta sama
 * persis dengan nilai yang dikirim/diterima dari API, sedangkan labelRes
 * adalah teks Bahasa Indonesia yang tampil di UI.
 */

// Tiga peran pengguna (SRS 2.3)
enum class Peran(@param:StringRes val labelRes: Int) {
    SUPER_ADMIN(R.string.role_super_admin),
    STAFF(R.string.role_staff),
    DESAINER(R.string.role_desainer);

    // Super Admin mewarisi seluruh hak akses Staff (generalisasi use case)
    val bisaKelolaData: Boolean get() = this != DESAINER

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): Peran? = entries.firstOrNull { it.name == nilai }
    }
}

// Urutan tahap produksi: Desain -> Potong Kain -> Jahit -> Fitting -> Selesai (REQ-PRG-01)
enum class Tahap(@param:StringRes val labelRes: Int) {
    DESAIN(R.string.tahap_desain),
    POTONG_KAIN(R.string.tahap_potong_kain),
    JAHIT(R.string.tahap_jahit),
    FITTING(R.string.tahap_fitting),
    SELESAI(R.string.tahap_selesai);

    val berikutnya: Tahap? get() = entries.getOrNull(ordinal + 1)

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): Tahap = entries.firstOrNull { it.name == nilai } ?: DESAIN
    }
}

// Kategori model busana pada katalog desain
enum class KategoriDesain(@param:StringRes val labelRes: Int) {
    KEBAYA(R.string.desain_kategori_kebaya),
    JAS(R.string.desain_kategori_jas),
    GAUN(R.string.desain_kategori_gaun),
    KEMEJA(R.string.desain_kategori_kemeja),
    LAINNYA(R.string.desain_kategori_lainnya);

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): KategoriDesain? = entries.firstOrNull { it.name == nilai }
    }
}

// Jenis feedback pengerjaan pesanan
enum class JenisFeedback(@param:StringRes val labelRes: Int) {
    KENDALA(R.string.feedback_jenis_kendala),
    PERTANYAAN(R.string.feedback_jenis_pertanyaan),
    INFORMASI(R.string.feedback_jenis_informasi);

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): JenisFeedback? = entries.firstOrNull { it.name == nilai }
    }
}

// Status pembayaran invoice
enum class StatusInvoice(@param:StringRes val labelRes: Int) {
    BELUM_LUNAS(R.string.invoice_status_belum_lunas),
    LUNAS(R.string.invoice_status_lunas);

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): StatusInvoice = entries.firstOrNull { it.name == nilai } ?: BELUM_LUNAS
    }
}

// Cara klien membayar pelunasan
enum class MetodeBayar(@param:StringRes val labelRes: Int) {
    TUNAI(R.string.invoice_metode_tunai),
    TRANSFER(R.string.invoice_metode_transfer);

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): MetodeBayar? = entries.firstOrNull { it.name == nilai }
    }
}

// Arah perubahan stok pada riwayat penggunaan bahan
enum class JenisRiwayatBahan(@param:StringRes val labelRes: Int) {
    PEMAKAIAN(R.string.riwayat_bahan_jenis_pemakaian),
    PENGEMBALIAN(R.string.riwayat_bahan_jenis_pengembalian);

    companion object {
        // Mengubah teks ENUM dari API menjadi enum Kotlin
        fun dari(nilai: String?): JenisRiwayatBahan = entries.firstOrNull { it.name == nilai } ?: PEMAKAIAN
    }
}
