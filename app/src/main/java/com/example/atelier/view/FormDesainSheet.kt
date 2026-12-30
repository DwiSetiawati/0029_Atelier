package com.example.atelier.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.atelier.R
import com.example.atelier.modeldata.KategoriDesain
import com.example.atelier.view.komponen.FieldDropdown
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.PemilihFoto
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.viewmodel.DesainFormViewModel

// Form tambah / ubah desain dengan foto sketsa opsional (REQ-DSN-01, REQ-DSN-02)
@Composable
fun FormDesainSheet(
    viewModel: DesainFormViewModel,
    onTutup: () -> Unit,
    onSimpan: () -> Unit
) {
    val state = viewModel.uiState
    SheetForm(
        judul = stringResource(if (state.isModeUbah) R.string.desain_form_ubah else R.string.desain_form_tambah),
        isLoading = state.isLoading,
        pesanError = state.pesanError,
        onSimpan = onSimpan,
        onTutup = onTutup
    ) {
        FieldTeks(
            nilai = state.nama,
            onNilaiBerubah = viewModel::updateNama,
            label = stringResource(R.string.desain_nama),
            error = state.errorNama
        )
        FieldDropdown(
            label = stringResource(R.string.desain_kategori),
            opsi = KategoriDesain.entries,
            terpilih = state.kategori,
            teksOpsi = { stringResource(it.labelRes) },
            onPilih = viewModel::updateKategori,
            error = state.errorKategori
        )
        FieldTeks(
            nilai = state.harga,
            onNilaiBerubah = viewModel::updateHarga,
            label = stringResource(R.string.desain_harga),
            error = state.errorHarga,
            keyboardType = KeyboardType.Number,
            prefix = "Rp"
        )
        PemilihFoto(
            label = stringResource(R.string.desain_foto_sketsa),
            fileLama = viewModel.fileFotoLama(),
            uriBaru = state.fotoBaru,
            onPilih = viewModel::pilihFoto,
            onHapus = viewModel::hapusFoto
        )
    }
}
