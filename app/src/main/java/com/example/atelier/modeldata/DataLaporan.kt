package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Response GET /api/laporan?bulan= (REQ-LAP-01)
@Serializable
data class DataLaporan(
    val bulan: String = "",
    @SerialName("total_pendapatan")
    val totalPendapatan: Long = 0,
    @SerialName("jumlah_invoice")
    val jumlahInvoice: Int = 0,
    @SerialName("daftar_invoice")
    val daftarInvoice: List<DataInvoiceLaporan> = emptyList()
)

// Satu invoice lunas yang dihitung dalam laporan pendapatan
@Serializable
data class DataInvoiceLaporan(
    val id: Int = 0,
    @SerialName("nomor_invoice")
    val nomorInvoice: String = "",
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String = "",
    @SerialName("tanggal_lunas")
    val tanggalLunas: String = "",
    @SerialName("metode_bayar")
    val metodeBayar: String? = null,
    val total: Long = 0
)

// File CSV laporan yang tersimpan di penyimpanan lokal (REQ-LAP-03)
data class FileLaporan(
    val nama: String,
    val ukuranByte: Long,
    val terakhirDiubah: Long
)
