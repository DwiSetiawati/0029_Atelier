package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.atelier.R
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.view.komponen.FieldDropdown
import com.example.atelier.view.komponen.FieldTanggal
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.JudulSeksiForm
import com.example.atelier.view.komponen.PemilihFoto
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.viewmodel.FieldPesanan
import com.example.atelier.viewmodel.PesananFormViewModel

/*
 * Form tambah / ubah pesanan dalam bottom sheet (SRS 4.1, REQ-PSN-01).
 * Data klien dan ukuran badan dicatat langsung pada pesanan.
 */
@Composable
fun FormPesananSheet(
    viewModel: PesananFormViewModel,
    onTutup: () -> Unit,
    onSimpan: () -> Unit
) {
    val state = viewModel.uiState
    SheetForm(
        judul = stringResource(if (state.isModeUbah) R.string.pesanan_form_ubah else R.string.pesanan_form_tambah),
        isLoading = state.isLoading,
        pesanError = state.pesanError,
        onSimpan = onSimpan,
        onTutup = onTutup
    ) {
        // Garis memuat saat pilihan desain, bahan, dan staff sedang diambil
        if (state.isMemuatOpsi) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

        // ---------------- Data klien ----------------
        JudulSeksiForm(stringResource(R.string.pesanan_seksi_klien))
        FieldTeks(
            nilai = state.namaKlien,
            onNilaiBerubah = viewModel::updateNamaKlien,
            label = stringResource(R.string.pesanan_nama_klien),
            error = state.error(FieldPesanan.NAMA_KLIEN)
        )
        FieldTeks(
            nilai = state.noHpKlien,
            onNilaiBerubah = viewModel::updateNoHp,
            label = stringResource(R.string.pesanan_no_hp_klien),
            error = state.error(FieldPesanan.NO_HP),
            keyboardType = KeyboardType.Phone,
            // REQ-PSN-02: info jika ukuran diisi otomatis dari pesanan terakhir
            supportingText = state.ukuranDariPesanan?.let {
                "${stringResource(R.string.pesanan_ukuran_terisi_otomatis)} ($it)"
            }
        )
        FieldTeks(
            nilai = state.alamatKlien,
            onNilaiBerubah = viewModel::updateAlamat,
            label = "${stringResource(R.string.pesanan_alamat_klien)} ${stringResource(R.string.label_opsional)}",
            singleLine = false,
            minLines = 2
        )

        // ---------------- Ukuran badan ----------------
        JudulSeksiForm(stringResource(R.string.pesanan_seksi_ukuran))
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_md))) {
            FieldUkuran(viewModel, FieldPesanan.LINGKAR_DADA, state.lingkarDada, R.string.pesanan_lingkar_dada, Modifier.weight(1f))
            FieldUkuran(viewModel, FieldPesanan.LINGKAR_PINGGANG, state.lingkarPinggang, R.string.pesanan_lingkar_pinggang, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_md))) {
            FieldUkuran(viewModel, FieldPesanan.LINGKAR_PINGGUL, state.lingkarPinggul, R.string.pesanan_lingkar_pinggul, Modifier.weight(1f))
            FieldUkuran(viewModel, FieldPesanan.PANJANG_LENGAN, state.panjangLengan, R.string.pesanan_panjang_lengan, Modifier.weight(1f))
        }
        FieldUkuran(viewModel, FieldPesanan.PANJANG_BAJU, state.panjangBaju, R.string.pesanan_panjang_baju, Modifier.fillMaxWidth(0.5f))

        // ---------------- Data pesanan ----------------
        JudulSeksiForm(stringResource(R.string.pesanan_seksi_pesanan))
        FieldDropdown(
            label = stringResource(R.string.pesanan_desain),
            opsi = viewModel.daftarDesain,
            terpilih = viewModel.desainTerpilih,
            teksOpsi = { it.nama },
            keteranganOpsi = { formatRupiah(it.harga) },
            onPilih = { viewModel.updateDesain(it.id) },
            error = state.error(FieldPesanan.DESAIN)
        )
        FieldDropdown(
            label = stringResource(R.string.pesanan_bahan),
            opsi = viewModel.daftarBahan,
            terpilih = viewModel.bahanTerpilih,
            teksOpsi = { "${it.nama} - ${it.warna}" },
            keteranganOpsi = { "${formatRupiah(it.hargaPerMeter)}/m · stok ${formatAngka(it.stokMeter)} m" },
            onPilih = { viewModel.updateBahan(it.id) },
            error = state.error(FieldPesanan.BAHAN)
        )
        FieldTeks(
            nilai = state.jumlahBahan,
            onNilaiBerubah = viewModel::updateJumlahBahan,
            label = stringResource(R.string.pesanan_jumlah_bahan),
            error = state.error(FieldPesanan.JUMLAH_BAHAN),
            keyboardType = KeyboardType.Decimal,
            suffix = "m",
            supportingText = viewModel.stokTersedia?.let {
                stringResource(R.string.pesanan_stok_tersedia, formatAngka(it))
            }
        )
        FieldDropdown(
            label = stringResource(R.string.pesanan_staff_pj),
            opsi = viewModel.daftarStaff,
            terpilih = viewModel.daftarStaff.firstOrNull { it.id == state.staffId },
            teksOpsi = { it.nama },
            onPilih = { viewModel.updateStaff(it.id) },
            error = state.error(FieldPesanan.STAFF)
        )
        FieldTanggal(
            label = stringResource(R.string.pesanan_tanggal_pesan),
            tanggal = state.tanggalPesan,
            onPilih = viewModel::updateTanggalPesan,
            error = state.error(FieldPesanan.TANGGAL_PESAN)
        )
        FieldTanggal(
            label = stringResource(R.string.pesanan_tenggat),
            tanggal = state.deadline,
            onPilih = viewModel::updateDeadline,
            error = state.error(FieldPesanan.DEADLINE)
        )

        // ---------------- Harga & pembayaran ----------------
        JudulSeksiForm(stringResource(R.string.pesanan_seksi_pembayaran))
        FieldTeks(
            nilai = state.hargaTotal,
            onNilaiBerubah = viewModel::updateHargaTotal,
            label = stringResource(R.string.pesanan_harga_total),
            error = state.error(FieldPesanan.HARGA_TOTAL),
            keyboardType = KeyboardType.Number,
            prefix = "Rp",
            supportingText = stringResource(R.string.pesanan_harga_total_hint)
        )
        FieldTeks(
            nilai = state.dp,
            onNilaiBerubah = viewModel::updateDp,
            label = stringResource(R.string.pesanan_dp),
            error = state.error(FieldPesanan.DP),
            keyboardType = KeyboardType.Number,
            prefix = "Rp"
        )
        val total = state.hargaTotal.toLongOrNull()
        val dp = state.dp.ifBlank { "0" }.toLongOrNull()
        if (total != null && dp != null && dp <= total) {
            Text(
                "${stringResource(R.string.pesanan_sisa_bayar)}: ${formatRupiah(total - dp)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // REQ-PSN-05: foto referensi (opsional) disimpan di penyimpanan lokal
        PemilihFoto(
            label = stringResource(R.string.pesanan_foto_referensi),
            fileLama = viewModel.fileFotoLama(),
            uriBaru = state.fotoBaru,
            onPilih = viewModel::pilihFoto,
            onHapus = viewModel::hapusFoto
        )
        FieldTeks(
            nilai = state.catatan,
            onNilaiBerubah = viewModel::updateCatatan,
            label = "${stringResource(R.string.pesanan_catatan)} ${stringResource(R.string.label_opsional)}",
            singleLine = false,
            minLines = 2
        )
    }
}

// Field angka untuk satu ukuran badan (cm) beserta pesan kesalahannya
@Composable
private fun FieldUkuran(
    viewModel: PesananFormViewModel,
    field: FieldPesanan,
    nilai: String,
    labelRes: Int,
    modifier: Modifier = Modifier
) {
    FieldTeks(
        nilai = nilai,
        onNilaiBerubah = { viewModel.updateUkuran(field, it) },
        label = stringResource(labelRes),
        error = viewModel.uiState.error(field),
        keyboardType = KeyboardType.Decimal,
        suffix = "cm",
        modifier = modifier
    )
}
