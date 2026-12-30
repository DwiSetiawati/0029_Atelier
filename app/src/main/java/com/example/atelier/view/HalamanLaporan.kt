package com.example.atelier.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import com.example.atelier.ui.theme.AtelierGradien
import com.example.atelier.view.komponen.IkonBulat
import com.example.atelier.view.komponen.KartuHero
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataLaporan
import com.example.atelier.modeldata.FileLaporan
import com.example.atelier.uicontroller.route.DestinasiLaporan
import com.example.atelier.utilitas.LocaleIndonesia
import com.example.atelier.utilitas.formatBulan
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.formatTanggal
import com.example.atelier.utilitas.formatUkuranFile
import com.example.atelier.view.komponen.GarisPemisah
import com.example.atelier.view.komponen.GrafikBatang
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.KartuStatistik
import com.example.atelier.view.komponen.JudulSeksi
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.view.komponen.TombolProses
import com.example.atelier.viewmodel.LaporanViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.StatusMuat
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.util.Date

/*
 * UC-13 Melihat Laporan Pendapatan (Super Admin, SRS 3.14): pilih bulan,
 * total pendapatan, grafik pendapatan per tanggal, ekspor CSV, daftar
 * invoice lunas, dan daftar file laporan yang dapat dibuka.
 */
@Composable
fun HalamanLaporan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilPilihBulan by rememberSaveable { mutableStateOf(false) }
    val pesanFileTersimpan = stringResource(R.string.msg_file_tersimpan)

    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = stringResource(DestinasiLaporan.titleRes),
                subjudul = stringResource(R.string.laporan_subjudul),
                onKembali = navigateBack
            ) {
                // Pemilih bulan: panah kiri/kanan dan kapsul nama bulan (ketuk untuk memilih langsung)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { viewModel.geserBulan(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                    }
                    Surface(
                        onClick = { tampilPilihBulan = true },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            formatBulan(viewModel.bulan),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.geserBulan(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val status = viewModel.status) {
                is StatusMuat.Memuat -> item { TampilanMemuat(Modifier.height(240.dp)) }
                is StatusMuat.Gagal -> item {
                    TampilanGagal(status.pesan, viewModel::muatLaporan, Modifier.heightIn(min = 260.dp))
                }
                is StatusMuat.Sukses -> isiLaporan(
                    laporan = status.data,
                    isProses = viewModel.isProses,
                    onEkspor = { scope.launch { if (viewModel.eksporCsv()) viewModel.tampilkanPesan(pesanFileTersimpan) } }
                )
            }

            // REQ-LAP-03: daftar file laporan yang sudah diekspor (dibaca dari penyimpanan lokal)
            item {
                KartuSeksi(judul = stringResource(R.string.laporan_daftar_file), ikon = Icons.Outlined.FolderOpen) {
                    if (viewModel.daftarFile.isEmpty()) {
                        Text(
                            stringResource(R.string.laporan_file_kosong),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    viewModel.daftarFile.forEachIndexed { index, file ->
                        if (index > 0) GarisPemisah()
                        ItemFileLaporan(file = file, onClick = { viewModel.bukaFile(file) })
                    }
                }
            }
        }
    }

    if (tampilPilihBulan) {
        DialogPilihBulan(
            bulanAwal = viewModel.bulan,
            onPilih = {
                tampilPilihBulan = false
                viewModel.pilihBulan(it)
            },
            onBatal = { tampilPilihBulan = false }
        )
    }

    // Dialog isi file CSV yang dibaca dari penyimpanan lokal
    viewModel.fileDibuka?.let { file ->
        AlertDialog(
            onDismissRequest = viewModel::tutupFile,
            icon = { Icon(Icons.Outlined.Description, contentDescription = null) },
            title = { Text(file.nama, style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    file.isi,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                )
            },
            confirmButton = { TextButton(onClick = viewModel::tutupFile) { Text(stringResource(R.string.action_tutup)) } }
        )
    }
}

/*
 * Isi laporan bulan terpilih (REQ-LAP-01): total pendapatan, jumlah invoice,
 * grafik pendapatan per tanggal, tombol ekspor CSV, dan daftar invoice lunas.
 * Bulan tanpa invoice lunas menampilkan Rp0 dan keterangan data kosong.
 */
private fun LazyListScope.isiLaporan(
    laporan: DataLaporan,
    isProses: Boolean,
    onEkspor: () -> Unit
) {
    item {
        KartuHero(
            judul = stringResource(R.string.laporan_total_pendapatan),
            nilai = formatRupiah(laporan.totalPendapatan),
            ikon = Icons.Outlined.Payments,
            latar = AtelierGradien.sage,
            keterangan = formatBulan(laporan.bulan)
        )
    }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuStatistik(
                judul = stringResource(R.string.laporan_jumlah_invoice),
                nilai = laporan.jumlahInvoice.toString(),
                ikon = Icons.Outlined.TaskAlt,
                warna = colorResource(R.color.status_lunas),
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                judul = stringResource(R.string.laporan_rata_rata),
                nilai = if (laporan.jumlahInvoice > 0) formatRupiah(laporan.totalPendapatan / laporan.jumlahInvoice) else formatRupiah(0),
                ikon = Icons.Outlined.BarChart,
                modifier = Modifier.weight(1f)
            )
        }
    }
    // Grafik batang pendapatan per tanggal dalam bulan terpilih
    item {
        KartuSeksi(judul = stringResource(R.string.laporan_grafik), ikon = Icons.Outlined.BarChart) {
            val jumlahHari = YearMonth.parse(laporan.bulan).lengthOfMonth()
            val perHari = FloatArray(jumlahHari)
            laporan.daftarInvoice.forEach { inv ->
                val hari = inv.tanggalLunas.takeLast(2).toIntOrNull()
                if (hari != null && hari in 1..jumlahHari) perHari[hari - 1] += inv.total.toFloat()
            }
            GrafikBatang(nilai = perHari.toList())
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("1", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                Text("15", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text("$jumlahHari", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
        }
    }
    // REQ-LAP-02: ekspor ke laporan_pendapatan_<tahun-bulan>.csv
    item {
        TombolProses(
            teks = stringResource(R.string.laporan_ekspor_csv),
            isLoading = isProses,
            onClick = onEkspor,
            ikon = Icons.Outlined.FileDownload,
            modifier = Modifier.fillMaxWidth()
        )
    }
    item { JudulSeksi(stringResource(R.string.laporan_daftar_invoice)) }
    if (laporan.daftarInvoice.isEmpty()) {
        item {
            Text(
                stringResource(R.string.laporan_data_kosong),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    items(laporan.daftarInvoice, key = { it.id }) { inv ->
        ItemDaftar(
            judul = inv.namaKlien,
            overline = inv.nomorInvoice,
            leading = { IkonBulat(Icons.Outlined.TaskAlt, colorResource(R.color.status_lunas)) },
            subjudul = "${inv.kodePesanan} · ${stringResource(R.string.invoice_tanggal_lunas)} ${formatTanggal(inv.tanggalLunas)}",
            trailing = { Text(formatRupiah(inv.total), style = MaterialTheme.typography.titleSmall) }
        )
    }
}

// Satu baris file CSV: ikon, nama file, ukuran, dan waktu dibuat (ketuk untuk membaca isinya)
@Composable
private fun ItemFileLaporan(file: FileLaporan, onClick: () -> Unit) {
    val formatWaktuFile = remember { SimpleDateFormat("d MMM yyyy, HH:mm", LocaleIndonesia) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
    ) {
        Icon(Icons.Outlined.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(file.nama, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${formatUkuranFile(file.ukuranByte)} · ${formatWaktuFile.format(Date(file.terakhirDiubah))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/*
 * Dialog memilih bulan laporan: pilih tahun dengan panah, lalu ketuk
 * salah satu dari 12 bulan (nama bulan dari string-array nama_bulan).
 */
@Composable
private fun DialogPilihBulan(bulanAwal: String, onPilih: (String) -> Unit, onBatal: () -> Unit) {
    val awal = remember(bulanAwal) { YearMonth.parse(bulanAwal) }
    var tahun by remember { mutableIntStateOf(awal.year) }
    val namaBulan = stringArrayResource(R.array.nama_bulan)
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.laporan_pilih_bulan)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { tahun-- }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null) }
                    Text(
                        tahun.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { tahun++ }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 260.dp)
                ) {
                    itemsIndexed(namaBulan.toList()) { index, nama ->
                        FilterChip(
                            selected = tahun == awal.year && index + 1 == awal.monthValue,
                            onClick = { onPilih(YearMonth.of(tahun, index + 1).toString()) },
                            label = { Text(nama.take(3)) }
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.action_batal)) } }
    )
}
