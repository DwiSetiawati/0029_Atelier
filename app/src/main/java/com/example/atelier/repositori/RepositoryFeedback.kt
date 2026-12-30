package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiFeedback
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.RequestTambahFeedback
import com.example.atelier.modeldata.RequestUbahFeedback

// Kontrak repository feedback pesanan yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryFeedback {
    // Mengambil daftar feedback dengan pencarian kode/isi, filter jenis, atau per pesanan
    suspend fun getFeedback(search: String? = null, jenis: String? = null, pesananId: Int? = null): List<DataFeedback>
    // Menambah feedback pada suatu pesanan
    suspend fun tambahFeedback(pesananId: Int, jenis: String, isi: String): DataFeedback
    // Mengubah feedback (hanya oleh penulisnya)
    suspend fun ubahFeedback(id: Int, jenis: String, isi: String): DataFeedback
    // Menghapus feedback (penulis atau Super Admin)
    suspend fun hapusFeedback(id: Int)
}

// Implementasi RepositoryFeedback yang mengambil data dari REST API
class JaringanRepositoryFeedback(
    private val serviceApiFeedback: ServiceApiFeedback
) : RepositoryFeedback {
    // Implementasi: mengambil daftar feedback dengan pencarian kode/isi, filter jenis, atau per pesanan melalui Retrofit
    override suspend fun getFeedback(search: String?, jenis: String?, pesananId: Int?): List<DataFeedback> =
        serviceApiFeedback.getFeedback(search.bersih(), jenis, pesananId).data.orEmpty()

    // Implementasi: menambah feedback pada suatu pesanan melalui Retrofit
    override suspend fun tambahFeedback(pesananId: Int, jenis: String, isi: String): DataFeedback =
        serviceApiFeedback.tambahFeedback(RequestTambahFeedback(pesananId, jenis, isi.trim())).data
            ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah feedback (hanya oleh penulisnya) melalui Retrofit
    override suspend fun ubahFeedback(id: Int, jenis: String, isi: String): DataFeedback =
        serviceApiFeedback.ubahFeedback(id, RequestUbahFeedback(jenis, isi.trim())).data
            ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus feedback (penulis atau Super Admin) melalui Retrofit
    override suspend fun hapusFeedback(id: Int) {
        serviceApiFeedback.hapusFeedback(id)
    }
}
