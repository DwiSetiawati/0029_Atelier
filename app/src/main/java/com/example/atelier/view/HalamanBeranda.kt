package com.example.atelier.view

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.BadgeStatus
import com.example.atelier.view.komponen.BarisLegenda
import com.example.atelier.view.komponen.DiagramDonut
import com.example.atelier.view.komponen.IkonBulat
import com.example.atelier.view.komponen.KartuHero
import com.example.atelier.view.komponen.PotonganDonut
import com.example.atelier.view.komponen.SwatchKain
import com.example.atelier.view.komponen.tumpukKeAtas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataBahan
import com.example.atelier.modeldata.DataDashboard
import com.example.atelier.modeldata.DataPesanan
import com.example.atelier.modeldata.Peran
import com.example.atelier.modeldata.Tahap
import com.example.atelier.repositori.Sesi
import com.example.atelier.utilitas.formatHariIniLengkap
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.jamSekarang
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.JudulSeksi
import com.example.atelier.view.komponen.KartuPolos
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.KartuStatistik
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.view.komponen.warnaTahap
import com.example.atelier.viewmodel.BerandaViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.StatusMuat

/*
 * UC-02 Melihat Beranda: ringkasan sesuai peran (SRS 3.5).
 * - Super Admin: pendapatan bulan ini, pesanan aktif, tenggat <= 3 hari,
 *   jumlah akun per peran, dan stok menipis (REQ-DASH-01)
 * - Staff: pesanan aktif urut tenggat, invoice belum lunas, stok menipis (REQ-DASH-02)
 * - Desainer: jumlah pesanan per tahap dan lima feedback terbaru (REQ-DASH-03)
 * Tarik layar ke bawah untuk menyegarkan data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBeranda(
    sesi: Sesi,
    navigateToPesanan: (Int) -> Unit,
    navigateToBahan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Data dimuat ulang setiap kali Beranda dibuka
    LaunchedEffect(Unit) { viewModel.muatRingkasan() }

    // Sapaan sesuai jam saat ini
    val sapaan = when (jamSekarang()) {
        in 4..10 -> R.string.sapaan_pagi
        in 11..14 -> R.string.sapaan_siang
        in 15..17 -> R.string.sapaan_sore
        else -> R.string.sapaan_malam
    }

    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = viewModel.isMenyegarkan,
            onRefresh = { viewModel.muatRingkasan(segarkan = true) },
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header gradien: sapaan, nama, peran, dan tanggal hari ini
                item {
                    AppBarAtelier(
                        judul = "${stringResource(sapaan)}, ${sesi.nama.substringBefore(" ")}",
                        subjudul = formatHariIniLengkap(),
                        aksi = { AvatarInisial(nama = sesi.nama, modifier = Modifier.padding(end = 12.dp)) }
                    ) {
                        BadgeStatus(stringResource(sesi.peran.labelRes), Color.White, terang = true)
                        Spacer(Modifier.height(64.dp))
                    }
                }
                when (val status = viewModel.status) {
                    is StatusMuat.Memuat -> item { TampilanMemuat(Modifier.height(300.dp)) }
                    is StatusMuat.Gagal -> item { TampilanGagal(status.pesan, { viewModel.muatRingkasan() }, Modifier.height(360.dp)) }
                    is StatusMuat.Sukses -> when (sesi.peran) {
                        Peran.SUPER_ADMIN -> berandaSuperAdmin(status.data, navigateToPesanan, navigateToBahan)
                        Peran.STAFF -> berandaStaff(status.data, navigateToPesanan, navigateToBahan)
                        Peran.DESAINER -> berandaDesainer(status.data, navigateToPesanan)
                    }
                }
            }
        }
    }
}

// Jarak kiri-kanan seragam untuk isi Beranda
private val Tepi = Modifier.padding(horizontal = 16.dp)

// Jarak kartu hero menumpuk ke bagian bawah header
private val TUMPUK = 60.dp

// REQ-DASH-01: isi Beranda Super Admin
private fun LazyListScope.berandaSuperAdmin(
    data: DataDashboard,
    navigateToPesanan: (Int) -> Unit,
    navigateToBahan: (Int) -> Unit
) {
    item {
        KartuHero(
            judul = stringResource(R.string.beranda_pendapatan_bulan_ini),
            nilai = formatRupiah(data.pendapatanBulanIni ?: 0),
            ikon = Icons.Outlined.Payments,
            modifier = Tepi.tumpukKeAtas(TUMPUK)
        )
    }
    item {
        Row(modifier = Tepi, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuStatistik(
                judul = stringResource(R.string.beranda_pesanan_aktif),
                nilai = (data.pesananAktif ?: 0).toString(),
                ikon = Icons.Outlined.ShoppingBag,
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                judul = stringResource(R.string.beranda_tenggat_dekat),
                nilai = (data.pesananTenggatDekat?.size ?: 0).toString(),
                ikon = Icons.Outlined.Timer,
                warna = colorResource(R.color.stok_menipis),
                modifier = Modifier.weight(1f)
            )
        }
    }
    // Jumlah akun per peran
    item {
        KartuSeksi(judul = stringResource(R.string.beranda_jumlah_akun), ikon = Icons.Outlined.SupervisorAccount, modifier = Tepi) {
            Row {
                data.jumlahAkun.orEmpty().forEach { item ->
                    // Ikon & warna berbeda untuk setiap peran
                    val (ikon, warna) = when (Peran.dari(item.role)) {
                        Peran.SUPER_ADMIN -> Icons.Outlined.Badge to MaterialTheme.colorScheme.primary
                        Peran.STAFF -> Icons.Outlined.Inventory2 to MaterialTheme.colorScheme.secondary
                        else -> Icons.Outlined.DesignServices to MaterialTheme.colorScheme.tertiary
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        IkonBulat(ikon, warna)
                        Text(item.jumlah.toString(), style = MaterialTheme.typography.headlineSmall)
                        Text(
                            Peran.dari(item.role)?.let { stringResource(it.labelRes) } ?: item.role,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    daftarPesanan(R.string.beranda_tenggat_dekat, data.pesananTenggatDekat.orEmpty(), navigateToPesanan)
    daftarStokMenipis(data.bahanStokMenipis.orEmpty(), navigateToBahan)
}

// REQ-DASH-02: isi Beranda Staff
private fun LazyListScope.berandaStaff(
    data: DataDashboard,
    navigateToPesanan: (Int) -> Unit,
    navigateToBahan: (Int) -> Unit
) {
    item {
        KartuHero(
            judul = stringResource(R.string.beranda_pesanan_aktif),
            nilai = (data.pesananAktif ?: 0).toString(),
            ikon = Icons.Outlined.ShoppingBag,
            modifier = Tepi.tumpukKeAtas(TUMPUK)
        )
    }
    item {
        Row(modifier = Tepi, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuStatistik(
                judul = stringResource(R.string.beranda_stok_menipis),
                nilai = (data.bahanStokMenipis?.size ?: 0).toString(),
                ikon = Icons.Outlined.Inventory2,
                warna = colorResource(R.color.stok_menipis),
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                judul = stringResource(R.string.beranda_invoice_belum_lunas),
                nilai = (data.invoiceBelumLunas ?: 0).toString(),
                ikon = Icons.AutoMirrored.Outlined.ReceiptLong,
                warna = colorResource(R.color.status_belum_lunas),
                modifier = Modifier.weight(1f)
            )
        }
    }
    daftarPesanan(R.string.beranda_pesanan_urut_tenggat, data.daftarPesananAktif.orEmpty(), navigateToPesanan)
    daftarStokMenipis(data.bahanStokMenipis.orEmpty(), navigateToBahan)
}

// REQ-DASH-03: isi Beranda Desainer
private fun LazyListScope.berandaDesainer(data: DataDashboard, navigateToPesanan: (Int) -> Unit) {
    val perTahap = data.pesananPerTahap.orEmpty()
    item {
        KartuHero(
            judul = stringResource(R.string.beranda_pesanan_aktif),
            nilai = perTahap.filter { it.tahap != Tahap.SELESAI.name }.sumOf { it.jumlah }.toString(),
            ikon = Icons.Outlined.ShoppingBag,
            modifier = Tepi.tumpukKeAtas(TUMPUK)
        )
    }
    // Diagram donat jumlah pesanan per tahap beserta legendanya
    item {
        KartuSeksi(judul = stringResource(R.string.beranda_pesanan_per_tahap), ikon = Icons.Outlined.PieChart, modifier = Tepi) {
            val total = perTahap.sumOf { it.jumlah }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DiagramDonut(data = perTahap.map { PotonganDonut(warnaTahap(Tahap.dari(it.tahap)), it.jumlah.toFloat()) }) {
                    Text(total.toString(), style = MaterialTheme.typography.headlineMedium)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    perTahap.forEach { item ->
                        val tahap = Tahap.dari(item.tahap)
                        BarisLegenda(warnaTahap(tahap), stringResource(tahap.labelRes), item.jumlah.toString())
                    }
                }
            }
        }
    }
    item { JudulSeksi(stringResource(R.string.beranda_feedback_terbaru), Tepi) }
    val feedback = data.feedbackTerbaru.orEmpty()
    if (feedback.isEmpty()) item { TeksKosong(stringResource(R.string.feedback_kosong)) }
    items(feedback, key = { "fb_${it.id}" }) { item ->
        KartuPolos(onClick = { navigateToPesanan(item.pesananId) }, modifier = Tepi) {
            IsiFeedback(
                feedback = item,
                tampilKodePesanan = true,
                bisaUbah = false,
                bisaHapus = false,
                onUbah = {},
                onHapus = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

// Daftar pesanan pada Beranda (tenggat dekat / pesanan aktif)
private fun LazyListScope.daftarPesanan(judulRes: Int, daftar: List<DataPesanan>, navigateToPesanan: (Int) -> Unit) {
    item { JudulSeksi(stringResource(judulRes), Tepi) }
    if (daftar.isEmpty()) item { TeksKosong(stringResource(R.string.state_data_kosong)) }
    items(daftar, key = { "psn_$judulRes${it.id}" }) { pesanan ->
        ItemPesanan(pesanan = pesanan, onClick = { navigateToPesanan(pesanan.id) }, modifier = Tepi)
    }
}

// Carousel horizontal bahan dengan stok di bawah 5 meter
private fun LazyListScope.daftarStokMenipis(bahan: List<DataBahan>, navigateToBahan: (Int) -> Unit) {
    item { JudulSeksi(stringResource(R.string.beranda_stok_menipis), Tepi) }
    if (bahan.isEmpty()) {
        item { TeksKosong(stringResource(R.string.beranda_tidak_ada_stok_menipis)) }
        return
    }
    item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(bahan, key = { it.id }) { item ->
                KartuPolos(onClick = { navigateToBahan(item.id) }, modifier = Modifier.width(150.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SwatchKain(item.warna)
                        Text(item.nama, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.warna, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            stringResource(R.string.format_meter, formatAngka(item.stokMeter)),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorResource(R.color.stok_menipis)
                        )
                    }
                }
            }
        }
    }
}

// Teks kecil saat suatu bagian tidak memiliki data
@Composable
private fun TeksKosong(teks: String) {
    Text(teks, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Tepi)
}
