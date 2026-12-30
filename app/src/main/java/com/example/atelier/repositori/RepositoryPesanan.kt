package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiPesanan
import com.example.atelier.modeldata.DataDetailPesanan
import com.example.atelier.modeldata.DataHapusPesanan
import com.example.atelier.modeldata.DataPesanan
import com.example.atelier.modeldata.DataUkuranBadan
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.RequestMajukanTahap
import com.example.atelier.modeldata.RequestPesanan

// Kontrak repository pesanan yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryPesanan {
    // Mengambil daftar pesanan dengan pencarian kode/nama/nomor HP dan filter tahap
    suspend fun getPesanan(search: String? = null, tahap: String? = null): List<DataPesanan>
    // Mengambil detail pesanan beserta riwayat progres, feedback, dan riwayat ukuran badan
    suspend fun getDetailPesanan(id: Int): DataDetailPesanan
    // Mengambil ukuran badan dari pesanan terakhir dengan nomor HP yang sama
    suspend fun getUkuranTerakhir(noHp: String): DataUkuranBadan?
    // Mengambil daftar akun Staff untuk pilihan Staff penanggung jawab
    suspend fun getStaffPenanggungJawab(): List<DataUser>
    // Menambah pesanan baru (stok bahan berkurang & riwayat tercatat di server)
    suspend fun tambahPesanan(request: RequestPesanan): DataDetailPesanan
    // Mengubah pesanan (stok bahan disesuaikan otomatis di server)
    suspend fun ubahPesanan(id: Int, request: RequestPesanan): DataDetailPesanan
    // Menghapus pesanan (hanya tahap Desain dan belum memiliki invoice)
    suspend fun hapusPesanan(id: Int): DataHapusPesanan
    // Memajukan tahap produksi pesanan satu langkah beserta catatan
    suspend fun majukanTahap(id: Int, catatan: String?): DataDetailPesanan
}

// Implementasi RepositoryPesanan yang mengambil data dari REST API
class JaringanRepositoryPesanan(
    private val serviceApiPesanan: ServiceApiPesanan
) : RepositoryPesanan {
    // Implementasi: mengambil daftar pesanan dengan pencarian kode/nama/nomor HP dan filter tahap melalui Retrofit
    override suspend fun getPesanan(search: String?, tahap: String?): List<DataPesanan> =
        serviceApiPesanan.getPesanan(search.bersih(), tahap).data.orEmpty()

    // Implementasi: mengambil detail pesanan beserta riwayat progres, feedback, dan riwayat ukuran badan melalui Retrofit
    override suspend fun getDetailPesanan(id: Int): DataDetailPesanan =
        serviceApiPesanan.getDetailPesanan(id).data ?: throw NoSuchElementException("Pesanan tidak ditemukan")

    // Implementasi: mengambil ukuran badan dari pesanan terakhir dengan nomor HP yang sama melalui Retrofit
    override suspend fun getUkuranTerakhir(noHp: String): DataUkuranBadan? =
        serviceApiPesanan.getUkuranTerakhir(noHp).data

    // Implementasi: mengambil daftar akun Staff untuk pilihan Staff penanggung jawab melalui Retrofit
    override suspend fun getStaffPenanggungJawab(): List<DataUser> =
        serviceApiPesanan.getStaffPenanggungJawab().data.orEmpty()

    // Implementasi: menambah pesanan baru (stok bahan berkurang & riwayat tercatat di server) melalui Retrofit
    override suspend fun tambahPesanan(request: RequestPesanan): DataDetailPesanan =
        serviceApiPesanan.tambahPesanan(request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah pesanan (stok bahan disesuaikan otomatis di server) melalui Retrofit
    override suspend fun ubahPesanan(id: Int, request: RequestPesanan): DataDetailPesanan =
        serviceApiPesanan.ubahPesanan(id, request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus pesanan (hanya tahap Desain dan belum memiliki invoice) melalui Retrofit
    override suspend fun hapusPesanan(id: Int): DataHapusPesanan =
        serviceApiPesanan.hapusPesanan(id).data ?: DataHapusPesanan()

    // Implementasi: memajukan tahap produksi pesanan satu langkah beserta catatan melalui Retrofit
    override suspend fun majukanTahap(id: Int, catatan: String?): DataDetailPesanan =
        serviceApiPesanan.majukanTahap(id, RequestMajukanTahap(catatan.bersih())).data
            ?: throw IllegalStateException("Respons kosong")
}
