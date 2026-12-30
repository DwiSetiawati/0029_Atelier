package com.example.atelier.repositori

import com.example.atelier.apiservice.ServiceApiUser
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.RequestUser

// Kontrak repository akun pengguna yang dipakai ViewModel (lapisan Model pada MVVM)
interface RepositoryUser {
    // Mengambil daftar akun dengan pencarian nama/email dan filter peran
    suspend fun getUsers(search: String? = null, role: String? = null): List<DataUser>
    // Mendaftarkan (register) akun baru
    suspend fun tambahUser(request: RequestUser): DataUser
    // Mengubah data akun (password opsional)
    suspend fun ubahUser(id: Int, request: RequestUser): DataUser
    // Menghapus akun
    suspend fun hapusUser(id: Int)
}

// Implementasi RepositoryUser yang mengambil data dari REST API
class JaringanRepositoryUser(
    private val serviceApiUser: ServiceApiUser
) : RepositoryUser {
    // Implementasi: mengambil daftar akun dengan pencarian nama/email dan filter peran melalui Retrofit
    override suspend fun getUsers(search: String?, role: String?): List<DataUser> =
        serviceApiUser.getUsers(search.bersih(), role).data.orEmpty()

    // Implementasi: mendaftarkan (register) akun baru melalui Retrofit
    override suspend fun tambahUser(request: RequestUser): DataUser =
        serviceApiUser.tambahUser(request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: mengubah data akun (password opsional) melalui Retrofit
    override suspend fun ubahUser(id: Int, request: RequestUser): DataUser =
        serviceApiUser.ubahUser(id, request).data ?: throw IllegalStateException("Respons kosong")

    // Implementasi: menghapus akun melalui Retrofit
    override suspend fun hapusUser(id: Int) {
        serviceApiUser.hapusUser(id)
    }
}

// Kata kunci kosong tidak dikirim sebagai parameter ?search=
fun String?.bersih(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
