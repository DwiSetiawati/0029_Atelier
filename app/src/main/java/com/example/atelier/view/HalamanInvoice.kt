package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataInvoice
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.uicontroller.route.DestinasiInvoice
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.formatTanggal
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BadgeStatusInvoice
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.IkonBulat
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.warnaStatusInvoice
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.viewmodel.InvoiceViewModel
import com.example.atelier.viewmodel.PenyediaViewModel

/*
 * Daftar invoice: nomor invoice, kode pesanan, nama klien, total, dan status
 * dengan pencarian nomor/kode dan filter status (REQ-INV-04). Invoice dibuat
 * dari detail pesanan (REQ-INV-01).
 */
@Composable
fun HalamanInvoice(
    navigateBack: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InvoiceViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muatInvoice() }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(judul = stringResource(DestinasiInvoice.titleRes), onKembali = navigateBack) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.invoice_cari_hint)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            BarisFilter(
                opsi = StatusInvoice.entries,
                terpilih = viewModel.filterStatus,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterStatus
            )
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterStatus != null,
                onCobaLagi = { viewModel.muatInvoice() }
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { invoice ->
                        ItemInvoice(invoice = invoice, onClick = { navigateToDetail(invoice.id) })
                    }
                }
            }
        }
    }
}

// Item invoice: ikon berwarna status, nomor, nama klien, kode pesanan & tanggal, lalu total dan status di kanan
@Composable
private fun ItemInvoice(invoice: DataInvoice, onClick: () -> Unit) {
    ItemDaftar(
        judul = invoice.namaKlien,
        overline = invoice.nomorInvoice,
        subjudul = "${invoice.kodePesanan} · ${formatTanggal(invoice.tanggalInvoice)}",
        onClick = onClick,
        leading = { IkonBulat(Icons.AutoMirrored.Outlined.ReceiptLong, warnaStatusInvoice(StatusInvoice.dari(invoice.status))) },
        trailing = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(formatRupiah(invoice.total), style = MaterialTheme.typography.titleSmall)
                BadgeStatusInvoice(StatusInvoice.dari(invoice.status))
            }
        }
    )
}
