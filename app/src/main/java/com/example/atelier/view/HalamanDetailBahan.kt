package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.ui.graphics.Color
import com.example.atelier.view.komponen.BadgeStatus
import com.example.atelier.view.komponen.KartuStatistik
import com.example.atelier.view.komponen.TombolProses
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.uicontroller.route.DestinasiDetailBahan
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BarisInfo
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.SwatchKain
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.viewmodel.BahanDetailViewModel
import com.example.atelier.viewmodel.BahanFormViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.StatusMuat
import kotlinx.coroutines.launch

/*
 * Detail bahan: ringkasan warna kain di header, kartu stok & harga, informasi lengkap, dan tombol
 * Riwayat Penggunaan (<<extend>> Melihat Riwayat Penggunaan Bahan).
 * Ubah (termasuk menambah stok) dan hapus ada di app bar.
 */
@Composable
fun HalamanDetailBahan(
    navigateBack: () -> Unit,
    navigateToRiwayat: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BahanDetailViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: BahanFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    val pesanTersimpan = stringResource(R.string.msg_data_tersimpan)

    LaunchedEffect(Unit) { viewModel.muatDetail() }
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    val bahan = (viewModel.status as? StatusMuat.Sukses)?.data

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = bahan?.nama ?: stringResource(DestinasiDetailBahan.titleRes),
                subjudul = stringResource(DestinasiDetailBahan.titleRes),
                onKembali = navigateBack,
                aksi = {
                    if (bahan != null) {
                        IconButton(onClick = {
                            formViewModel.mulaiUbah(bahan)
                            tampilForm = true
                        }) { Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_ubah)) }
                        IconButton(onClick = { tampilHapus = true }, enabled = !viewModel.isProses) {
                            Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus))
                        }
                    }
                }
            ) {
                // Ringkasan di dalam header: contoh warna kain, jenis & warna
                if (bahan != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SwatchKain(bahan.warna, ukuran = 52)
                        Column(Modifier.weight(1f)) {
                            Text(bahan.jenis, style = MaterialTheme.typography.titleMedium)
                            Text(bahan.warna, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                        }
                        if (bahan.stokMenipis) BadgeStatus(stringResource(R.string.bahan_stok_menipis), Color.White, terang = true)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifierIsi = Modifier.padding(innerPadding).fillMaxSize()
        when (val status = viewModel.status) {
            is StatusMuat.Memuat -> TampilanMemuat(modifierIsi)
            is StatusMuat.Gagal -> TampilanGagal(status.pesan, { viewModel.muatDetail() }, modifierIsi)
            is StatusMuat.Sukses -> Column(
                modifier = modifierIsi
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val data = status.data
                // Stok & harga per meter
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KartuStatistik(
                        judul = stringResource(R.string.bahan_stok),
                        nilai = stringResource(R.string.format_meter, formatAngka(data.stokMeter)),
                        ikon = Icons.Outlined.Straighten,
                        warna = if (data.stokMenipis) colorResource(R.color.stok_menipis) else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    KartuStatistik(
                        judul = stringResource(R.string.bahan_harga_per_meter),
                        nilai = formatRupiah(data.hargaPerMeter),
                        ikon = Icons.Outlined.Payments,
                        modifier = Modifier.weight(1f)
                    )
                }
                KartuSeksi(judul = stringResource(R.string.bahan_detail), ikon = Icons.Outlined.Inventory2) {
                    BarisInfo(stringResource(R.string.bahan_nama), data.nama, ikon = Icons.Outlined.Inventory2)
                    BarisInfo(stringResource(R.string.bahan_jenis), data.jenis, ikon = Icons.Outlined.Category)
                    BarisInfo(stringResource(R.string.bahan_warna), data.warna, ikon = Icons.Outlined.Palette)
                }
                TombolProses(
                    teks = stringResource(R.string.bahan_riwayat_penggunaan),
                    isLoading = false,
                    onClick = { navigateToRiwayat(data.id) },
                    ikon = Icons.Outlined.History,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Form ubah bahan / tambah stok
    if (tampilForm) {
        FormBahanSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatDetail()
                        viewModel.tampilkanPesan(pesanTersimpan)
                    }
                }
            }
        )
    }

    // REQ-BHN-04: bahan yang sudah pernah dipakai tidak dapat dihapus
    if (tampilHapus) {
        DialogHapus(
            onBatal = { tampilHapus = false },
            onKonfirmasi = {
                tampilHapus = false
                scope.launch { if (viewModel.hapusBahan()) navigateBack() }
            }
        )
    }
}
