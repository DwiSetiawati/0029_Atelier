package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Representasi tabel users (tanpa password_hash)
@Serializable
data class DataUser(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = ""
)

// Body request POST /api/auth/login
@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

// Body request refresh token untuk /api/auth/refresh dan /api/auth/logout
@Serializable
data class RequestRefreshToken(
    @SerialName("refresh_token")
    val refreshToken: String
)

// Response POST /api/auth/login (REQ-AUTH-03)
@Serializable
data class DataLogin(
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    @SerialName("refresh_expires_at")
    val refreshExpiresAt: Long = 0,
    val user: DataUser = DataUser()
)

// Response POST /api/auth/refresh (REQ-SES-01)
@Serializable
data class DataRefresh(
    @SerialName("access_token")
    val accessToken: String = "",
    val user: DataUser = DataUser()
)

// Body registrasi / ubah akun oleh Super Admin (REQ-AKN-01, REQ-AKN-03)
@Serializable
data class RequestUser(
    val nama: String,
    val email: String,
    val password: String? = null,
    val role: String
)
