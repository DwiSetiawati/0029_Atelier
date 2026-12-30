package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingBag
import com.example.atelier.view.komponen.BadgeStatus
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.KategoriDesain
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiDetailDesain
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BarisInfo
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.GambarLokal
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.viewmodel.DesainDetailViewModel
import com.example.atelier.viewmodel.DesainFormViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.StatusMuat
import kotlinx.coroutines.launch

/*
 * Detail desain: foto sketsa, nama, harga, dan informasi desain.
 * Tombol ubah & hapus tidak ditampilkan untuk Desainer (REQ-DSN-05).
 */
@Composable
fun HalamanDetailDesain(
    sesi: Sesi,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DesainDetailViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: DesainFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val bisaKelola = sesi.peran.bisaKelolaData
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    val pesanDiperbarui = stringResource(R.string.msg_data_tersimpan)

    LaunchedEffect(Unit) { viewModel.muatDetail() }
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    val desain = (viewModel.status as? StatusMuat.Sukses)?.data

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = stringResource(DestinasiDetailDesain.titleRes),
                onKembali = navigateBack,
                aksi = {
                    if (bisaKelola && desain != null) {
                        IconButton(onClick = {
                            formViewModel.mulaiUbah(desain)
                            tampilForm = true
                        }) { Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_ubah)) }
                        IconButton(onClick = { tampilHapus = true }, enabled = !viewModel.isProses) {
                            Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus))
                        }
                    }
                }
            )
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
                GambarLokal(
                    model = viewModel.fileSketsa(data.fotoSketsa),
                    contentDescription = stringResource(R.string.cd_foto_sketsa),
                    modifier = Modifier.fillMaxWidth().height(300.dp).clip(MaterialTheme.shapes.medium)
                )
                KartuSeksi(judul = data.nama, ikon = Icons.Outlined.Checkroom) {
                    KategoriDesain.dari(data.kategori)?.let { BadgeStatus(stringResource(it.labelRes), MaterialTheme.colorScheme.secondary) }
                    Text(formatRupiah(data.harga), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (!bisaKelola) LabelHanyaBaca()
                KartuSeksi(judul = stringResource(R.string.desain_detail), ikon = Icons.Outlined.Info) {
                    BarisInfo(stringResource(R.string.desain_nama), data.nama, ikon = Icons.Outlined.Checkroom)
                    BarisInfo(
                        stringResource(R.string.desain_kategori),
                        KategoriDesain.dari(data.kategori)?.let { stringResource(it.labelRes) } ?: data.kategori,
                        ikon = Icons.Outlined.Category
                    )
                    BarisInfo(stringResource(R.string.desain_harga), formatRupiah(data.harga), ikon = Icons.Outlined.Payments)
                    BarisInfo(stringResource(R.string.nav_pesanan), data.jumlahPesanan.toString(), ikon = Icons.Outlined.ShoppingBag)
                }
            }
        }
    }

    // Form ubah desain (penggantian foto opsional, REQ-DSN-03)
    if (tampilForm) {
        FormDesainSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatDetail()
                        viewModel.tampilkanPesan(pesanDiperbarui)
                    }
                }
            }
        )
    }

    // REQ-DSN-03: desain yang dipakai pada pesanan tidak dapat dihapus
    if (tampilHapus) {
        DialogHapus(
            onBatal = { tampilHapus = false },
            onKonfirmasi = {
                tampilHapus = false
                scope.launch { if (viewModel.hapusDesain()) navigateBack() }
            }
        )
    }
}
