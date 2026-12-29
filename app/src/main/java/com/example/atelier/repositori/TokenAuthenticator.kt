package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiAuth
import com.example.atelier.modeldata.RequestRefreshToken
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException

/*
 * Memperbarui sesi secara otomatis (SRS 3.2):
 * - REQ-SES-01: jika server merespons 401 karena access token kedaluwarsa,
 *   aplikasi meminta access token baru ke /api/auth/refresh lalu mengulang
 *   request yang gagal tanpa terlihat oleh pengguna.
 * - REQ-SES-02: jika refresh token tidak valid / kedaluwarsa, sesi di
 *   perangkat dihapus sehingga halaman Login dibuka.
 *
 * serviceRefresh memakai OkHttpClient terpisah (tanpa authenticator) agar
 * tidak terjadi perulangan.
 */
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val serviceRefresh: () -> ServiceApiAuth
) : Authenticator {

    private val kunci = Any()

    // Dipanggil OkHttp saat server membalas 401; mengembalikan request baru bertoken atau null
    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (request.isEndpointTanpaToken() || jumlahPercobaan(response) >= 2) return null

        val tokenGagal = request.header(HEADER_AUTHORIZATION)?.removePrefix("Bearer ")

        synchronized(kunci) {
            // Request lain mungkin sudah memperbarui token lebih dulu
            val tokenSekarang = sessionManager.getAccessToken() ?: return null
            if (tokenSekarang != tokenGagal) return request.denganToken(tokenSekarang)

            val refreshToken = sessionManager.getRefreshToken() ?: return null
            return try {
                val hasil = runBlocking {
                    serviceRefresh().refresh(RequestRefreshToken(refreshToken)).data
                } ?: return null
                runBlocking { sessionManager.perbaruiAccessToken(hasil.accessToken, hasil.user) }
                request.denganToken(hasil.accessToken)
            } catch (e: HttpException) {
                // Refresh token ditolak server -> sesi berakhir, kembali ke Login
                runBlocking { sessionManager.hapusSesi() }
                null
            } catch (e: Exception) {
                // Gangguan jaringan: sesi tidak dihapus, request dianggap gagal
                null
            }
        }
    }

    // Menyalin request dengan header Authorization berisi token baru
    private fun Request.denganToken(token: String): Request =
        newBuilder().header(HEADER_AUTHORIZATION, "Bearer $token").build()

    // Menghitung berapa kali request ini sudah dicoba ulang (mencegah perulangan tanpa akhir)
    private fun jumlahPercobaan(response: Response): Int {
        var hasil = 1
        var prior = response.priorResponse
        while (prior != null) {
            hasil++
            prior = prior.priorResponse
        }
        return hasil
    }
}
