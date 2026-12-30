package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Detail invoice + ekspor PDF (SRS 3.13)
object DestinasiDetailInvoice : DestinasiNavigasi {
    override val route = "detail_invoice"
    override val titleRes = R.string.invoice_detail
    const val idArg = "idInvoice"
    val routeWithArgs = "$route/{$idArg}"

    // Membuat route lengkap dengan id data, contoh "detail/5"
    fun buatRoute(id: Int) = "$route/$id"
}
