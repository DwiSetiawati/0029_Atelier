package com.example.atelier.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataDesain
import com.example.atelier.modeldata.KategoriDesain
import com.example.atelier.modeldata.RequestDesain
import com.example.atelier.repositori.FolderLokal
import com.example.atelier.repositori.PenyimpananLokal
import com.example.atelier.repositori.RepositoryDesain
import com.example.atelier.repositori.toPesanError
import com.example.atelier.uicontroller.route.DestinasiDetailDesain
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/* ------------------------------------------------------------------ */
/* Katalog desain: grid + pencarian nama + filter kategori (REQ-DSN-04/05) */
/* ------------------------------------------------------------------ */

// ViewModel katalog desain: status grid, kata kunci, dan filter kategori
class DesainViewModel(
    private val repositoryDesain: RepositoryDesain,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var status: StatusMuat<List<DataDesain>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterKategori by mutableStateOf<KategoriDesain?>(null)
        private set

    private var jobMuat: Job? = null

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatDesain(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryDesain.getDesain(kataKunci, filterKategori?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatDesain(JEDA_PENCARIAN_MS)
    }

    // Mengganti filter daftar lalu langsung memuat ulang data
    fun updateFilterKategori(kategori: KategoriDesain?) {
        filterKategori = kategori
        muatDesain()
    }

    // Foto sketsa dibaca dari penyimpanan lokal; null -> placeholder (REQ-DSN-04)
    fun fileSketsa(nama: String?): File? = penyimpananLokal.ambilFile(nama, FolderLokal.SKETSA)
}

/* ------------------------------------------------------------------ */
/* Detail desain + hapus (REQ-DSN-03)                                  */
/* ------------------------------------------------------------------ */

// ViewModel detail desain; id desain diambil dari argumen navigasi
class DesainDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDesain: RepositoryDesain,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    private val idDesain: Int = checkNotNull(savedStateHandle[DestinasiDetailDesain.idArg])

    var status: StatusMuat<DataDesain> by mutableStateOf(StatusMuat.Memuat)
        private set

    var isProses by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    // Mengambil detail data dari API; status menjadi Sukses atau Gagal
    fun muatDetail() {
        viewModelScope.launch {
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryDesain.getDetailDesain(idDesain) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // File foto sketsa di penyimpanan lokal; null jika tidak ada (ditampilkan placeholder)
    fun fileSketsa(nama: String?): File? = penyimpananLokal.ambilFile(nama, FolderLokal.SKETSA)

    /*
     * Desain yang dipakai pesanan ditolak server ("Gagal: desain dipakai pada
     * pesanan"); jika berhasil, file foto sketsanya ikut dihapus.
     */
    suspend fun hapusDesain(): Boolean {
        val desain = status.dataAtauNull ?: return false
        isProses = true
        val hasil = jalankan { repositoryDesain.hapusDesain(idDesain) }.fold(
            onSuccess = { penyimpananLokal.hapusFile(desain.fotoSketsa, FolderLokal.SKETSA); true },
            onFailure = { pesan = it.toPesanError(); false }
        )
        isProses = false
        return hasil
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

/* ------------------------------------------------------------------ */
/* Form tambah / ubah desain + foto sketsa (REQ-DSN-01..03)            */
/* ------------------------------------------------------------------ */

// State form desain, termasuk foto lama, foto baru, dan pesan kesalahan
data class FormDesainState(
    val idDesain: Int? = null,
    val nama: String = "",
    val kategori: KategoriDesain? = null,
    val harga: String = "",
    val fotoLama: String? = null,
    val fotoBaru: Uri? = null,
    val hapusFotoLama: Boolean = false,
    @param:StringRes val errorNama: Int? = null,
    @param:StringRes val errorKategori: Int? = null,
    @param:StringRes val errorHarga: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null
) {
    val isModeUbah: Boolean get() = idDesain != null
    val adaFotoLama: Boolean get() = fotoLama != null && !hapusFotoLama
}

// ViewModel form desain (bottom sheet tambah / ubah desain)
class DesainFormViewModel(
    private val repositoryDesain: RepositoryDesain,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var uiState by mutableStateOf(FormDesainState())
        private set

    // Mengosongkan form untuk menambah data baru
    fun mulaiTambah() {
        uiState = FormDesainState()
    }

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah(desain: DataDesain) {
        uiState = FormDesainState(
            idDesain = desain.id,
            nama = desain.nama,
            kategori = KategoriDesain.dari(desain.kategori),
            harga = desain.harga.toString(),
            fotoLama = desain.fotoSketsa
        )
    }

    // Memperbarui field nama dan menghapus pesan kesalahannya
    fun updateNama(nama: String) {
        uiState = uiState.copy(nama = nama, errorNama = null, pesanError = null)
    }

    // Memperbarui pilihan kategori desain
    fun updateKategori(kategori: KategoriDesain) {
        uiState = uiState.copy(kategori = kategori, errorKategori = null, pesanError = null)
    }

    // Memperbarui field harga (hanya angka)
    fun updateHarga(harga: String) {
        uiState = uiState.copy(harga = harga.filter { it.isDigit() }, errorHarga = null, pesanError = null)
    }

    // Menyimpan foto yang baru dipilih; file baru disalin ke penyimpanan lokal saat Simpan
    fun pilihFoto(uri: Uri) {
        uiState = uiState.copy(fotoBaru = uri)
    }

    // Menghapus foto dari form (foto lama ditandai untuk dihapus saat Simpan)
    fun hapusFoto() {
        uiState = uiState.copy(fotoBaru = null, hapusFotoLama = uiState.fotoLama != null)
    }

    // File foto lama dari penyimpanan lokal untuk pratinjau di form
    fun fileFotoLama(): File? =
        if (uiState.adaFotoLama) penyimpananLokal.ambilFile(uiState.fotoLama, FolderLokal.SKETSA) else null

    // Memvalidasi isi form; pesan kesalahan disimpan per field. Return true jika semua valid
    private fun validasi(): Boolean = with(uiState) {
        val errNama = if (nama.isBlank()) R.string.desain_error_nama_wajib else null
        val errKategori = if (kategori == null) R.string.desain_error_kategori_wajib else null
        val errHarga = if (harga.toLongOrNull() == null) R.string.desain_error_harga else null
        uiState = copy(errorNama = errNama, errorKategori = errKategori, errorHarga = errHarga)
        errNama == null && errKategori == null && errHarga == null
    }

    /*
     * Foto sketsa disalin ke internal storage (filesDir) lalu nama filenya
     * disimpan di field foto_sketsa. Foto lama dihapus jika diganti.
     */
    suspend fun simpan(): Boolean {
        if (uiState.isLoading || !validasi()) return false
        val form = uiState
        uiState = form.copy(isLoading = true, pesanError = null)

        val namaFotoBaru = form.fotoBaru?.let { uri ->
            jalankan { penyimpananLokal.simpanFoto(uri, FolderLokal.SKETSA) }.getOrElse {
                uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError())
                return false
            }
        }
        val namaFoto = namaFotoBaru ?: if (form.adaFotoLama) form.fotoLama else null
        val request = RequestDesain(
            nama = form.nama.trim(),
            kategori = form.kategori!!.name,
            harga = form.harga.toLong(),
            fotoSketsa = namaFoto
        )

        return jalankan {
            if (form.idDesain == null) repositoryDesain.tambahDesain(request)
            else repositoryDesain.ubahDesain(form.idDesain, request)
        }.fold(
            onSuccess = {
                if (form.fotoLama != null && form.fotoLama != namaFoto) {
                    penyimpananLokal.hapusFile(form.fotoLama, FolderLokal.SKETSA)
                }
                uiState = uiState.copy(isLoading = false)
                true
            },
            onFailure = {
                penyimpananLokal.hapusFile(namaFotoBaru, FolderLokal.SKETSA)
                uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError())
                false
            }
        )
    }
}
