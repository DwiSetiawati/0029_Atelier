package com.example.atelier.apiservice

import com.example.atelier.modeldata.DataBahan
import com.example.atelier.modeldata.DataDashboard
import com.example.atelier.modeldata.DataDesain
import com.example.atelier.modeldata.DataDetailInvoice
import com.example.atelier.modeldata.DataDetailPesanan
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.DataHapusInvoice
import com.example.atelier.modeldata.DataHapusPesanan
import com.example.atelier.modeldata.DataInvoice
import com.example.atelier.modeldata.DataLaporan
import com.example.atelier.modeldata.DataLogin
import com.example.atelier.modeldata.DataPesanan
import com.example.atelier.modeldata.DataRefresh
import com.example.atelier.modeldata.DataRiwayatBahan
import com.example.atelier.modeldata.DataUkuranBadan
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.RequestBahan
import com.example.atelier.modeldata.RequestBuatInvoice
import com.example.atelier.modeldata.RequestDesain
import com.example.atelier.modeldata.RequestLogin
import com.example.atelier.modeldata.RequestMajukanTahap
import com.example.atelier.modeldata.RequestPesanan
import com.example.atelier.modeldata.RequestRefreshToken
import com.example.atelier.modeldata.RequestTambahFeedback
import com.example.atelier.modeldata.RequestUbahFeedback
import com.example.atelier.modeldata.RequestUbahInvoice
import com.example.atelier.modeldata.RequestUser
import com.example.atelier.modeldata.ResponseApi
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/*
 * Endpoint REST API Atelier mengikuti SRS 4.3.
 * Header "Authorization: Bearer <token>" ditambahkan oleh AuthInterceptor,
 * sedangkan pembaruan access token ditangani TokenAuthenticator.
 */

// POST /api/auth/login, /refresh, /logout dan GET /api/auth/me
interface ServiceApiAuth {
    // Login dengan email & password; server mengirim access token, refresh token, dan peran (POST /api/auth/login)
    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): ResponseApi<DataLogin>

    // Meminta access token baru memakai refresh token (pembaruan sesi otomatis) (POST /api/auth/refresh)
    @POST("auth/refresh")
    suspend fun refresh(@Body request: RequestRefreshToken): ResponseApi<DataRefresh>

    // Logout: refresh token dihapus di server lalu sesi di perangkat dihapus (POST /api/auth/logout)
    @POST("auth/logout")
    suspend fun logout(@Body request: RequestRefreshToken): ResponseApi<JsonElement>

    // Mengambil data akun yang sedang login (nama, email, peran) (GET /api/auth/me)
    @GET("auth/me")
    suspend fun me(): ResponseApi<DataUser>
}

// GET /api/dashboard (isi sesuai peran)
interface ServiceApiDashboard {
    // Mengambil ringkasan Beranda yang isinya menyesuaikan peran (GET /api/dashboard)
    @GET("dashboard")
    suspend fun getRingkasan(): ResponseApi<DataDashboard>
}

// /api/users - Super Admin
interface ServiceApiUser {
    // Mengambil daftar akun dengan pencarian nama/email dan filter peran (GET /api/users)
    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null
    ): ResponseApi<List<DataUser>>

    // Mendaftarkan (register) akun baru (POST /api/users)
    @POST("users")
    suspend fun tambahUser(@Body request: RequestUser): ResponseApi<DataUser>

    // Mengubah data akun (password opsional) (PUT /api/users/{id})
    @PUT("users/{id}")
    suspend fun ubahUser(@Path("id") id: Int, @Body request: RequestUser): ResponseApi<DataUser>

    // Menghapus akun (DELETE /api/users/{id})
    @DELETE("users/{id}")
    suspend fun hapusUser(@Path("id") id: Int): ResponseApi<JsonElement>
}

// /api/pesanan - GET semua peran; POST, PUT, DELETE, PATCH Staff & Super Admin
interface ServiceApiPesanan {
    // Mengambil daftar pesanan dengan pencarian kode/nama/nomor HP dan filter tahap (GET /api/pesanan)
    @GET("pesanan")
    suspend fun getPesanan(
        @Query("search") search: String? = null,
        @Query("tahap") tahap: String? = null
    ): ResponseApi<List<DataPesanan>>

    // Mengambil detail pesanan beserta riwayat progres, feedback, dan riwayat ukuran badan (GET /api/pesanan/{id})
    @GET("pesanan/{id}")
    suspend fun getDetailPesanan(@Path("id") id: Int): ResponseApi<DataDetailPesanan>

    // Mengambil ukuran badan dari pesanan terakhir dengan nomor HP yang sama (GET /api/pesanan/ukuran-terakhir)
    @GET("pesanan/ukuran-terakhir")
    suspend fun getUkuranTerakhir(@Query("no_hp") noHp: String): ResponseApi<DataUkuranBadan>

    // Mengambil daftar akun Staff untuk pilihan Staff penanggung jawab (GET /api/pesanan/staff)
    @GET("pesanan/staff")
    suspend fun getStaffPenanggungJawab(): ResponseApi<List<DataUser>>

    // Menambah pesanan baru (stok bahan berkurang & riwayat tercatat di server) (POST /api/pesanan)
    @POST("pesanan")
    suspend fun tambahPesanan(@Body request: RequestPesanan): ResponseApi<DataDetailPesanan>

    // Mengubah pesanan (stok bahan disesuaikan otomatis di server) (PUT /api/pesanan/{id})
    @PUT("pesanan/{id}")
    suspend fun ubahPesanan(@Path("id") id: Int, @Body request: RequestPesanan): ResponseApi<DataDetailPesanan>

    // Menghapus pesanan (hanya tahap Desain dan belum memiliki invoice) (DELETE /api/pesanan/{id})
    @DELETE("pesanan/{id}")
    suspend fun hapusPesanan(@Path("id") id: Int): ResponseApi<DataHapusPesanan>

    // Memajukan tahap produksi pesanan satu langkah beserta catatan (PATCH /api/pesanan/{id}/tahap)
    @PATCH("pesanan/{id}/tahap")
    suspend fun majukanTahap(
        @Path("id") id: Int,
        @Body request: RequestMajukanTahap
    ): ResponseApi<DataDetailPesanan>
}

// /api/feedback - GET semua peran; POST, PUT, DELETE Staff & Super Admin
interface ServiceApiFeedback {
    // Mengambil daftar feedback dengan pencarian kode/isi, filter jenis, atau per pesanan (GET /api/feedback)
    @GET("feedback")
    suspend fun getFeedback(
        @Query("search") search: String? = null,
        @Query("jenis") jenis: String? = null,
        @Query("pesanan_id") pesananId: Int? = null
    ): ResponseApi<List<DataFeedback>>

    // Menambah feedback pada suatu pesanan (POST /api/feedback)
    @POST("feedback")
    suspend fun tambahFeedback(@Body request: RequestTambahFeedback): ResponseApi<DataFeedback>

    // Mengubah feedback (hanya oleh penulisnya) (PUT /api/feedback/{id})
    @PUT("feedback/{id}")
    suspend fun ubahFeedback(@Path("id") id: Int, @Body request: RequestUbahFeedback): ResponseApi<DataFeedback>

    // Menghapus feedback (penulis atau Super Admin) (DELETE /api/feedback/{id})
    @DELETE("feedback/{id}")
    suspend fun hapusFeedback(@Path("id") id: Int): ResponseApi<JsonElement>
}

// /api/desain - GET semua peran; POST, PUT, DELETE Staff & Super Admin
interface ServiceApiDesain {
    // Mengambil katalog desain dengan pencarian nama dan filter kategori (GET /api/desain)
    @GET("desain")
    suspend fun getDesain(
        @Query("search") search: String? = null,
        @Query("kategori") kategori: String? = null
    ): ResponseApi<List<DataDesain>>

    // Mengambil detail satu desain (GET /api/desain/{id})
    @GET("desain/{id}")
    suspend fun getDetailDesain(@Path("id") id: Int): ResponseApi<DataDesain>

    // Menambah desain baru ke katalog (POST /api/desain)
    @POST("desain")
    suspend fun tambahDesain(@Body request: RequestDesain): ResponseApi<DataDesain>

    // Mengubah data desain (PUT /api/desain/{id})
    @PUT("desain/{id}")
    suspend fun ubahDesain(@Path("id") id: Int, @Body request: RequestDesain): ResponseApi<DataDesain>

    // Menghapus desain (ditolak jika dipakai pada pesanan) (DELETE /api/desain/{id})
    @DELETE("desain/{id}")
    suspend fun hapusDesain(@Path("id") id: Int): ResponseApi<JsonElement>
}

// /api/bahan - Staff & Super Admin
interface ServiceApiBahan {
    // Mengambil daftar bahan dengan pencarian nama atau warna (GET /api/bahan)
    @GET("bahan")
    suspend fun getBahan(@Query("search") search: String? = null): ResponseApi<List<DataBahan>>

    // Mengambil detail satu bahan (GET /api/bahan/{id})
    @GET("bahan/{id}")
    suspend fun getDetailBahan(@Path("id") id: Int): ResponseApi<DataBahan>

    // Mengambil riwayat penggunaan satu bahan (cari kode pesanan, filter jenis) (GET /api/bahan/{id}/riwayat)
    @GET("bahan/{id}/riwayat")
    suspend fun getRiwayatBahan(
        @Path("id") id: Int,
        @Query("search") search: String? = null,
        @Query("jenis") jenis: String? = null
    ): ResponseApi<List<DataRiwayatBahan>>

    // Menambah bahan baru beserta stok awal (POST /api/bahan)
    @POST("bahan")
    suspend fun tambahBahan(@Body request: RequestBahan): ResponseApi<DataBahan>

    // Mengubah data bahan, termasuk menambah stok (PUT /api/bahan/{id})
    @PUT("bahan/{id}")
    suspend fun ubahBahan(@Path("id") id: Int, @Body request: RequestBahan): ResponseApi<DataBahan>

    // Menghapus bahan (ditolak jika sudah pernah dipakai) (DELETE /api/bahan/{id})
    @DELETE("bahan/{id}")
    suspend fun hapusBahan(@Path("id") id: Int): ResponseApi<JsonElement>
}

// /api/invoice - Staff & Super Admin
interface ServiceApiInvoice {
    // Mengambil daftar invoice dengan pencarian nomor/kode pesanan dan filter status (GET /api/invoice)
    @GET("invoice")
    suspend fun getInvoice(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): ResponseApi<List<DataInvoice>>

    // Mengambil detail invoice beserta data pesanan dan klien (GET /api/invoice/{id})
    @GET("invoice/{id}")
    suspend fun getDetailInvoice(@Path("id") id: Int): ResponseApi<DataDetailInvoice>

    // Membuat invoice untuk suatu pesanan (nomor otomatis, status Belum Lunas) (POST /api/invoice)
    @POST("invoice")
    suspend fun buatInvoice(@Body request: RequestBuatInvoice): ResponseApi<DataDetailInvoice>

    // Mengubah status pembayaran, metode bayar, tanggal lunas, atau nama file PDF (PUT /api/invoice/{id})
    @PUT("invoice/{id}")
    suspend fun ubahInvoice(@Path("id") id: Int, @Body request: RequestUbahInvoice): ResponseApi<DataDetailInvoice>

    // Menghapus invoice (hanya yang Belum Lunas) (DELETE /api/invoice/{id})
    @DELETE("invoice/{id}")
    suspend fun hapusInvoice(@Path("id") id: Int): ResponseApi<DataHapusInvoice>
}

// GET /api/laporan?bulan= - Super Admin
interface ServiceApiLaporan {
    // Mengambil laporan pendapatan satu bulan (format yyyy-MM) (GET /api/laporan)
    @GET("laporan")
    suspend fun getLaporan(@Query("bulan") bulan: String): ResponseApi<DataLaporan>
}
