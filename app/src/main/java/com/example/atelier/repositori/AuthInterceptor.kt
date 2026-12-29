package com.example.atelier.repositori

import okhttp3.Interceptor
import okhttp3.Response

/*
 * Menyisipkan header "Authorization: Bearer <access token>" pada setiap
 * request ke endpoint yang dilindungi (REQ-AUTH-04).
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    // Dipanggil OkHttp untuk setiap request: menambahkan header token jika ada
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionManager.getAccessToken()

        if (token.isNullOrBlank() || request.isEndpointTanpaToken()) {
            return chain.proceed(request)
        }
        return chain.proceed(
            request.newBuilder().header(HEADER_AUTHORIZATION, "Bearer $token").build()
        )
    }
}

const val HEADER_AUTHORIZATION = "Authorization"

// Login, refresh, dan logout tidak memakai access token
fun okhttp3.Request.isEndpointTanpaToken(): Boolean {
    val path = url.encodedPath
    return path.endsWith("/auth/login") || path.endsWith("/auth/refresh") || path.endsWith("/auth/logout")
}
