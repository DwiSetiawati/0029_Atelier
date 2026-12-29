package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Response GET /api/dashboard. Isinya berbeda sesuai peran (REQ-DASH-01..03),
 * sehingga field yang tidak dipakai suatu peran bernilai null.
 */
@Serializable
data class DataDashboard(
    val role: String = "",
    @SerialName("pesanan_aktif")
    val pesananAktif: Int? = null,
    @SerialName("pesanan_tenggat_dekat")
    val pesananTenggatDekat: List<DataPesanan>? = null,
    @SerialName("daftar_pesanan_aktif")
    val daftarPesananAktif: List<DataPesanan>? = null,
    @SerialName("pendapatan_bulan_ini")
    val pendapatanBulanIni: Long? = null,
    @SerialName("bahan_stok_menipis")
    val bahanStokMenipis: List<DataBahan>? = null,
    @SerialName("jumlah_akun")
    val jumlahAkun: List<JumlahPerPeran>? = null,
    @SerialName("invoice_belum_lunas")
    val invoiceBelumLunas: Int? = null,
    @SerialName("pesanan_per_tahap")
    val pesananPerTahap: List<JumlahPerTahap>? = null,
    @SerialName("feedback_terbaru")
    val feedbackTerbaru: List<DataFeedback>? = null
)

// Jumlah akun untuk satu peran (Beranda Super Admin)
@Serializable
data class JumlahPerPeran(
    val role: String = "",
    val jumlah: Int = 0
)

// Jumlah pesanan pada satu tahap produksi (Beranda Desainer)
@Serializable
data class JumlahPerTahap(
    val tahap: String = "",
    val jumlah: Int = 0
)
