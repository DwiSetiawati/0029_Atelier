package com.example.atelier.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.modeldata.DataUser
import com.example.atelier.repositori.RepositoryAuth
import com.example.atelier.repositori.toPesanError
import kotlinx.coroutines.launch

// ViewModel halaman Profil: memuat data akun dan proses logout
class ProfilViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var status: StatusMuat<DataUser> by mutableStateOf(StatusMuat.Memuat)
        private set

    var isLogout by mutableStateOf(false)
        private set

    init {
        muatProfil()
    }

    // REQ-PRF-01: nama, email, dan peran dari GET /api/auth/me
    fun muatProfil() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = jalankan { repositoryAuth.getProfil() }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    /*
     * REQ-PRF-03: refresh token dihapus di server dan DataStore dikosongkan.
     * Navigasi ke Login (tanpa riwayat) ditangani PetaNavigasi saat sesi hilang.
     */
    fun logout() {
        if (isLogout) return
        viewModelScope.launch {
            isLogout = true
            repositoryAuth.logout()
        }
    }
}
