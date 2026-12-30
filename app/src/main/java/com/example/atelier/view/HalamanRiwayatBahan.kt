package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMade
import androidx.compose.material.icons.automirrored.outlined.CallReceived
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataRiwayatBahan
import com.example.atelier.modeldata.JenisRiwayatBahan
import com.example.atelier.uicontroller.route.DestinasiRiwayatBahan
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatWaktu
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.IkonBulat
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.view.komponen.warnaJenisRiwayat
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.RiwayatBahanViewModel

/*
 * Riwayat penggunaan bahan (SRS 3.12): terbaru di atas beserta jenis,
 * jumlah meter, kode pesanan, pengguna, dan waktu. Pemakaian ditandai "-"
 * merah, Pengembalian "+" hijau. Hanya dapat dilihat dan dicari (REQ-RBH-04).
 */
@Composable
fun HalamanRiwayatBahan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RiwayatBahanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val bahan = viewModel.bahan
    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = stringResource(DestinasiRiwayatBahan.titleRes),
                subjudul = bahan?.let { "${it.nama} · ${stringResource(R.string.bahan_stok)} ${formatAngka(it.stokMeter)} m" },
                onKembali = navigateBack
            ) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.riwayat_bahan_cari_hint)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            BarisFilter(
                opsi = JenisRiwayatBahan.entries,
                terpilih = viewModel.filterJenis,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterJenis
            )
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterJenis != null,
                onCobaLagi = { viewModel.muatRiwayat() }
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { riwayat -> ItemRiwayatBahan(riwayat) }
                }
            }
        }
    }
}

// Satu baris riwayat: ikon arah, kode pesanan, keterangan, pengguna & waktu, dan jumlah meter
@Composable
private fun ItemRiwayatBahan(riwayat: DataRiwayatBahan) {
    val jenis = JenisRiwayatBahan.dari(riwayat.jenis)
    val pemakaian = jenis == JenisRiwayatBahan.PEMAKAIAN
    val warna = warnaJenisRiwayat(jenis)
    ItemDaftar(
        judul = riwayat.keterangan?.takeIf { it.isNotBlank() } ?: stringResource(jenis.labelRes),
        overline = riwayat.kodePesanan ?: stringResource(R.string.label_strip),
        subjudul = "${riwayat.namaUser} · ${formatWaktu(riwayat.waktu)}",
        leading = { IkonBulat(if (pemakaian) Icons.AutoMirrored.Outlined.CallMade else Icons.AutoMirrored.Outlined.CallReceived, warna) },
        trailing = {
            Text(
                (if (pemakaian) "-" else "+") + stringResource(R.string.format_meter, formatAngka(riwayat.jumlahMeter)),
                style = MaterialTheme.typography.titleMedium,
                color = warna
            )
        }
    )
}
