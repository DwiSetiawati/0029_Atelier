package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Representasi tabel desain (katalog desain)
@Serializable
data class DataDesain(
    val id: Int = 0,
    val nama: String = "",
    val kategori: String = "",
    val harga: Long = 0,
    @SerialName("foto_sketsa")
    val fotoSketsa: String? = null,
    @SerialName("jumlah_pesanan")
    val jumlahPesanan: Int = 0
)

// Body tambah / ubah desain (REQ-DSN-01)
@Serializable
data class RequestDesain(
    val nama: String,
    val kategori: String,
    val harga: Long,
    @SerialName("foto_sketsa")
    val fotoSketsa: String?
)
