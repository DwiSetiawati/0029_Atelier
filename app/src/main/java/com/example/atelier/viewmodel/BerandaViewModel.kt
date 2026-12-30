package com.example.atelier.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.modeldata.DataDashboard
import com.example.atelier.repositori.RepositoryDashboard
import com.example.atelier.repositori.toPesanError
import kotlinx.coroutines.launch

// UC-02 Melihat Beranda: ringkasan sesuai peran (REQ-DASH-01..03)
class BerandaViewModel(private val repositoryDashboard: RepositoryDashboard) : ViewModel() {

    var status: StatusMuat<DataDashboard> by mutableStateOf(StatusMuat.Memuat)
        private set

    var isMenyegarkan by mutableStateOf(false)
        private set

    // Memuat ringkasan Beranda; segarkan = true dipakai saat pull-to-refresh
    fun muatRingkasan(segarkan: Boolean = false) {
        viewModelScope.launch {
            if (segarkan) isMenyegarkan = true else if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryDashboard.getRingkasan() }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
            isMenyegarkan = false
        }
    }
}
