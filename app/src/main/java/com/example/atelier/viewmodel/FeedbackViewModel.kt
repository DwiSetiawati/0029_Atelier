package com.example.atelier.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.JenisFeedback
import com.example.atelier.repositori.RepositoryFeedback
import com.example.atelier.repositori.toPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ */
/* Menu Feedback: daftar terbaru di atas, cari kode/isi, filter jenis   */
/* (REQ-FDB-02, REQ-FDB-05)                                            */
/* ------------------------------------------------------------------ */

// ViewModel menu Feedback: status daftar, kata kunci, filter jenis, dan hapus
class FeedbackViewModel(private val repositoryFeedback: RepositoryFeedback) : ViewModel() {

    var status: StatusMuat<List<DataFeedback>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterJenis by mutableStateOf<JenisFeedback?>(null)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobMuat: Job? = null

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatFeedback(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryFeedback.getFeedback(kataKunci, filterJenis?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatFeedback(JEDA_PENCARIAN_MS)
    }

    // <<extend>> Menyaring Feedback per Jenis
    fun updateFilterJenis(jenis: JenisFeedback?) {
        filterJenis = jenis
        muatFeedback()
    }

    // REQ-FDB-04: hanya penulis atau Super Admin (diperiksa server)
    suspend fun hapusFeedback(feedback: DataFeedback): Boolean =
        jalankan { repositoryFeedback.hapusFeedback(feedback.id) }.fold(
            onSuccess = { muatFeedback(); true },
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

/* ------------------------------------------------------------------ */
/* Form tambah / ubah feedback (REQ-FDB-01, REQ-FDB-03)                */
/* ------------------------------------------------------------------ */

const val MAKS_ISI_FEEDBACK = 500

// State form feedback beserta pesan kesalahan jenis & isi
data class FormFeedbackState(
    val idFeedback: Int? = null,
    val pesananId: Int = 0,
    val kodePesanan: String = "",
    val jenis: JenisFeedback? = null,
    val isi: String = "",
    @param:StringRes val errorJenis: Int? = null,
    @param:StringRes val errorIsi: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null
) {
    val isModeUbah: Boolean get() = idFeedback != null
}

// ViewModel form feedback (bottom sheet tambah / ubah feedback)
class FeedbackFormViewModel(private val repositoryFeedback: RepositoryFeedback) : ViewModel() {

    var uiState by mutableStateOf(FormFeedbackState())
        private set

    // Feedback ditambahkan dari detail pesanan (UC-08 langkah 1)
    fun mulaiTambah(pesananId: Int, kodePesanan: String) {
        uiState = FormFeedbackState(pesananId = pesananId, kodePesanan = kodePesanan)
    }

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah(feedback: DataFeedback) {
        uiState = FormFeedbackState(
            idFeedback = feedback.id,
            pesananId = feedback.pesananId,
            kodePesanan = feedback.kodePesanan,
            jenis = JenisFeedback.dari(feedback.jenis),
            isi = feedback.isi
        )
    }

    // Memperbarui field jenis dan menghapus pesan kesalahannya
    fun updateJenis(jenis: JenisFeedback) {
        uiState = uiState.copy(jenis = jenis, errorJenis = null, pesanError = null)
    }

    // Memperbarui isi feedback dan menghapus pesan kesalahannya
    fun updateIsi(isi: String) {
        uiState = uiState.copy(isi = isi, errorIsi = null, pesanError = null)
    }

    // REQ-FDB-01: jenis wajib; isi wajib dan maksimal 500 karakter
    private fun validasi(): Boolean = with(uiState) {
        val errJenis = if (jenis == null) R.string.feedback_error_jenis_wajib else null
        val errIsi = when {
            isi.isBlank() -> R.string.feedback_error_isi_wajib
            isi.trim().length > MAKS_ISI_FEEDBACK -> R.string.feedback_error_isi_max
            else -> null
        }
        uiState = copy(errorJenis = errJenis, errorIsi = errIsi)
        errJenis == null && errIsi == null
    }

    // Mengirim isi form ke API (tambah jika baru, ubah jika sudah ada). Return true jika berhasil
    suspend fun simpan(): Boolean {
        if (uiState.isLoading || !validasi()) return false
        val form = uiState
        uiState = form.copy(isLoading = true, pesanError = null)
        return jalankan {
            if (form.idFeedback == null) repositoryFeedback.tambahFeedback(form.pesananId, form.jenis!!.name, form.isi)
            else repositoryFeedback.ubahFeedback(form.idFeedback, form.jenis!!.name, form.isi)
        }.fold(
            onSuccess = { uiState = uiState.copy(isLoading = false); true },
            onFailure = { uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError()); false }
        )
    }
}
