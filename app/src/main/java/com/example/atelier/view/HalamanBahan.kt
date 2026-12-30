package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.atelier.modeldata.DataBahan
import com.example.atelier.uicontroller.route.DestinasiBahan
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BadgeStokMenipis
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.view.komponen.SwatchKain
import com.example.atelier.viewmodel.BahanFormViewModel
import com.example.atelier.viewmodel.BahanViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

/*
 * Daftar bahan dengan stok terkini; stok di bawah 5 meter diberi tanda
 * "Stok menipis" (REQ-BHN-02). Pencarian nama atau warna (REQ-BHN-03).
 */
@Composable
fun HalamanBahan(
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BahanViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: BahanFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanTersimpan = stringResource(R.string.msg_data_tersimpan)

    LaunchedEffect(Unit) { viewModel.muatBahan() }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(judul = stringResource(DestinasiBahan.titleRes)) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.bahan_cari_hint)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    formViewModel.mulaiTambah()
                    tampilForm = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_tambah)) },
                text = { Text(stringResource(R.string.action_tambah)) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank(),
                onCobaLagi = { viewModel.muatBahan() }
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { bahan ->
                        ItemBahan(bahan = bahan, onClick = { navigateToDetail(bahan.id) })
                    }
                }
            }
        }
    }

    // Bottom sheet form tambah bahan
    if (tampilForm) {
        FormBahanSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatBahan()
                        snackbarHostState.showSnackbar(pesanTersimpan)
                    }
                }
            }
        )
    }
}

/*
 * Item satu bahan (dipakai juga di Beranda): contoh warna kain, nama,
 * jenis & warna, stok dan harga per meter di kanan, serta bar stok di bawah.
 */
@Composable
fun ItemBahan(bahan: DataBahan, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    ItemDaftar(
        judul = bahan.nama,
        subjudul = "${bahan.jenis} · ${bahan.warna}",
        onClick = onClick,
        modifier = modifier,
        leading = { SwatchKain(bahan.warna) },
        trailing = {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stringResource(R.string.format_meter, formatAngka(bahan.stokMeter)),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (bahan.stokMenipis) colorResource(R.color.stok_menipis) else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${formatRupiah(bahan.hargaPerMeter)}/m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        bawah = {
            // Bar stok relatif terhadap stok acuan (penuh saat >= 30 meter)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = { (bahan.stokMeter / STOK_ACUAN_METER).toFloat().coerceIn(0f, 1f) },
                    color = if (bahan.stokMenipis) colorResource(R.color.stok_menipis) else MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                )
                if (bahan.stokMenipis) BadgeStokMenipis()
            }
        }
    )
}

// Stok acuan untuk bar stok bahan
private const val STOK_ACUAN_METER = 30.0
