package com.example.atelier.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.Peran
import com.example.atelier.modeldata.RequestUser
import com.example.atelier.repositori.RepositoryUser
import com.example.atelier.repositori.toPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ */
/* Daftar akun (REQ-AKN-02, REQ-AKN-04, REQ-AKN-05)                    */
/* ------------------------------------------------------------------ */

// ViewModel daftar akun: status daftar, kata kunci, filter peran, dan hapus akun
class AkunViewModel(private val repositoryUser: RepositoryUser) : ViewModel() {

    var status: StatusMuat<List<DataUser>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterPeran by mutableStateOf<Peran?>(null)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobMuat: Job? = null

    init {
        muatAkun()
    }

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatAkun(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryUser.getUsers(kataKunci, filterPeran?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatAkun(JEDA_PENCARIAN_MS)
    }

    // Mengganti filter daftar lalu langsung memuat ulang data
    fun updateFilterPeran(peran: Peran?) {
        filterPeran = peran
        muatAkun()
    }

    // REQ-AKN-04: akun sendiri / akun yang masih tercatat ditolak server
    suspend fun hapusAkun(user: DataUser): Boolean =
        jalankan { repositoryUser.hapusUser(user.id) }.fold(
            onSuccess = { muatAkun(); true },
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
/* Form registrasi / ubah akun (REQ-AKN-01, REQ-AKN-03)                */
/* ------------------------------------------------------------------ */

// State form registrasi / ubah akun beserta pesan kesalahan tiap field
data class FormAkunState(
    val idAkun: Int? = null,
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val peran: Peran? = null,
    val isAkunSendiri: Boolean = false,
    @param:StringRes val errorNama: Int? = null,
    @param:StringRes val errorEmail: Int? = null,
    @param:StringRes val errorPassword: Int? = null,
    @param:StringRes val errorPeran: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null
) {
    val isModeUbah: Boolean get() = idAkun != null
}

// ViewModel form akun (bottom sheet registrasi / ubah akun)
class AkunFormViewModel(private val repositoryUser: RepositoryUser) : ViewModel() {

    var uiState by mutableStateOf(FormAkunState())
        private set

    // Mengosongkan form untuk menambah data baru
    fun mulaiTambah() {
        uiState = FormAkunState()
    }

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah(user: DataUser, isAkunSendiri: Boolean) {
        uiState = FormAkunState(
            idAkun = user.id,
            nama = user.nama,
            email = user.email,
            peran = Peran.dari(user.role),
            isAkunSendiri = isAkunSendiri
        )
    }

    // Memperbarui field nama dan menghapus pesan kesalahannya
    fun updateNama(nama: String) {
        uiState = uiState.copy(nama = nama, errorNama = null, pesanError = null)
    }

    // Memperbarui field email dan menghapus pesan kesalahannya
    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, errorEmail = null, pesanError = null)
    }

    // Memperbarui field password dan menghapus pesan kesalahannya
    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, errorPassword = null, pesanError = null)
    }

    // REQ-AKN-03: Super Admin tidak dapat mengubah peran akunnya sendiri
    fun updatePeran(peran: Peran) {
        if (uiState.isAkunSendiri) return
        uiState = uiState.copy(peran = peran, errorPeran = null, pesanError = null)
    }

    // Memvalidasi isi form; pesan kesalahan disimpan per field. Return true jika semua valid
    private fun validasi(): Boolean = with(uiState) {
        val errNama = if (nama.isBlank()) R.string.akun_error_nama_wajib else null
        val errEmail = when {
            email.isBlank() -> R.string.akun_error_email_wajib
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.akun_error_email_format
            else -> null
        }
        // Password wajib saat registrasi, opsional saat ubah (minimal 8 karakter jika diisi)
        val errPassword = when {
            !isModeUbah && password.isEmpty() -> R.string.akun_error_password_wajib
            password.isNotEmpty() && password.length < 8 -> R.string.akun_error_password_min
            else -> null
        }
        val errPeran = if (peran == null) R.string.akun_error_peran_wajib else null
        uiState = copy(errorNama = errNama, errorEmail = errEmail, errorPassword = errPassword, errorPeran = errPeran)
        listOf(errNama, errEmail, errPassword, errPeran).all { it == null }
    }

    /* Return true jika akun berhasil disimpan */
    suspend fun simpan(): Boolean {
        if (uiState.isLoading || !validasi()) return false
        val form = uiState
        val request = RequestUser(
            nama = form.nama.trim(),
            email = form.email.trim(),
            password = form.password.ifEmpty { null },
            role = form.peran!!.name
        )
        uiState = form.copy(isLoading = true, pesanError = null)
        return jalankan {
            if (form.idAkun == null) repositoryUser.tambahUser(request)
            else repositoryUser.ubahUser(form.idAkun, request)
        }.fold(
            onSuccess = { uiState = uiState.copy(isLoading = false); true },
            onFailure = { uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError()); false }
        )
    }
}
