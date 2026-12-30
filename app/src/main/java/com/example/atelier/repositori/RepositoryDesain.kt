package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiDesain
import com.example.atelier.modeldata.DataDesain
import com.example.atelier.modeldata.RequestDesain

// Kontrak repository katalog desain yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryDesain {
    // Mengambil katalog desain dengan pencarian nama dan filter kategori
    suspend fun getDesain(search: String? = null, kategori: String? = null): List<DataDesain>
    // Mengambil detail satu desain
    suspend fun getDetailDesain(id: Int): DataDesain
    // Menambah desain baru ke katalog
    suspend fun tambahDesain(request: RequestDesain): DataDesain
    // Mengubah data desain
    suspend fun ubahDesain(id: Int, request: RequestDesain): DataDesain
    // Menghapus desain (ditolak jika dipakai pada pesanan)
    suspend fun hapusDesain(id: Int)
}

// Implementasi RepositoryDesain yang mengambil data dari REST API
class JaringanRepositoryDesain(
    private val serviceApiDesain: ServiceApiDesain
) : RepositoryDesain {
    // Implementasi: mengambil katalog desain dengan pencarian nama dan filter kategori melalui Retrofit
    override suspend fun getDesain(search: String?, kategori: String?): List<DataDesain> =
        serviceApiDesain.getDesain(search.bersih(), kategori).data.orEmpty()

    // Implementasi: mengambil detail satu desain melalui Retrofit
    override suspend fun getDetailDesain(id: Int): DataDesain =
        serviceApiDesain.getDetailDesain(id).data ?: throw NoSuchElementException("Desain tidak ditemukan")

    // Implementasi: menambah desain baru ke katalog melalui Retrofit
    override suspend fun tambahDesain(request: RequestDesain): DataDesain =
        serviceApiDesain.tambahDesain(request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah data desain melalui Retrofit
    override suspend fun ubahDesain(id: Int, request: RequestDesain): DataDesain =
        serviceApiDesain.ubahDesain(id, request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus desain (ditolak jika dipakai pada pesanan) melalui Retrofit
    override suspend fun hapusDesain(id: Int) {
        serviceApiDesain.hapusDesain(id)
    }
}
