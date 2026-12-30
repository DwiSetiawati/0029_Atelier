package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiInvoice
import com.example.atelier.modeldata.DataDetailInvoice
import com.example.atelier.modeldata.DataHapusInvoice
import com.example.atelier.modeldata.DataInvoice
import com.example.atelier.modeldata.RequestBuatInvoice
import com.example.atelier.modeldata.RequestUbahInvoice

// Kontrak repository invoice yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryInvoice {
    // Mengambil daftar invoice dengan pencarian nomor/kode pesanan dan filter status
    suspend fun getInvoice(search: String? = null, status: String? = null): List<DataInvoice>
    // Mengambil detail invoice beserta data pesanan dan klien
    suspend fun getDetailInvoice(id: Int): DataDetailInvoice
    // Membuat invoice untuk suatu pesanan (nomor otomatis, status Belum Lunas)
    suspend fun buatInvoice(pesananId: Int): DataDetailInvoice
    // Mengubah status pembayaran, metode bayar, tanggal lunas, atau nama file PDF
    suspend fun ubahInvoice(id: Int, request: RequestUbahInvoice): DataDetailInvoice
    // Menghapus invoice (hanya yang Belum Lunas)
    suspend fun hapusInvoice(id: Int): DataHapusInvoice
}

// Implementasi RepositoryInvoice yang mengambil data dari REST API
class JaringanRepositoryInvoice(
    private val serviceApiInvoice: ServiceApiInvoice
) : RepositoryInvoice {
    // Implementasi: mengambil daftar invoice dengan pencarian nomor/kode pesanan dan filter status melalui Retrofit
    override suspend fun getInvoice(search: String?, status: String?): List<DataInvoice> =
        serviceApiInvoice.getInvoice(search.bersih(), status).data.orEmpty()

    // Implementasi: mengambil detail invoice beserta data pesanan dan klien melalui Retrofit
    override suspend fun getDetailInvoice(id: Int): DataDetailInvoice =
        serviceApiInvoice.getDetailInvoice(id).data ?: throw NoSuchElementException("Invoice tidak ditemukan")

    // Implementasi: membuat invoice untuk suatu pesanan (nomor otomatis, status Belum Lunas) melalui Retrofit
    override suspend fun buatInvoice(pesananId: Int): DataDetailInvoice =
        serviceApiInvoice.buatInvoice(RequestBuatInvoice(pesananId)).data
            ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah status pembayaran, metode bayar, tanggal lunas, atau nama file PDF melalui Retrofit
    override suspend fun ubahInvoice(id: Int, request: RequestUbahInvoice): DataDetailInvoice =
        serviceApiInvoice.ubahInvoice(id, request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus invoice (hanya yang Belum Lunas) melalui Retrofit
    override suspend fun hapusInvoice(id: Int): DataHapusInvoice =
        serviceApiInvoice.hapusInvoice(id).data ?: DataHapusInvoice()
}
