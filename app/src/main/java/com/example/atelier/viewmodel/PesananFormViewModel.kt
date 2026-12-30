package com.example.atelier.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atelier.R
import com.example.atelier.modeldata.DataBahan
import com.example.atelier.modeldata.DataDesain
import com.example.atelier.modeldata.DataDetailPesanan
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.RequestPesanan
import com.example.atelier.repositori.FolderLokal
import com.example.atelier.repositori.PenyimpananLokal
import com.example.atelier.repositori.RepositoryBahan
import com.example.atelier.repositori.RepositoryDesain
import com.example.atelier.repositori.RepositoryPesanan
import com.example.atelier.repositori.toPesanError
import com.example.atelier.utilitas.angkaKeInput
import com.example.atelier.utilitas.hariIni
import com.example.atelier.utilitas.parseDesimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToLong

// Nama field form pesanan, dipakai sebagai kunci pesan error di bawah field
enum class FieldPesanan {
    NAMA_KLIEN, NO_HP, LINGKAR_DADA, LINGKAR_PINGGANG, LINGKAR_PINGGUL, PANJANG_LENGAN,
    PANJANG_BAJU, DESAIN, BAHAN, JUMLAH_BAHAN, STAFF, TANGGAL_PESAN, DEADLINE, HARGA_TOTAL, DP
}

// State form pesanan: seluruh field, foto, info ukuran otomatis, dan pesan kesalahan per field
data class FormPesananState(
    val idPesanan: Int? = null,
    val namaKlien: String = "",
    val noHpKlien: String = "",
    val alamatKlien: String = "",
    val lingkarDada: String = "",
    val lingkarPinggang: String = "",
    val lingkarPinggul: String = "",
    val panjangLengan: String = "",
    val panjangBaju: String = "",
    val desainId: Int? = null,
    val bahanId: Int? = null,
    val jumlahBahan: String = "",
    val staffId: Int? = null,
    val tanggalPesan: String = "",
    val deadline: String = "",
    val hargaTotal: String = "",
    val dp: String = "0",
    val catatan: String = "",
    val fotoLama: String? = null,
    val fotoBaru: Uri? = null,
    val hapusFotoLama: Boolean = false,
    // Data awal untuk menghitung stok yang tersedia saat mengubah pesanan
    val bahanIdAwal: Int? = null,
    val jumlahBahanAwal: Double = 0.0,
    // Kode pesanan sumber ukuran badan yang terisi otomatis (REQ-PSN-02)
    val ukuranDariPesanan: String? = null,
    val errors: Map<FieldPesanan, Int> = emptyMap(),
    val isMemuatOpsi: Boolean = false,
    val isLoading: Boolean = false,
    val pesanError: String? = null
) {
    val isModeUbah: Boolean get() = idPesanan != null
    val adaFotoLama: Boolean get() = fotoLama != null && !hapusFotoLama

    // Pesan kesalahan untuk satu field (null jika tidak ada)
    @StringRes
    fun error(field: FieldPesanan): Int? = errors[field]
}

/*
 * Form tambah / ubah pesanan beserta data klien dan ukuran badan (SRS 3.6).
 * Pilihan desain, bahan, dan Staff penanggung jawab diambil dari API.
 */
class PesananFormViewModel(
    private val repositoryPesanan: RepositoryPesanan,
    private val repositoryDesain: RepositoryDesain,
    private val repositoryBahan: RepositoryBahan,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var uiState by mutableStateOf(FormPesananState())
        private set

    var daftarDesain by mutableStateOf<List<DataDesain>>(emptyList())
        private set

    var daftarBahan by mutableStateOf<List<DataBahan>>(emptyList())
        private set

    var daftarStaff by mutableStateOf<List<DataUser>>(emptyList())
        private set

    private var jobUkuran: Job? = null

    val desainTerpilih: DataDesain? get() = daftarDesain.firstOrNull { it.id == uiState.desainId }
    val bahanTerpilih: DataBahan? get() = daftarBahan.firstOrNull { it.id == uiState.bahanId }

    // Stok yang dapat dipakai: stok saat ini + jumlah lama jika bahannya sama (mode ubah)
    val stokTersedia: Double?
        get() {
            val bahan = bahanTerpilih ?: return null
            val tambahan = if (uiState.isModeUbah && bahan.id == uiState.bahanIdAwal) uiState.jumlahBahanAwal else 0.0
            return bahan.stokMeter + tambahan
        }

    // Mengosongkan form untuk menambah data baru
    fun mulaiTambah() {
        jobUkuran?.cancel()
        uiState = FormPesananState(tanggalPesan = hariIni())
        muatOpsi()
    }

    // Mengisi form dengan data lama agar dapat diubah
    fun mulaiUbah(detail: DataDetailPesanan) {
        jobUkuran?.cancel()
        uiState = FormPesananState(
            idPesanan = detail.id,
            namaKlien = detail.namaKlien,
            noHpKlien = detail.noHpKlien,
            alamatKlien = detail.alamatKlien.orEmpty(),
            lingkarDada = angkaKeInput(detail.lingkarDada),
            lingkarPinggang = angkaKeInput(detail.lingkarPinggang),
            lingkarPinggul = angkaKeInput(detail.lingkarPinggul),
            panjangLengan = angkaKeInput(detail.panjangLengan),
            panjangBaju = angkaKeInput(detail.panjangBaju),
            desainId = detail.desainId,
            bahanId = detail.bahanId,
            jumlahBahan = angkaKeInput(detail.jumlahBahan),
            staffId = detail.userId,
            tanggalPesan = detail.tanggalPesan,
            deadline = detail.deadline,
            hargaTotal = detail.hargaTotal.toString(),
            dp = detail.dp.toString(),
            catatan = detail.catatan.orEmpty(),
            fotoLama = detail.fotoReferensi,
            bahanIdAwal = detail.bahanId,
            jumlahBahanAwal = detail.jumlahBahan
        )
        muatOpsi()
    }

    // Pilihan desain, bahan, dan Staff penanggung jawab
    private fun muatOpsi() {
        viewModelScope.launch {
            uiState = uiState.copy(isMemuatOpsi = true)
            // coroutineScope: error salah satu request ditangkap jalankan (tidak membuat crash)
            val hasil = jalankan {
                coroutineScope {
                    val desain = async { repositoryDesain.getDesain() }
                    val bahan = async { repositoryBahan.getBahan() }
                    val staff = async { repositoryPesanan.getStaffPenanggungJawab() }
                    Triple(desain.await(), bahan.await(), staff.await())
                }
            }
            hasil.onSuccess { (desain, bahan, staff) ->
                daftarDesain = desain
                daftarBahan = bahan
                daftarStaff = staff
            }
            uiState = uiState.copy(
                isMemuatOpsi = false,
                pesanError = hasil.exceptionOrNull()?.toPesanError() ?: uiState.pesanError
            )
        }
    }

    // Helper: mengubah state form lalu menghapus pesan kesalahan field yang diubah
    private fun ubah(field: FieldPesanan? = null, perubahan: FormPesananState.() -> FormPesananState) {
        val baru = uiState.perubahan()
        uiState = baru.copy(errors = if (field != null) baru.errors - field else baru.errors, pesanError = null)
    }

    // Memperbarui nama klien
    fun updateNamaKlien(nilai: String) = ubah(FieldPesanan.NAMA_KLIEN) { copy(namaKlien = nilai) }
    // Memperbarui alamat klien (opsional)
    fun updateAlamat(nilai: String) = ubah { copy(alamatKlien = nilai) }
    // Memperbarui catatan pesanan (opsional)
    fun updateCatatan(nilai: String) = ubah { copy(catatan = nilai) }
    // Memperbarui tanggal pesan
    fun updateTanggalPesan(nilai: String) = ubah(FieldPesanan.TANGGAL_PESAN) { copy(tanggalPesan = nilai) }
    // Memperbarui tenggat
    fun updateDeadline(nilai: String) = ubah(FieldPesanan.DEADLINE) { copy(deadline = nilai) }
    // Memilih Staff penanggung jawab
    fun updateStaff(id: Int) = ubah(FieldPesanan.STAFF) { copy(staffId = id) }
    // Mengubah harga total secara manual (hanya angka)
    fun updateHargaTotal(nilai: String) = ubah(FieldPesanan.HARGA_TOTAL) { copy(hargaTotal = nilai.filter { it.isDigit() }) }
    // Memperbarui DP / uang muka (hanya angka)
    fun updateDp(nilai: String) = ubah(FieldPesanan.DP) { copy(dp = nilai.filter { it.isDigit() }) }

    // Memperbarui salah satu ukuran badan (cm)
    fun updateUkuran(field: FieldPesanan, nilai: String) {
        val angka = nilai.filter { it.isDigit() || it == '.' || it == ',' }
        ubah(field) {
            when (field) {
                FieldPesanan.LINGKAR_DADA -> copy(lingkarDada = angka)
                FieldPesanan.LINGKAR_PINGGANG -> copy(lingkarPinggang = angka)
                FieldPesanan.LINGKAR_PINGGUL -> copy(lingkarPinggul = angka)
                FieldPesanan.PANJANG_LENGAN -> copy(panjangLengan = angka)
                FieldPesanan.PANJANG_BAJU -> copy(panjangBaju = angka)
                else -> this
            }
        }
    }

    /*
     * REQ-PSN-02: saat nomor HP diisi, ukuran badan dari pesanan terakhir
     * dengan nomor HP yang sama diambil dan diisikan ke form (tetap dapat diubah).
     */
    fun updateNoHp(nilai: String) {
        val noHp = nilai.filter { it.isDigit() }.take(15)
        ubah(FieldPesanan.NO_HP) { copy(noHpKlien = noHp, ukuranDariPesanan = null) }
        jobUkuran?.cancel()
        if (uiState.isModeUbah || noHp.length !in 10..15) return
        jobUkuran = viewModelScope.launch {
            delay(JEDA_PENCARIAN_MS)
            val ukuran = jalankan { repositoryPesanan.getUkuranTerakhir(noHp) }.getOrNull() ?: return@launch
            uiState = uiState.copy(
                lingkarDada = angkaKeInput(ukuran.lingkarDada),
                lingkarPinggang = angkaKeInput(ukuran.lingkarPinggang),
                lingkarPinggul = angkaKeInput(ukuran.lingkarPinggul),
                panjangLengan = angkaKeInput(ukuran.panjangLengan),
                panjangBaju = angkaKeInput(ukuran.panjangBaju),
                ukuranDariPesanan = ukuran.kodePesanan,
                errors = uiState.errors - setOf(
                    FieldPesanan.LINGKAR_DADA, FieldPesanan.LINGKAR_PINGGANG, FieldPesanan.LINGKAR_PINGGUL,
                    FieldPesanan.PANJANG_LENGAN, FieldPesanan.PANJANG_BAJU
                )
            )
        }
    }

    // Memilih desain lalu menghitung ulang harga total
    fun updateDesain(id: Int) {
        ubah(FieldPesanan.DESAIN) { copy(desainId = id) }
        hitungHargaOtomatis()
    }

    // Memilih bahan lalu menghitung ulang harga total
    fun updateBahan(id: Int) {
        ubah(FieldPesanan.BAHAN) { copy(bahanId = id) }
        hitungHargaOtomatis()
    }

    // Memperbarui jumlah bahan (meter) lalu menghitung ulang harga total
    fun updateJumlahBahan(nilai: String) {
        ubah(FieldPesanan.JUMLAH_BAHAN) { copy(jumlahBahan = nilai.filter { it.isDigit() || it == '.' || it == ',' }) }
        hitungHargaOtomatis()
    }

    // REQ-PSN-03: harga total = harga desain + (harga per meter bahan × jumlah bahan)
    private fun hitungHargaOtomatis() {
        val desain = desainTerpilih ?: return
        val bahan = bahanTerpilih ?: return
        val jumlah = parseDesimal(uiState.jumlahBahan) ?: return
        val total = desain.harga + (bahan.hargaPerMeter * jumlah).roundToLong()
        uiState = uiState.copy(hargaTotal = total.toString(), errors = uiState.errors - FieldPesanan.HARGA_TOTAL)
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
        if (uiState.adaFotoLama) penyimpananLokal.ambilFile(uiState.fotoLama, FolderLokal.REFERENSI) else null

    // REQ-PSN-01: aturan validasi form pesanan (sama dengan validasi backend)
    private fun validasi(): Boolean {
        val f = uiState
        val errors = mutableMapOf<FieldPesanan, Int>()
        if (f.namaKlien.isBlank()) errors[FieldPesanan.NAMA_KLIEN] = R.string.pesanan_error_nama_klien_wajib
        when {
            f.noHpKlien.isBlank() -> errors[FieldPesanan.NO_HP] = R.string.pesanan_error_no_hp_wajib
            !f.noHpKlien.matches(Regex("^[0-9]{10,15}$")) -> errors[FieldPesanan.NO_HP] = R.string.pesanan_error_no_hp_format
        }
        listOf(
            FieldPesanan.LINGKAR_DADA to f.lingkarDada,
            FieldPesanan.LINGKAR_PINGGANG to f.lingkarPinggang,
            FieldPesanan.LINGKAR_PINGGUL to f.lingkarPinggul,
            FieldPesanan.PANJANG_LENGAN to f.panjangLengan,
            FieldPesanan.PANJANG_BAJU to f.panjangBaju
        ).forEach { (field, nilai) ->
            val angka = parseDesimal(nilai)
            if (angka == null || angka <= 0) errors[field] = R.string.pesanan_error_ukuran
        }
        if (f.desainId == null) errors[FieldPesanan.DESAIN] = R.string.pesanan_error_desain_wajib
        if (f.bahanId == null) errors[FieldPesanan.BAHAN] = R.string.pesanan_error_bahan_wajib
        val jumlah = parseDesimal(f.jumlahBahan)
        val stok = stokTersedia
        when {
            jumlah == null || jumlah <= 0 -> errors[FieldPesanan.JUMLAH_BAHAN] = R.string.pesanan_error_jumlah_bahan
            stok != null && jumlah > stok + 1e-9 -> errors[FieldPesanan.JUMLAH_BAHAN] = R.string.pesanan_error_stok
        }
        if (f.staffId == null) errors[FieldPesanan.STAFF] = R.string.pesanan_error_staff_wajib
        if (f.tanggalPesan.isBlank()) errors[FieldPesanan.TANGGAL_PESAN] = R.string.pesanan_error_tanggal_pesan_wajib
        when {
            f.deadline.isBlank() -> errors[FieldPesanan.DEADLINE] = R.string.pesanan_error_tenggat_wajib
            f.tanggalPesan.isNotBlank() && f.deadline < f.tanggalPesan -> errors[FieldPesanan.DEADLINE] = R.string.pesanan_error_tenggat
        }
        val total = f.hargaTotal.toLongOrNull()
        if (total == null || total <= 0) errors[FieldPesanan.HARGA_TOTAL] = R.string.pesanan_error_harga_total
        val dp = f.dp.ifBlank { "0" }.toLongOrNull()
        when {
            dp == null || dp < 0 -> errors[FieldPesanan.DP] = R.string.pesanan_error_dp_negatif
            total != null && dp > total -> errors[FieldPesanan.DP] = R.string.pesanan_error_dp_lebih
        }
        uiState = f.copy(errors = errors)
        return errors.isEmpty()
    }

    /*
     * REQ-PSN-04 & REQ-PSN-05: foto referensi (opsional) disalin ke penyimpanan
     * lokal, lalu pesanan dikirim ke server yang menyimpan pesanan, mengurangi
     * stok, dan mencatat riwayat dalam satu transaksi. Foto lama dihapus jika diganti.
     */
    suspend fun simpan(): Boolean {
        if (uiState.isLoading || !validasi()) return false
        val form = uiState
        uiState = form.copy(isLoading = true, pesanError = null)

        val namaFotoBaru = form.fotoBaru?.let { uri ->
            jalankan { penyimpananLokal.simpanFoto(uri, FolderLokal.REFERENSI) }.getOrElse {
                uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError())
                return false
            }
        }
        val namaFoto = namaFotoBaru ?: if (form.adaFotoLama) form.fotoLama else null

        val request = RequestPesanan(
            namaKlien = form.namaKlien.trim(),
            noHpKlien = form.noHpKlien.trim(),
            alamatKlien = form.alamatKlien.trim().ifEmpty { null },
            lingkarDada = parseDesimal(form.lingkarDada) ?: 0.0,
            lingkarPinggang = parseDesimal(form.lingkarPinggang) ?: 0.0,
            lingkarPinggul = parseDesimal(form.lingkarPinggul) ?: 0.0,
            panjangLengan = parseDesimal(form.panjangLengan) ?: 0.0,
            panjangBaju = parseDesimal(form.panjangBaju) ?: 0.0,
            desainId = form.desainId!!,
            bahanId = form.bahanId!!,
            jumlahBahan = parseDesimal(form.jumlahBahan) ?: 0.0,
            userId = form.staffId!!,
            tanggalPesan = form.tanggalPesan,
            deadline = form.deadline,
            hargaTotal = form.hargaTotal.toLong(),
            dp = form.dp.ifBlank { "0" }.toLong(),
            fotoReferensi = namaFoto,
            catatan = form.catatan.trim().ifEmpty { null }
        )

        return jalankan {
            if (form.idPesanan == null) repositoryPesanan.tambahPesanan(request)
            else repositoryPesanan.ubahPesanan(form.idPesanan, request)
        }.fold(
            onSuccess = {
                if (form.fotoLama != null && form.fotoLama != namaFoto) {
                    penyimpananLokal.hapusFile(form.fotoLama, FolderLokal.REFERENSI)
                }
                uiState = uiState.copy(isLoading = false)
                true
            },
            onFailure = {
                penyimpananLokal.hapusFile(namaFotoBaru, FolderLokal.REFERENSI)
                uiState = uiState.copy(isLoading = false, pesanError = it.toPesanError())
                false
            }
        )
    }
}
