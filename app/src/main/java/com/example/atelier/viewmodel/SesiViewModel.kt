package com.example.atelier.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.repositori.RepositoryAuth
import com.example.atelier.repositori.StatusSesi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Memantau status sesi untuk mengatur navigasi Splash/Login/Beranda (REQ-AUTH-01, REQ-SES-02)
class SesiViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    val statusSesi: StateFlow<StatusSesi> = repositoryAuth.statusSesi

    // REQ-AUTH-01: refresh token sudah kedaluwarsa -> sesi dihapus dan halaman Login dibuka
    fun akhiriSesi() {
        viewModelScope.launch { repositoryAuth.logout() }
    }
}
