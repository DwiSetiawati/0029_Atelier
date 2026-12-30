package com.example.atelier.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataBahan
import com.example.atelier.modeldata.DataRiwayatBahan
import com.example.atelier.modeldata.JenisRiwayatBahan
import com.example.atelier.modeldata.RequestBahan
import com.example.atelier.repositori.RepositoryBahan
import com.example.atelier.repositori.toPesanError
import com.example.atelier.uicontroller.route.DestinasiDetailBahan
import com.example.atelier.uicontroller.route.DestinasiRiwayatBahan
import com.example.atelier.utilitas.angkaKeInput
import com.example.atelier.utilitas.parseDesimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ */
/* Daftar bahan + pencarian nama/warna (REQ-BHN-02, REQ-BHN-03)        */
/* ------------------------------------------------------------------ */

// ViewModel daftar bahan: status daftar dan kata kunci pencarian
class BahanViewModel(private val repositoryBahan: RepositoryBahan) : ViewModel() {

    var status: StatusMuat<List<DataBahan>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatBahan(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryBahan.getBahan(kataKunci) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatBahan(JEDA_PENCARIAN_MS)
    }
}

/* ------------------------------------------------------------------ */
/* Detail bahan + hapus (REQ-BHN-04)                                   */
/* ------------------------------------------------------------------ */

// ViewModel detail bahan; id bahan diambil dari argumen navigasi
class BahanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryBahan: RepositoryBahan
) : ViewModel() {

    private val idBahan: Int = checkNotNull(savedStateHandle[DestinasiDetailBahan.idArg])

    var status: StatusMuat<DataBahan> by mutableStateOf(StatusMuat.Memuat)
        private set

    var isProses by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    // Mengambil detail data dari API; status menjadi Sukses atau Gagal
    fun muatDetail() {
        viewModelScope.launch {
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryBahan.getDetailBahan(idBahan) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Bahan yang sudah pernah dipakai ditolak server ("Gagal: bahan sudah pernah dipakai")
    suspend fun hapusBahan(): Boolean {
        isProses = true
        val hasil = jalankan { repositoryBahan.hapusBahan(idBahan) }.fold(
            onSuccess = { true },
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
/* Form tambah / ubah bahan termasuk menambah stok (REQ-BHN-01, REQ-BHN-04) */
/* ------------------------------------------------------------------ */

// State form tambah / ubah bahan beserta pesan kesalahan tiap field
data class FormBahanState(
    val idBahan: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val warna: String = "",
    val stok: String = "",
    val hargaPerMeter: String = "",
    @param:StringRes val errorNama: Int? = null,
    @param:StringRes val errorJenis: Int? = null,
    @param:StringRes val errorWarna: Int? = null,
    @param:StringRes val errorStok: Int? = null,
    @param:StringRes val errorHarga: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null
) {
    val isModeUbah: Boolean get() = idBahan != null
}

// ViewModel form bahan (bottom sheet tambah / ubah bahan)
class BahanFormViewModel(private val repositoryBahan: RepositoryBahan) : ViewModel() {

    var uiState by mutableStateOf(FormBahanState())
        private set

    // Mengosongkan form untuk menambah data baru
    fun mulaiTambah() {
        uiState = FormBahanState()
    }

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah(bahan: DataBahan) {
        uiState = FormBahanState(
            idBahan = bahan.id,
            nama = bahan.nama,
            jenis = bahan.jenis,
            warna = bahan.warna,
            stok = angkaKeInput(bahan.stokMeter),
            hargaPerMeter = bahan.hargaPerMeter.toString()
        )
    }

    // Memperbarui field nama dan menghapus pesan kesalahannya
    fun updateNama(nilai: String) {
        uiState = uiState.copy(nama = nilai, errorNama = null, pesanError = null)
    }

    // Memperbarui field jenis dan menghapus pesan kesalahannya
    fun updateJenis(nilai: String) {
        uiState = uiState.copy(jenis = nilai, errorJenis = null, pesanError = null)
    }

    // Memperbarui field warna dan menghapus pesan kesalahannya
    fun updateWarna(nilai: String) {
        uiState = uiState.copy(warna = nilai, errorWarna = null, pesanError = null)
    }

    // Memperbarui field stok (hanya angka dan pemisah desimal)
    fun updateStok(nilai: String) {
        uiState = uiState.copy(stok = nilai.filter { it.isDigit() || it == '.' || it == ',' }, errorStok = null, pesanError = null)
    }

    // Memperbarui field harga (hanya angka)
    fun updateHarga(nilai: String) {
        uiState = uiState.copy(hargaPerMeter = nilai.filter { it.isDigit() }, errorHarga = null, pesanError = null)
    }

    // REQ-BHN-05: stok dan harga tidak boleh negatif
    private fun validasi(): Boolean = with(uiState) {
        val stokAngka = parseDesimal(stok)
        val errNama = if (nama.isBlank()) R.string.bahan_error_nama_wajib else null
        val errJenis = if (jenis.isBlank()) R.string.bahan_error_jenis_wajib else null
        val errWarna = if (warna.isBlank()) R.string.bahan_error_warna_wajib else null
        val errStok = if (stokAngka == null || stokAngka < 0) R.string.bahan_error_stok else null
        val errHarga = if (hargaPerMeter.toLongOrNull() == null) R.string.bahan_error_harga else null
        uiState = copy(errorNama = errNama, errorJenis = errJenis, errorWarna = errWarna, errorStok = errStok, errorHarga = errHarga)
        listOf(errNama, errJenis, errWarna, errStok, errHarga).all { it == null }
    }

    // Mengirim isi form ke API (tambah jika baru, ubah jika sudah ada). Return true jika berhasil
    suspend fun simpan(): Boolean {
        if (uiState.isLoading || !validasi()) return false
        val form = uiState
        val request = RequestBahan(
            nama = form.nama.trim(),
            jenis = form.jenis.trim(),
            warna = form.warna.trim(),
            stokMeter = parseDesimal(form.stok) ?: 0.0,
            hargaPerMeter = form.hargaPerMeter.toLong()
        )
        uiState = form.copy(isLoading = true, pesanError = null)
        return jalankan {
            if (form.idBahan == null) repositoryBahan.tambahBahan(request)
            else repositoryBahan.ubahBahan(form.idBahan, request)
        }.fold(
            onSuccess = { uiState = uiState.copy(isLoading = false); true },
            onFailure = { uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError()); false }
        )
    }
}

/* ------------------------------------------------------------------ */
/* Riwayat penggunaan bahan: hanya baca + cari kode + filter jenis (SRS 3.12) */
/* ------------------------------------------------------------------ */

// ViewModel riwayat penggunaan satu bahan (hanya baca)
class RiwayatBahanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryBahan: RepositoryBahan
) : ViewModel() {

    private val idBahan: Int = checkNotNull(savedStateHandle[DestinasiRiwayatBahan.idArg])

    var bahan by mutableStateOf<DataBahan?>(null)
        private set

    var status: StatusMuat<List<DataRiwayatBahan>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterJenis by mutableStateOf<JenisRiwayatBahan?>(null)
        private set

    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            bahan = jalankan { repositoryBahan.getDetailBahan(idBahan) }.getOrNull()
        }
        muatRiwayat()
    }

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatRiwayat(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryBahan.getRiwayatBahan(idBahan, kataKunci, filterJenis?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatRiwayat(JEDA_PENCARIAN_MS)
    }

    // Mengganti filter daftar lalu langsung memuat ulang data
    fun updateFilterJenis(jenis: JenisRiwayatBahan?) {
        filterJenis = jenis
        muatRiwayat()
    }
}
