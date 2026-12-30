package com.example.atelier.repositori

import com.example.atelier.modeldata.ResponseError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/*
 * Mengubah exception jaringan / server menjadi pesan yang mudah dipahami.
 * Pesan dari backend (field "message") diprioritaskan karena sudah ditulis
 * persis seperti di SRS, contoh "Stok bahan tidak mencukupi".
 * Teks cadangan sama dengan string resource error_* di strings.xml.
 */
fun Throwable.toPesanError(): String = when (this) {
    is HttpException -> {
        val pesanServer = try {
            response()?.errorBody()?.string()?.let { body ->
                val error = JsonAtelier.decodeFromString(ResponseError.serializer(), body)
                error.message ?: error.errors.firstOrNull()?.msg
            }
        } catch (e: Exception) {
            null
        }
        pesanServer ?: when (code()) {
            401 -> "Sesi berakhir, silakan login kembali"
            403 -> "Anda tidak memiliki akses ke fitur ini"
            404 -> "Data tidak ditemukan"
            in 500..599 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan, silakan coba lagi"
        }
    }
    is SocketTimeoutException -> "Server tidak merespons, silakan coba lagi"
    is IOException -> "Gagal terhubung ke server. Periksa koneksi Wi-Fi Anda."
    is SerializationException -> "Format data dari server tidak sesuai"
    else -> message ?: "Terjadi kesalahan, silakan coba lagi"
}
