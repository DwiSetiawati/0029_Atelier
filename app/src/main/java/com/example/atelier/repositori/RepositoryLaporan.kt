package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiLaporan
import com.example.atelier.modeldata.DataLaporan

// Kontrak repository laporan pendapatan yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryLaporan {
    // Mengambil laporan pendapatan satu bulan (format yyyy-MM)
    suspend fun getLaporan(bulan: String): DataLaporan
}

// Implementasi RepositoryLaporan yang mengambil data dari REST API
class JaringanRepositoryLaporan(
    private val serviceApiLaporan: ServiceApiLaporan
) : RepositoryLaporan {
    // Implementasi: mengambil laporan pendapatan satu bulan (format yyyy-MM) melalui Retrofit
    override suspend fun getLaporan(bulan: String): DataLaporan =
        serviceApiLaporan.getLaporan(bulan).data ?: DataLaporan(bulan = bulan)
}
