package com.example.atelier.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataDetailInvoice
import com.example.atelier.modeldata.DataInvoice
import com.example.atelier.modeldata.MetodeBayar
import com.example.atelier.modeldata.RequestUbahInvoice
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.repositori.FolderLokal
import com.example.atelier.repositori.PenyimpananLokal
import com.example.atelier.repositori.RepositoryInvoice
import com.example.atelier.repositori.toPesanError
import com.example.atelier.uicontroller.route.DestinasiDetailInvoice
import com.example.atelier.utilitas.hariIni
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/* ------------------------------------------------------------------ */
/* Daftar invoice + cari nomor/kode + filter status (REQ-INV-04)        */
/* ------------------------------------------------------------------ */

// ViewModel daftar invoice: status daftar, kata kunci, dan filter status
class InvoiceViewModel(private val repositoryInvoice: RepositoryInvoice) : ViewModel() {

    var status: StatusMuat<List<DataInvoice>> by mutableStateOf(StatusMuat.Memuat)
        private set

    var kataKunci by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf<StatusInvoice?>(null)
        private set

    private var jobMuat: Job? = null

    // Memuat daftar dari API sesuai kata kunci & filter; pemuatan sebelumnya dibatalkan agar hasil tidak tertukar
    fun muatInvoice(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (jeda > 0) delay(jeda)
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryInvoice.getInvoice(kataKunci, filterStatus?.name) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // Menyimpan kata kunci pencarian lalu memuat ulang daftar setelah jeda singkat (debounce)
    fun updateKataKunci(kata: String) {
        kataKunci = kata
        muatInvoice(JEDA_PENCARIAN_MS)
    }

    // Mengganti filter daftar lalu langsung memuat ulang data
    fun updateFilterStatus(statusInvoice: StatusInvoice?) {
        filterStatus = statusInvoice
        muatInvoice()
    }
}

/* ------------------------------------------------------------------ */
/* Detail invoice: ubah status, hapus, ekspor PDF (REQ-INV-02/03/05)    */
/* ------------------------------------------------------------------ */

// State form ubah status pembayaran invoice
data class FormInvoiceState(
    val status: StatusInvoice = StatusInvoice.BELUM_LUNAS,
    val metodeBayar: MetodeBayar? = null,
    val tanggalLunas: String = "",
    @param:StringRes val errorMetode: Int? = null,
    @param:StringRes val errorTanggalLunas: Int? = null,
    val isLoading: Boolean = false,
    val pesanError: String? = null
)

// ViewModel detail invoice; id invoice diambil dari argumen navigasi
class InvoiceDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryInvoice: RepositoryInvoice,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    private val idInvoice: Int = checkNotNull(savedStateHandle[DestinasiDetailInvoice.idArg])

    var status: StatusMuat<DataDetailInvoice> by mutableStateOf(StatusMuat.Memuat)
        private set

    var form by mutableStateOf(FormInvoiceState())
        private set

    var isProses by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    // Mengambil detail data dari API; status menjadi Sukses atau Gagal
    fun muatDetail() {
        viewModelScope.launch {
            if (status !is StatusMuat.Sukses) status = StatusMuat.Memuat
            status = jalankan { repositoryInvoice.getDetailInvoice(idInvoice) }.fold(
                onSuccess = { StatusMuat.Sukses(it) },
                onFailure = { StatusMuat.Gagal(it.toPesanError()) }
            )
        }
    }

    // File PDF invoice di penyimpanan lokal; null jika belum pernah diekspor
    fun filePdf(): File? = penyimpananLokal.ambilFile(status.dataAtauNull?.filePdf, FolderLokal.INVOICE)

    // Uri FileProvider untuk membuka file PDF dengan aplikasi lain
    fun uriFile(file: File) = penyimpananLokal.uriUntukDibagikan(file)

    /* ---------------- Form ubah status pembayaran ---------------- */

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah() {
        val inv = status.dataAtauNull ?: return
        form = FormInvoiceState(
            status = StatusInvoice.dari(inv.status),
            metodeBayar = MetodeBayar.dari(inv.metodeBayar),
            tanggalLunas = inv.tanggalLunas.orEmpty()
        )
    }

    // Mengganti status invoice; tanggal lunas otomatis diisi hari ini saat memilih Lunas
    fun updateStatus(statusBaru: StatusInvoice) {
        form = form.copy(
            status = statusBaru,
            tanggalLunas = if (statusBaru == StatusInvoice.LUNAS && form.tanggalLunas.isBlank()) hariIni() else form.tanggalLunas,
            errorMetode = null,
            errorTanggalLunas = null,
            pesanError = null
        )
    }

    // Memperbarui pilihan metode bayar
    fun updateMetode(metode: MetodeBayar) {
        form = form.copy(metodeBayar = metode, errorMetode = null, pesanError = null)
    }

    // Memperbarui tanggal lunas
    fun updateTanggalLunas(tanggal: String) {
        form = form.copy(tanggalLunas = tanggal, errorTanggalLunas = null, pesanError = null)
    }

    // REQ-INV-02: tanggal lunas wajib jika Lunas dan tidak boleh sebelum tanggal invoice
    private fun validasi(inv: DataDetailInvoice): Boolean {
        if (form.status != StatusInvoice.LUNAS) return true
        val errTanggal = when {
            form.tanggalLunas.isBlank() -> R.string.invoice_error_tanggal_lunas_wajib
            form.tanggalLunas < inv.tanggalInvoice -> R.string.invoice_error_tanggal_lunas
            else -> null
        }
        val errMetode = if (form.metodeBayar == null) R.string.invoice_error_metode_wajib else null
        form = form.copy(errorTanggalLunas = errTanggal, errorMetode = errMetode)
        return errTanggal == null && errMetode == null
    }

    // Mengirim perubahan status pembayaran ke API. Return true jika berhasil
    suspend fun simpanUbah(): Boolean {
        val inv = status.dataAtauNull ?: return false
        if (form.isLoading || !validasi(inv)) return false
        val lunas = form.status == StatusInvoice.LUNAS
        val request = RequestUbahInvoice(
            status = form.status.name,
            metodeBayar = form.metodeBayar?.name,
            tanggalLunas = if (lunas) form.tanggalLunas else null
        )
        form = form.copy(isLoading = true, pesanError = null)
        return jalankan { repositoryInvoice.ubahInvoice(idInvoice, request) }.fold(
            onSuccess = { status = StatusMuat.Sukses(it); form = form.copy(isLoading = false); true },
            onFailure = { form = form.copy(isLoading = false, pesanError = it.toPesanError()); false }
        )
    }

    /* ---------------- Hapus & ekspor PDF ---------------- */

    // REQ-INV-03: hanya Belum Lunas yang dapat dihapus; file PDF ikut dihapus
    suspend fun hapusInvoice(): Boolean {
        if (isProses) return false
        isProses = true
        val hasil = jalankan { repositoryInvoice.hapusInvoice(idInvoice) }.fold(
            onSuccess = { penyimpananLokal.hapusFile(it.filePdf, FolderLokal.INVOICE); true },
            onFailure = { pesan = it.toPesanError(); false }
        )
        isProses = false
        return hasil
    }

    /*
     * REQ-INV-05: membuat invoice_<nomor_invoice>.pdf dengan PdfDocument di
     * folder invoice penyimpanan lokal, lalu nama filenya dikirim ke server
     * melalui PUT /api/invoice/{id}. Return true jika berhasil ("File tersimpan").
     */
    suspend fun eksporPdf(): Boolean {
        val inv = status.dataAtauNull ?: return false
        if (isProses) return false
        isProses = true
        val hasil = jalankan {
            val namaFile = penyimpananLokal.simpanPdfInvoice(inv)
            repositoryInvoice.ubahInvoice(idInvoice, RequestUbahInvoice(filePdf = namaFile))
        }.fold(
            onSuccess = { status = StatusMuat.Sukses(it); true },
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
