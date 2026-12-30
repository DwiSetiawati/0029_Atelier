package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Detail desain (SRS 3.10)
object DestinasiDetailDesain : DestinasiNavigasi {
    override val route = "detail_desain"
    override val titleRes = R.string.desain_detail
    const val idArg = "idDesain"
    val routeWithArgs = "$route/{$idArg}"

    // Membuat route lengkap dengan id data, contoh "detail/5"
    fun buatRoute(id: Int) = "$route/$id"
}
