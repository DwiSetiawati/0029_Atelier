package com.example.atelier.uicontroller.route

import com.example.atelier.R

// Halaman pembuka: membaca sesi di DataStore (REQ-AUTH-01)
object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val titleRes = R.string.app_name
}
