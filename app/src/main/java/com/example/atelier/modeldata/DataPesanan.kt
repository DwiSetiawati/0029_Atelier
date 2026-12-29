package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Item daftar pesanan (REQ-PSN-06): kode, nama klien, desain, tahap, tenggat
@Serializable
data class DataPesanan(
    val id: Int = 0,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String = "",
    @SerialName("no_hp_klien")
    val noHpKlien: String = "",
    val tahap: String = "",
    @SerialName("tanggal_pesan")
    val tanggalPesan: String = "",
    val deadline: String = "",
    @SerialName("nama_desain")
    val namaDesain: String = ""
)

// Detail pesanan beserta data klien, ukuran badan, dan relasinya
@Serializable
data class DataDetailPesanan(
    val id: Int = 0,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("desain_id")
    val desainId: Int = 0,
    @SerialName("bahan_id")
    val bahanId: Int = 0,
    @SerialName("nama_klien")
    val namaKlien: String = "",
    @SerialName("no_hp_klien")
    val noHpKlien: String = "",
    @SerialName("alamat_klien")
    val alamatKlien: String? = null,
    @SerialName("lingkar_dada")
    val lingkarDada: Double = 0.0,
    @SerialName("lingkar_pinggang")
    val lingkarPinggang: Double = 0.0,
    @SerialName("lingkar_pinggul")
    val lingkarPinggul: Double = 0.0,
    @SerialName("panjang_lengan")
    val panjangLengan: Double = 0.0,
    @SerialName("panjang_baju")
    val panjangBaju: Double = 0.0,
    @SerialName("tanggal_pesan")
    val tanggalPesan: String = "",
    val deadline: String = "",
    @SerialName("jumlah_bahan")
    val jumlahBahan: Double = 0.0,
    @SerialName("harga_total")
    val hargaTotal: Long = 0,
    val dp: Long = 0,
    @SerialName("foto_referensi")
    val fotoReferensi: String? = null,
    val tahap: String = "",
    val catatan: String? = null,
    @SerialName("nama_desain")
    val namaDesain: String = "",
    @SerialName("kategori_desain")
    val kategoriDesain: String = "",
    @SerialName("harga_desain")
    val hargaDesain: Long = 0,
    @SerialName("nama_bahan")
    val namaBahan: String = "",
    @SerialName("jenis_bahan")
    val jenisBahan: String = "",
    @SerialName("warna_bahan")
    val warnaBahan: String = "",
    @SerialName("harga_per_meter")
    val hargaPerMeter: Long = 0,
    @SerialName("nama_staff")
    val namaStaff: String = "",
    @SerialName("invoice_id")
    val invoiceId: Int? = null,
    @SerialName("nomor_invoice")
    val nomorInvoice: String? = null,
    @SerialName("status_invoice")
    val statusInvoice: String? = null,
    @SerialName("riwayat_progres")
    val riwayatProgres: List<DataRiwayatProgres> = emptyList(),
    val feedback: List<DataFeedback> = emptyList(),
    @SerialName("riwayat_ukuran")
    val riwayatUkuran: List<DataUkuranBadan> = emptyList()
) {
    val sisaBayar: Long get() = hargaTotal - dp
}

// Ukuran badan klien (atribut komposit ukuran_badan pada ERD)
@Serializable
data class DataUkuranBadan(
    val id: Int = 0,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String? = null,
    @SerialName("tanggal_pesan")
    val tanggalPesan: String = "",
    @SerialName("lingkar_dada")
    val lingkarDada: Double = 0.0,
    @SerialName("lingkar_pinggang")
    val lingkarPinggang: Double = 0.0,
    @SerialName("lingkar_pinggul")
    val lingkarPinggul: Double = 0.0,
    @SerialName("panjang_lengan")
    val panjangLengan: Double = 0.0,
    @SerialName("panjang_baju")
    val panjangBaju: Double = 0.0
)

// Representasi tabel riwayat_progres
@Serializable
data class DataRiwayatProgres(
    val id: Int = 0,
    val tahap: String = "",
    val catatan: String? = null,
    val waktu: String = "",
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("nama_user")
    val namaUser: String = ""
)

// Body tambah / ubah pesanan (REQ-PSN-01)
@Serializable
data class RequestPesanan(
    @SerialName("nama_klien")
    val namaKlien: String,
    @SerialName("no_hp_klien")
    val noHpKlien: String,
    @SerialName("alamat_klien")
    val alamatKlien: String?,
    @SerialName("lingkar_dada")
    val lingkarDada: Double,
    @SerialName("lingkar_pinggang")
    val lingkarPinggang: Double,
    @SerialName("lingkar_pinggul")
    val lingkarPinggul: Double,
    @SerialName("panjang_lengan")
    val panjangLengan: Double,
    @SerialName("panjang_baju")
    val panjangBaju: Double,
    @SerialName("desain_id")
    val desainId: Int,
    @SerialName("bahan_id")
    val bahanId: Int,
    @SerialName("jumlah_bahan")
    val jumlahBahan: Double,
    @SerialName("user_id")
    val userId: Int,
    @SerialName("tanggal_pesan")
    val tanggalPesan: String,
    val deadline: String,
    @SerialName("harga_total")
    val hargaTotal: Long,
    val dp: Long,
    @SerialName("foto_referensi")
    val fotoReferensi: String?,
    val catatan: String?
)

// Body PATCH /api/pesanan/{id}/tahap (REQ-PRG-02)
@Serializable
data class RequestMajukanTahap(
    val catatan: String?
)

// Response DELETE /api/pesanan/{id}
@Serializable
data class DataHapusPesanan(
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("foto_referensi")
    val fotoReferensi: String? = null
)
