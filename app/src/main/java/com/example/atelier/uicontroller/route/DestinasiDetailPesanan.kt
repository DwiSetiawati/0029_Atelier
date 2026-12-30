package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Detail pesanan, progres, feedback (SRS 3.6 - 3.9)
object DestinasiDetailPesanan : DestinasiNavigasi {
    override val route = "detail_pesanan"
    override val titleRes = R.string.pesanan_detail
    const val idArg = "idPesanan"
    val routeWithArgs = "$route/{$idArg}"

    // Membuat route lengkap dengan id data, contoh "detail/5"
    fun buatRoute(id: Int) = "$route/$id"
}
