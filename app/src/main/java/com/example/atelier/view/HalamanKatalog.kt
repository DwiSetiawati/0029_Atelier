package com.example.atelier.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import com.example.atelier.ui.theme.AtelierGradien
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataDesain
import com.example.atelier.modeldata.KategoriDesain
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiKatalog
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.GambarLokal
import com.example.atelier.view.komponen.KartuPolos
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.viewmodel.DesainFormViewModel
import com.example.atelier.viewmodel.DesainViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import java.io.File

/*
 * Katalog desain dalam bentuk grid galeri: foto sketsa dari penyimpanan lokal,
 * nama, kategori, dan harga (REQ-DSN-04). Pencarian nama + filter kategori
 * untuk semua peran; tombol tambah tidak tampil untuk Desainer (REQ-DSN-05).
 */
@Composable
fun HalamanKatalog(
    sesi: Sesi,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DesainViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: DesainFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val bisaKelola = sesi.peran.bisaKelolaData
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanTersimpan = stringResource(R.string.msg_data_tersimpan)

    LaunchedEffect(Unit) { viewModel.muatDesain() }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(judul = stringResource(DestinasiKatalog.titleRes)) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.desain_cari_hint)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (bisaKelola) {
                ExtendedFloatingActionButton(
                    onClick = {
                        formViewModel.mulaiTambah()
                        tampilForm = true
                    },
                    icon = { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_tambah)) },
                    text = { Text(stringResource(R.string.action_tambah)) }
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            BarisFilter(
                opsi = KategoriDesain.entries,
                terpilih = viewModel.filterKategori,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterKategori
            )
            if (!bisaKelola) LabelHanyaBaca(Modifier.padding(start = 16.dp, top = 8.dp))
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterKategori != null,
                onCobaLagi = { viewModel.muatDesain() }
            ) { daftar ->
                // Grid adaptif: jumlah kolom menyesuaikan lebar layar
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(dimensionResource(R.dimen.katalog_grid_min_width)),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { desain ->
                        ItemDesain(
                            desain = desain,
                            fileSketsa = viewModel.fileSketsa(desain.fotoSketsa),
                            onClick = { navigateToDetail(desain.id) }
                        )
                    }
                }
            }
        }
    }

    // Bottom sheet form tambah desain
    if (tampilForm) {
        FormDesainSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatDesain()
                        snackbarHostState.showSnackbar(pesanTersimpan)
                    }
                }
            }
        )
    }
}

/*
 * Kartu galeri satu desain: foto sketsa memenuhi kartu, badge kategori di
 * pojok kiri atas, dan lapisan gelap di bawah untuk nama & harga (putih).
 */
@Composable
private fun ItemDesain(desain: DataDesain, fileSketsa: File?, onClick: () -> Unit) {
    KartuPolos(onClick = onClick) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            GambarLokal(model = fileSketsa, contentDescription = stringResource(R.string.cd_foto_sketsa), modifier = Modifier.fillMaxSize())
            // Badge kategori putih padat agar tetap terbaca di atas foto apa pun warnanya
            KategoriDesain.dari(desain.kategori)?.let {
                Surface(
                    color = Color.White.copy(alpha = 0.9f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                ) {
                    Text(
                        stringResource(it.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(AtelierGradien.scrimFoto)
                    .padding(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 12.dp)
            ) {
                Text(desain.nama, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(formatRupiah(desain.harga), style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFE0B8))
            }
        }
    }
}
