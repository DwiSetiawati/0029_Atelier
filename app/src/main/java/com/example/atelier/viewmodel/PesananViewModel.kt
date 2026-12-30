package com.example.atelier.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.modeldata.DataDetailPesanan
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.DataPesanan
import com.example.atelier.modeldata.Tahap
import com.example.atelier.repositori.FolderLokal
import com.example.atelier.repositori.PenyimpananLokal
import com.example.atelier.repositori.RepositoryFeedback
import com.example.atelier.repositori.RepositoryInvoice
import com.example.atelier.repositori.RepositoryPesanan
import com.example.atelier.repositori.toPesanError
import com.example.atelier.uicontroller.route.DestinasiDetailPesanan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/* ------------------------------------------------------------------ */
/* Daftar pesanan + pencarian + filter tahap (REQ-PSN-06, REQ-MNT-01)   */
/* ------------------------------------------------------------------ */

// ViewModel daftar pesanan: status daftar, kata kunci, dan filter tahap
class PesananViewModel(private val repositoryPesanan: RepositoryPesanan) : ViewModel() {

    var status: StatusMuat<List<DataPesanan>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterTahap by mutableStateOf<Tahap?>(null)
        private set

    private var jobMuat: Job? = null

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatPesanan(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryPesanan.getPesanan(kataKunci, filterTahap?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatPesanan(JEDA_PENCARIAN_MS)
    }

    // Mengganti filter daftar lalu langsung memuat ulang data
    fun updateFilterTahap(tahap: Tahap?) {
        filterTahap = tahap
        muatPesanan()
    }
}

/* ------------------------------------------------------------------ */
/* Detail pesanan: data klien, ukuran, progres, feedback, invoice       */
/* (REQ-PSN-02, REQ-MNT-02, REQ-PRG-01..04, REQ-PSN-08, REQ-INV-01)     */
/* ------------------------------------------------------------------ */

// ViewModel detail pesanan; id pesanan diambil dari argumen navigasi
class PesananDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPesanan: RepositoryPesanan,
    private val repositoryFeedback: RepositoryFeedback,
    private val repositoryInvoice: RepositoryInvoice,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    val idPesanan: Int = checkNotNull(savedStateHandle[DestinasiDetailPesanan.idArg])

    var status: StatusMuat<DataDetailPesanan> by mutableStateOf(StatusMuat.Memuat)
        private set

    var isProses by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    // Mengambil detail data dari API; status menjadi Sukses atau Gagal
    fun muatDetail() {
        viewModelScope.launch {
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryPesanan.getDetailPesanan(idPesanan) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // File foto referensi klien di penyimpanan lokal; null jika tidak ada
    fun fileFotoReferensi(nama: String?): File? = penyimpananLokal.ambilFile(nama, FolderLokal.REFERENSI)

    // REQ-PRG-01 & REQ-PRG-02: tahap maju satu langkah setelah dikonfirmasi
    suspend fun majukanTahap(catatan: String): Boolean {
        if (isProses) return false
        isProses = true
        val hasil = jalankan { repositoryPesanan.majukanTahap(idPesanan, catatan) }.fold(
            onSuccess = { status = StatusMuat.Sukses(it); true },
            onFailure = { pesan = it.toPesanError(); false }
        )
        isProses = false
        return hasil
    }

    /*
     * REQ-PSN-08: hanya pesanan di tahap Desain tanpa invoice yang dapat
     * dihapus (diperiksa server). File foto referensi ikut dihapus (REQ-PSN-05).
     */
    suspend fun hapusPesanan(): Boolean {
        if (isProses) return false
        isProses = true
        val hasil = jalankan { repositoryPesanan.hapusPesanan(idPesanan) }.fold(
            onSuccess = {
                penyimpananLokal.hapusFile(it.fotoReferensi, FolderLokal.REFERENSI)
                true
            },
            onFailure = { pesan = it.toPesanError(); false }
        )
        isProses = false
        return hasil
    }

    // REQ-INV-01: buat invoice dari detail pesanan; mengembalikan id invoice baru
    suspend fun buatInvoice(): Int? {
        if (isProses) return null
        isProses = true
        val hasil = jalankan { repositoryInvoice.buatInvoice(idPesanan) }.fold(
            onSuccess = { muatDetail(); it.id },
            onFailure = { pesan = it.toPesanError(); null }
        )
        isProses = false
        return hasil
    }

    // REQ-FDB-04: hapus feedback hanya oleh penulis atau Super Admin (diperiksa server)
    suspend fun hapusFeedback(feedback: DataFeedback): Boolean =
        jalankan { repositoryFeedback.hapusFeedback(feedback.id) }.fold(
            onSuccess = { muatDetail(); true },
            onFailure = { pesan = it.toPesanError(); false }
        )

    // Menampilkan pesan (snackbar) di layar
    fun tampilkanPesan(teks: String) {
        pesan = teks
    }

    // Menghapus pesan setelah snackbar tampil agar tidak muncul berulang
    fun pesanSelesai() {
        pesan = null
    }
}
