package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiAuth
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.RequestLogin
import com.example.atelier.modeldata.RequestRefreshToken
import kotlinx.coroutines.flow.StateFlow

// Kontrak repository autentikasi (login, profil, logout) yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryAuth {
    val statusSesi: StateFlow<StatusSesi>
    // Login dengan email & password; server mengirim access token, refresh token, dan peran
    suspend fun login(email: String, password: String): DataUser
    // Mengambil profil akun yang sedang login
    suspend fun getProfil(): DataUser
    // Logout: refresh token dihapus di server lalu sesi di perangkat dihapus
    suspend fun logout()
}

// Implementasi RepositoryAuth yang mengambil data dari REST API
class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val sessionManager: SessionManager
) : RepositoryAuth {

    override val statusSesi: StateFlow<StatusSesi> = sessionManager.statusSesi

    // REQ-AUTH-03 & REQ-AUTH-04: token dan peran disimpan di DataStore
    override suspend fun login(email: String, password: String): DataUser {
        val data = serviceApiAuth.login(RequestLogin(email, password)).data
            ?: throw IllegalStateException("Respons login kosong")
        sessionManager.simpanSesi(data)
        return data.user
    }

    // REQ-PRF-01: GET /api/auth/me
    override suspend fun getProfil(): DataUser =
        serviceApiAuth.me().data ?: throw IllegalStateException("Data akun tidak ditemukan")

    // REQ-PRF-03: server menghapus refresh token, aplikasi menghapus token di DataStore
    override suspend fun logout() {
        try {
            sessionManager.getRefreshToken()?.let { serviceApiAuth.logout(RequestRefreshToken(it)) }
        } catch (e: Exception) {
            // Sesi lokal tetap dihapus walaupun server tidak dapat dihubungi
        } finally {
            sessionManager.hapusSesi()
        }
    }
}
