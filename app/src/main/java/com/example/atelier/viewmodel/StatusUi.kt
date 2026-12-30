package com.example.atelier.viewmodel

import kotlinx.coroutines.CancellationException

/*
 * Status pemuatan data untuk setiap daftar/detail: memuat, berhasil, atau
 * gagal (dengan tombol Coba Lagi) sesuai SRS 4.1.
 */
sealed interface StatusMuat<out T> {
    // Data sedang dimuat
    object Memuat : StatusMuat<Nothing>
    // Data berhasil dimuat
    data class Sukses<T>(val data: T) : StatusMuat<T>
    // Pemuatan gagal; berisi pesan kesalahan
    data class Gagal(val pesan: String) : StatusMuat<Nothing>
}

val <T> StatusMuat<T>.dataAtauNull: T? get() = (this as? StatusMuat.Sukses<T>)?.data

/*
 * Menjalankan pemanggilan repository dan membungkus hasilnya dalam Result.
 * CancellationException diteruskan agar coroutine yang dibatalkan tidak
 * dianggap sebagai error.
 */
suspend fun <T> jalankan(blok: suspend () -> T): Result<T> = try {
    Result.success(blok())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

// Jeda sebelum pencarian dikirim ke server agar tidak request setiap ketikan
const val JEDA_PENCARIAN_MS = 400L
