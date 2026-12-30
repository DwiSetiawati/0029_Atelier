package com.example.atelier.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.atelier.R
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.viewmodel.BahanFormViewModel

// Form tambah / ubah bahan; stok dapat ditambah melalui ubah bahan (REQ-BHN-01, REQ-BHN-04)
@Composable
fun FormBahanSheet(
    viewModel: BahanFormViewModel,
    onTutup: () -> Unit,
    onSimpan: () -> Unit
) {
    val state = viewModel.uiState
    SheetForm(
        judul = stringResource(if (state.isModeUbah) R.string.bahan_form_ubah else R.string.bahan_form_tambah),
        isLoading = state.isLoading,
        pesanError = state.pesanError,
        onSimpan = onSimpan,
        onTutup = onTutup
    ) {
        FieldTeks(
            nilai = state.nama,
            onNilaiBerubah = viewModel::updateNama,
            label = stringResource(R.string.bahan_nama),
            error = state.errorNama
        )
        FieldTeks(
            nilai = state.jenis,
            onNilaiBerubah = viewModel::updateJenis,
            label = stringResource(R.string.bahan_jenis),
            error = state.errorJenis,
            supportingText = stringResource(R.string.bahan_jenis_hint)
        )
        FieldTeks(
            nilai = state.warna,
            onNilaiBerubah = viewModel::updateWarna,
            label = stringResource(R.string.bahan_warna),
            error = state.errorWarna
        )
        FieldTeks(
            nilai = state.stok,
            onNilaiBerubah = viewModel::updateStok,
            label = stringResource(if (state.isModeUbah) R.string.bahan_stok else R.string.bahan_stok_awal),
            error = state.errorStok,
            keyboardType = KeyboardType.Decimal,
            suffix = "m"
        )
        FieldTeks(
            nilai = state.hargaPerMeter,
            onNilaiBerubah = viewModel::updateHarga,
            label = stringResource(R.string.bahan_harga_per_meter),
            error = state.errorHarga,
            keyboardType = KeyboardType.Number,
            prefix = "Rp"
        )
    }
}
