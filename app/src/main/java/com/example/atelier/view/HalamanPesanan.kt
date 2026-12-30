package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Visibility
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataPesanan
import com.example.atelier.modeldata.Tahap
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiPesanan
import com.example.atelier.utilitas.formatTanggal
import com.example.atelier.utilitas.sisaHari
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.BadgeTahap
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.PesananFormViewModel
import com.example.atelier.viewmodel.PesananViewModel
import kotlinx.coroutines.launch

/*
 * Daftar pesanan (UC-04 & UC-06): kode, nama klien, desain, tahap, dan tenggat
 * dengan pencarian kode/nama/nomor HP dan filter tahap (REQ-PSN-06).
 * Tombol tambah hanya untuk Staff dan Super Admin; Desainer hanya melihat (REQ-MNT-01).
 */
@Composable
fun HalamanPesanan(
    sesi: Sesi,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: PesananFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val bisaKelola = sesi.peran.bisaKelolaData
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanTersimpan = stringResource(R.string.pesanan_msg_tersimpan)

    // Muat ulang daftar setiap kali halaman ini dibuka / kembali dari detail
    LaunchedEffect(Unit) { viewModel.muatPesanan() }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(judul = stringResource(DestinasiPesanan.titleRes)) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.pesanan_cari_hint)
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
            // Filter tahap produksi
            BarisFilter(
                opsi = Tahap.entries,
                terpilih = viewModel.filterTahap,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterTahap
            )
            if (!bisaKelola) LabelHanyaBaca(Modifier.padding(start = 16.dp, top = 8.dp))
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterTahap != null,
                onCobaLagi = { viewModel.muatPesanan() }
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { pesanan ->
                        ItemPesanan(pesanan = pesanan, onClick = { navigateToDetail(pesanan.id) })
                    }
                }
            }
        }
    }

    // Bottom sheet form tambah pesanan
    if (tampilForm) {
        FormPesananSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatPesanan()
                        snackbarHostState.showSnackbar(pesanTersimpan)
                    }
                }
            }
        )
    }
}

/*
 * Item satu pesanan (dipakai juga di Beranda): avatar inisial klien, kode,
 * nama klien, desain, badge tahap di kanan, dan tenggat di bawah.
 */
@Composable
fun ItemPesanan(pesanan: DataPesanan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tahap = Tahap.dari(pesanan.tahap)
    ItemDaftar(
        judul = pesanan.namaKlien,
        overline = pesanan.kodePesanan,
        subjudul = pesanan.namaDesain,
        onClick = onClick,
        modifier = modifier,
        leading = { AvatarInisial(nama = pesanan.namaKlien) },
        trailing = { BadgeTahap(tahap) },
        bawah = { InfoTenggat(deadline = pesanan.deadline, selesai = tahap == Tahap.SELESAI, denganLabel = false) }
    )
}

/*
 * Tenggat beserta sisa hari. Teks berwarna oranye jika tenggat <= 3 hari dan
 * merah jika sudah lewat, agar pesanan mendesak mudah dikenali.
 * "terang" = true membuat teks putih (untuk di dalam header gradien).
 * "denganLabel" = false menghilangkan kata "Tenggat" agar muat satu baris di daftar.
 */
@Composable
fun InfoTenggat(deadline: String, selesai: Boolean, modifier: Modifier = Modifier, terang: Boolean = false, denganLabel: Boolean = true) {
    val sisa = sisaHari(deadline)
    val normal = if (terang) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val warna: Color = when {
        terang || selesai || sisa == null -> normal
        sisa < 0 -> MaterialTheme.colorScheme.error
        sisa <= 3 -> colorResource(R.color.stok_menipis)
        else -> normal
    }
    val keterangan = when {
        selesai || sisa == null -> ""
        sisa < 0 -> " · lewat ${-sisa} hari"
        sisa == 0L -> " · hari ini"
        else -> " · $sisa hari lagi"
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Event, contentDescription = null, tint = warna, modifier = Modifier.size(14.dp))
        val label = if (denganLabel) "${stringResource(R.string.pesanan_tenggat)} " else ""
        Text(
            "$label${formatTanggal(deadline)}$keterangan",
            style = MaterialTheme.typography.bodySmall,
            color = warna,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

// Penanda "Mode hanya-baca" untuk Desainer (REQ-MNT-02)
@Composable
fun LabelHanyaBaca(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        Text(
            stringResource(R.string.label_hanya_baca),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
