package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiBahan
import com.example.atelier.modeldata.DataBahan
import com.example.atelier.modeldata.DataRiwayatBahan
import com.example.atelier.modeldata.RequestBahan

// Kontrak repository bahan kain yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryBahan {
    // Mengambil daftar bahan dengan pencarian nama atau warna
    suspend fun getBahan(search: String? = null): List<DataBahan>
    // Mengambil detail satu bahan
    suspend fun getDetailBahan(id: Int): DataBahan
    // Mengambil riwayat penggunaan satu bahan (cari kode pesanan, filter jenis)
    suspend fun getRiwayatBahan(id: Int, search: String? = null, jenis: String? = null): List<DataRiwayatBahan>
    // Menambah bahan baru beserta stok awal
    suspend fun tambahBahan(request: RequestBahan): DataBahan
    // Mengubah data bahan, termasuk menambah stok
    suspend fun ubahBahan(id: Int, request: RequestBahan): DataBahan
    // Menghapus bahan (ditolak jika sudah pernah dipakai)
    suspend fun hapusBahan(id: Int)
}

// Implementasi RepositoryBahan yang mengambil data dari REST API
class JaringanRepositoryBahan(
    private val serviceApiBahan: ServiceApiBahan
) : RepositoryBahan {
    // Implementasi: mengambil daftar bahan dengan pencarian nama atau warna melalui Retrofit
    override suspend fun getBahan(search: String?): List<DataBahan> =
        serviceApiBahan.getBahan(search.bersih()).data.orEmpty()

    // Implementasi: mengambil detail satu bahan melalui Retrofit
    override suspend fun getDetailBahan(id: Int): DataBahan =
        serviceApiBahan.getDetailBahan(id).data ?: throw NoSuchElementException("Bahan tidak ditemukan")

    // Implementasi: mengambil riwayat penggunaan satu bahan (cari kode pesanan, filter jenis) melalui Retrofit
    override suspend fun getRiwayatBahan(id: Int, search: String?, jenis: String?): List<DataRiwayatBahan> =
        serviceApiBahan.getRiwayatBahan(id, search.bersih(), jenis).data.orEmpty()

    // Implementasi: menambah bahan baru beserta stok awal melalui Retrofit
    override suspend fun tambahBahan(request: RequestBahan): DataBahan =
        serviceApiBahan.tambahBahan(request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah data bahan, termasuk menambah stok melalui Retrofit
    override suspend fun ubahBahan(id: Int, request: RequestBahan): DataBahan =
        serviceApiBahan.ubahBahan(id, request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus bahan (ditolak jika sudah pernah dipakai) melalui Retrofit
    override suspend fun hapusBahan(id: Int) {
        serviceApiBahan.hapusBahan(id)
    }
}
