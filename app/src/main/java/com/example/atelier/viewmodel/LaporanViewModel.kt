package com.example.atelier.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.modeldata.DataLaporan
import com.example.atelier.modeldata.FileLaporan
import com.example.atelier.repositori.FolderLokal
import com.example.atelier.repositori.PenyimpananLokal
import com.example.atelier.repositori.RepositoryLaporan
import com.example.atelier.repositori.toPesanError
import com.example.atelier.utilitas.bulanIni
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.YearMonth

// File CSV yang sedang dibuka (isi dibaca dari penyimpanan lokal)
data class IsiFileLaporan(val nama: String, val isi: String)

/*
 * UC-13 Melihat Laporan Pendapatan (SRS 3.14): pilih bulan, lihat total
 * pendapatan dari invoice lunas, ekspor CSV, dan lihat daftar file laporan.
 */
class LaporanViewModel(
    private val repositoryLaporan: RepositoryLaporan,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var bulan by mutableStateOf(bulanIni())
        private set

    var status: StatusMuat<DataLaporan> by mutableStateOf(StatusMuat.Memuat)
        private set

    var daftarFile by mutableStateOf<List<FileLaporan>>(emptyList())
        private set

    var fileDibuka by mutableStateOf<IsiFileLaporan?>(null)
        private set

    var isProses by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobMuat: Job? = null

    init {
        muatLaporan()
        muatDaftarFile()
    }

    // REQ-LAP-01: total pendapatan, jumlah, dan daftar invoice lunas bulan terpilih
    fun muatLaporan() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            status = StatusMuat.Memuat
            status = jalankan { repositoryLaporan.getLaporan(bulan) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Mengganti bulan laporan lalu memuat ulang data
    fun pilihBulan(bulanBaru: String) {
        if (bulanBaru == bulan) return
        bulan = bulanBaru
        muatLaporan()
    }

    // Menggeser bulan laporan maju/mundur (selisih dalam bulan)
    fun geserBulan(selisih: Long) {
        pilihBulan(YearMonth.parse(bulan).plusMonths(selisih).toString())
    }

    // REQ-LAP-03: daftar file laporan yang sudah diekspor
    fun muatDaftarFile() {
        viewModelScope.launch {
            daftarFile = jalankan { penyimpananLokal.daftarFileLaporan() }.getOrDefault(emptyList())
        }
    }

    // REQ-LAP-02: ekspor ke laporan_pendapatan_<tahun-bulan>.csv
    suspend fun eksporCsv(): Boolean {
        val laporan = status.dataAtauNull ?: return false
        if (isProses) return false
        isProses = true
        val hasil = jalankan { penyimpananLokal.simpanCsvLaporan(laporan) }.fold(
            onSuccess = { muatDaftarFile(); true },
            onFailure = { pesan = it.toPesanError(); false }
        )
        isProses = false
        return hasil
    }

    // Membaca isi file CSV dari penyimpanan lokal
    fun bukaFile(file: FileLaporan) {
        viewModelScope.launch {
            jalankan { penyimpananLokal.bacaFileTeks(file.nama, FolderLokal.LAPORAN) }.fold(
                onSuccess = { fileDibuka = IsiFileLaporan(file.nama, it) },
                onFailure = { pesan = it.toPesanError() }
            )
        }
    }

    // Menutup dialog isi file CSV
    fun tutupFile() {
        fileDibuka = null
    }

    // Menampilkan pesan (snackbar) di layar
    fun tampilkanPesan(teks: String) {
        pesan = teks
    }

    // Menghapus pesan setelah snackbar tampil agar tidak muncul berulang
    fun pesanSelesai() {
        pesan = null
    }
}
