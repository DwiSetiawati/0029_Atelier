package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Representasi tabel bahan
@Serializable
data class DataBahan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val warna: String = "",
    @SerialName("stok_meter")
    val stokMeter: Double = 0.0,
    @SerialName("harga_per_meter")
    val hargaPerMeter: Long = 0,
    @SerialName("stok_menipis")
    val stokMenipis: Boolean = false
)

// Body tambah / ubah bahan (REQ-BHN-01)
@Serializable
data class RequestBahan(
    val nama: String,
    val jenis: String,
    val warna: String,
    @SerialName("stok_meter")
    val stokMeter: Double,
    @SerialName("harga_per_meter")
    val hargaPerMeter: Long
)

// Representasi tabel riwayat_bahan (hanya dibaca, REQ-RBH-04)
@Serializable
data class DataRiwayatBahan(
    val id: Int = 0,
    @SerialName("bahan_id")
    val bahanId: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("nama_user")
    val namaUser: String = "",
    @SerialName("kode_pesanan")
    val kodePesanan: String? = null,
    val jenis: String = "",
    @SerialName("jumlah_meter")
    val jumlahMeter: Double = 0.0,
    val keterangan: String? = null,
    val waktu: String = ""
)
