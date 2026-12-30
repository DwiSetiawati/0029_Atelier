package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Detail bahan (SRS 3.11)
object DestinasiDetailBahan : DestinasiNavigasi {
    override val route = "detail_bahan"
    override val titleRes = R.string.bahan_detail
    const val idArg = "idBahan"
    val routeWithArgs = "$route/{$idArg}"

    // Membuat route lengkap dengan id data, contoh "detail/5"
    fun buatRoute(id: Int) = "$route/$id"
}
