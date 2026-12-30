package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Riwayat penggunaan bahan (SRS 3.12)
object DestinasiRiwayatBahan : DestinasiNavigasi {
    override val route = "riwayat_bahan"
    override val titleRes = R.string.riwayat_bahan_judul
    const val idArg = "idBahan"
    val routeWithArgs = "$route/{$idArg}"

    // Membuat route lengkap dengan id data, contoh "detail/5"
    fun buatRoute(id: Int) = "$route/$id"
}
