package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Representasi tabel feedback beserta kode pesanan dan nama penulis
@Serializable
data class DataFeedback(
    val id: Int = 0,
    @SerialName("pesanan_id")
    val pesananId: Int = 0,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String? = null,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("nama_user")
    val namaUser: String = "",
    val jenis: String = "",
    val isi: String = "",
    val waktu: String = ""
)

// REQ-FDB-01: pesanan, penulis, dan waktu terisi otomatis di server
@Serializable
data class RequestTambahFeedback(
    @SerialName("pesanan_id")
    val pesananId: Int,
    val jenis: String,
    val isi: String
)

// Body ubah feedback: hanya jenis dan isi yang dapat diubah
@Serializable
data class RequestUbahFeedback(
    val jenis: String,
    val isi: String
)
