package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiDashboard
import com.example.atelier.modeldata.DataDashboard

// Kontrak repository ringkasan Beranda yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryDashboard {
    // Mengambil ringkasan Beranda yang isinya menyesuaikan peran
    suspend fun getRingkasan(): DataDashboard
}

// Implementasi RepositoryDashboard yang mengambil data dari REST API
class JaringanRepositoryDashboard(
    private val serviceApiDashboard: ServiceApiDashboard
) : RepositoryDashboard {
    // Implementasi: mengambil ringkasan Beranda yang isinya menyesuaikan peran melalui Retrofit
    override suspend fun getRingkasan(): DataDashboard =
        serviceApiDashboard.getRingkasan().data ?: DataDashboard()
}
