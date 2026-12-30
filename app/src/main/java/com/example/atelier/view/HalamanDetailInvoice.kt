package com.example.atelier.view

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.atelier.modeldata.DataDetailInvoice
import com.example.atelier.view.komponen.GarisPutus
import com.example.atelier.view.komponen.warnaStatusInvoice
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.MetodeBayar
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.uicontroller.route.DestinasiDetailInvoice
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.formatTanggal
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BadgeStatusInvoice
import com.example.atelier.view.komponen.BarisInfo
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.FieldDropdown
import com.example.atelier.view.komponen.FieldTanggal
import com.example.atelier.view.komponen.KartuPolos
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.view.komponen.TombolProses
import com.example.atelier.viewmodel.InvoiceDetailViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.StatusMuat
import kotlinx.coroutines.launch

/*
 * Detail invoice (UC-11): total & status di header, lalu struk invoice
 * (data klien, rincian pesanan & pembayaran), dan tombol ekspor/buka PDF. Ubah status
 * pembayaran dan hapus (hanya Belum Lunas) ada di app bar
 * (REQ-INV-02, REQ-INV-03, REQ-INV-05).
 */
@Composable
fun HalamanDetailInvoice(
    navigateBack: () -> Unit,
    navigateToPesanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InvoiceDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    val pesanDiperbarui = stringResource(R.string.invoice_msg_diperbarui)
    val pesanFileTersimpan = stringResource(R.string.msg_file_tersimpan)
    val pesanTidakAdaAplikasi = stringResource(R.string.error_tidak_ada_aplikasi)

    LaunchedEffect(Unit) { viewModel.muatDetail() }
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    val invoice = (viewModel.status as? StatusMuat.Sukses)?.data

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = invoice?.nomorInvoice ?: stringResource(DestinasiDetailInvoice.titleRes),
                subjudul = stringResource(DestinasiDetailInvoice.titleRes),
                onKembali = navigateBack,
                aksi = {
                    if (invoice != null) {
                        IconButton(onClick = {
                            viewModel.mulaiUbah()
                            tampilForm = true
                        }) { Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_ubah)) }
                        // REQ-INV-03: invoice lunas tidak dapat dihapus (pesan dari server)
                        IconButton(onClick = { tampilHapus = true }, enabled = !viewModel.isProses) {
                            Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus))
                        }
                    }
                }
            ) {
                // Total dan status di dalam header
                if (invoice != null) {
                    Text(stringResource(R.string.invoice_total), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatRupiah(invoice.total), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                        BadgeStatusInvoice(StatusInvoice.dari(invoice.status), terang = true)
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
                val inv = status.data
                val statusInvoice = StatusInvoice.dari(inv.status)

                StrukInvoice(inv)

                // REQ-INV-05: ekspor PDF ke folder invoice di penyimpanan lokal
                TombolProses(
                    teks = stringResource(R.string.invoice_ekspor_pdf),
                    isLoading = viewModel.isProses,
                    onClick = { scope.launch { if (viewModel.eksporPdf()) viewModel.tampilkanPesan(pesanFileTersimpan) } },
                    ikon = Icons.Outlined.PictureAsPdf,
                    modifier = Modifier.fillMaxWidth()
                )
                val filePdf = viewModel.filePdf()
                if (filePdf != null) {
                    // Membuka file PDF lokal dengan aplikasi pembaca PDF melalui FileProvider
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(viewModel.uriFile(filePdf), "application/pdf")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                viewModel.tampilkanPesan(pesanTidakAdaAplikasi)
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.button_height))
                    ) { Text("${stringResource(R.string.invoice_buka_pdf)} (${filePdf.name})") }
                }
                TextButton(onClick = { navigateToPesanan(inv.pesananId) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pesanan_detail))
                }
            }
        }
    }

    // REQ-INV-02: ubah status, metode bayar, dan tanggal lunas
    if (tampilForm && invoice != null) {
        val form = viewModel.form
        SheetForm(
            judul = stringResource(R.string.invoice_form_ubah),
            isLoading = form.isLoading,
            pesanError = form.pesanError,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (viewModel.simpanUbah()) {
                        tampilForm = false
                        viewModel.tampilkanPesan(pesanDiperbarui)
                    }
                }
            }
        ) {
            FieldDropdown(
                label = stringResource(R.string.invoice_status),
                opsi = StatusInvoice.entries,
                terpilih = form.status,
                teksOpsi = { stringResource(it.labelRes) },
                onPilih = viewModel::updateStatus
            )
            FieldDropdown(
                label = stringResource(R.string.invoice_metode_bayar),
                opsi = MetodeBayar.entries,
                terpilih = form.metodeBayar,
                teksOpsi = { stringResource(it.labelRes) },
                onPilih = viewModel::updateMetode,
                error = form.errorMetode
            )
            // Tanggal lunas hanya diisi jika status Lunas
            if (form.status == StatusInvoice.LUNAS) {
                FieldTanggal(
                    label = stringResource(R.string.invoice_tanggal_lunas),
                    tanggal = form.tanggalLunas,
                    onPilih = viewModel::updateTanggalLunas,
                    error = form.errorTanggalLunas
                )
            }
        }
    }

    // Konfirmasi hapus invoice
    if (tampilHapus) {
        DialogHapus(
            onBatal = { tampilHapus = false },
            onKonfirmasi = {
                tampilHapus = false
                scope.launch { if (viewModel.hapusInvoice()) navigateBack() }
            }
        )
    }
}

/*
 * Tampilan invoice seperti struk/nota butik: nama butik, nomor & tanggal,
 * data klien, rincian pesanan, rincian pembayaran yang dipisah garis
 * putus-putus, dan stempel "LUNAS" miring jika invoice sudah dilunasi.
 */
@Composable
private fun StrukInvoice(inv: DataDetailInvoice) {
    val status = StatusInvoice.dari(inv.status)
    val lunas = status == StatusInvoice.LUNAS
    KartuPolos {
        Box {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ATELIER", style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 4.sp), color = MaterialTheme.colorScheme.primary)
                Text("${inv.nomorInvoice} · ${formatTanggal(inv.tanggalInvoice)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                GarisPutus(Modifier.padding(vertical = 6.dp))

                // Data klien
                JudulStruk(stringResource(R.string.pesanan_seksi_klien))
                BarisInfo(stringResource(R.string.invoice_nama_klien), inv.namaKlien)
                BarisInfo(stringResource(R.string.pesanan_no_hp_klien), inv.noHpKlien)
                BarisInfo(stringResource(R.string.pesanan_alamat_klien), inv.alamatKlien?.takeIf { it.isNotBlank() } ?: stringResource(R.string.label_strip))
                GarisPutus(Modifier.padding(vertical = 6.dp))

                // Rincian pesanan
                JudulStruk(stringResource(R.string.pesanan_seksi_pesanan))
                BarisInfo(stringResource(R.string.invoice_kode_pesanan), inv.kodePesanan)
                BarisInfo(stringResource(R.string.pesanan_desain), inv.namaDesain)
                BarisInfo(
                    stringResource(R.string.pesanan_bahan),
                    "${inv.namaBahan} (${inv.warnaBahan}), ${stringResource(R.string.format_meter, formatAngka(inv.jumlahBahan))}"
                )
                GarisPutus(Modifier.padding(vertical = 6.dp))

                // Rincian pembayaran
                JudulStruk(stringResource(R.string.pesanan_seksi_pembayaran))
                BarisInfo(stringResource(R.string.invoice_total), formatRupiah(inv.total))
                BarisInfo(stringResource(R.string.invoice_dp), formatRupiah(inv.dp))
                // Sisa bayar tetap total - DP (REQ-INV-02). Jika Lunas ditampilkan hijau dengan
                // keterangan "Dibayar" agar tidak terkesan masih harus ditagih
                if (lunas) {
                    BarisInfo(
                        stringResource(R.string.invoice_sisa_bayar),
                        stringResource(R.string.invoice_sisa_dibayar, formatRupiah(inv.sisaBayar)),
                        warnaNilai = warnaStatusInvoice(status)
                    )
                } else {
                    BarisInfo(stringResource(R.string.invoice_sisa_bayar), formatRupiah(inv.sisaBayar), tebal = true, warnaNilai = MaterialTheme.colorScheme.primary)
                }
                BarisInfo(
                    stringResource(R.string.invoice_metode_bayar),
                    MetodeBayar.dari(inv.metodeBayar)?.let { stringResource(it.labelRes) } ?: stringResource(R.string.label_strip)
                )
                if (lunas) BarisInfo(stringResource(R.string.invoice_tanggal_lunas), formatTanggal(inv.tanggalLunas))
            }
            // Stempel LUNAS miring di pojok kanan atas
            if (lunas) {
                val warna = warnaStatusInvoice(status)
                Text(
                    stringResource(R.string.invoice_status_lunas).uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 3.sp),
                    fontWeight = FontWeight.Black,
                    color = warna.copy(alpha = 0.75f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 22.dp, end = 18.dp)
                        .rotate(-14f)
                        .border(2.5.dp, warna.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// Judul bagian di dalam struk (huruf kapital kecil abu-abu)
@Composable
private fun JudulStruk(teks: String) {
    Text(teks.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
}
