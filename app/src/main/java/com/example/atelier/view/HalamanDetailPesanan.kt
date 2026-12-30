package com.example.atelier.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataDetailPesanan
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.Peran
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.modeldata.Tahap
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiDetailPesanan
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.formatTanggal
import com.example.atelier.utilitas.formatWaktu
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.BadgeStatusInvoice
import com.example.atelier.view.komponen.BadgeTahap
import com.example.atelier.view.komponen.BarisInfo
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.DialogKonfirmasi
import com.example.atelier.view.komponen.GambarLokal
import com.example.atelier.view.komponen.GarisPemisah
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.TampilanGagal
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.view.komponen.TombolProses
import com.example.atelier.view.komponen.warnaTahap
import com.example.atelier.viewmodel.FeedbackFormViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.PesananDetailViewModel
import com.example.atelier.viewmodel.PesananFormViewModel
import com.example.atelier.viewmodel.StatusMuat
import kotlinx.coroutines.launch
import java.io.File

/*
 * Detail pesanan: ringkasan di header, progres produksi, data klien, ukuran badan,
 * data pesanan, pembayaran & invoice, foto referensi, riwayat ukuran,
 * riwayat progres, dan feedback. Untuk Desainer seluruhnya hanya-baca tanpa
 * tombol tambah, ubah, hapus, atau majukan tahap (REQ-MNT-02).
 */
@Composable
fun HalamanDetailPesanan(
    sesi: Sesi,
    navigateBack: () -> Unit,
    navigateToInvoice: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PesananDetailViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: PesananFormViewModel = viewModel(factory = PenyediaViewModel.Factory),
    feedbackFormViewModel: FeedbackFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val bisaKelola = sesi.peran.bisaKelolaData
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Status tampil/tidaknya bottom sheet & dialog
    var tampilFormPesanan by rememberSaveable { mutableStateOf(false) }
    var tampilFormFeedback by rememberSaveable { mutableStateOf(false) }
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    var tampilMajukan by rememberSaveable { mutableStateOf(false) }
    var feedbackDihapus by remember { mutableStateOf<DataFeedback?>(null) }

    val pesanDiperbarui = stringResource(R.string.pesanan_msg_diperbarui)
    val pesanProgres = stringResource(R.string.progres_msg_diperbarui)
    val pesanFeedback = stringResource(R.string.feedback_msg_tersimpan)
    val pesanDihapus = stringResource(R.string.msg_data_dihapus)

    LaunchedEffect(Unit) { viewModel.muatDetail() }
    // Menampilkan pesan sukses/gagal dari ViewModel sebagai snackbar
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    val detail = (viewModel.status as? StatusMuat.Sukses)?.data
    val tahap = detail?.let { Tahap.dari(it.tahap) }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(
                judul = detail?.kodePesanan ?: stringResource(DestinasiDetailPesanan.titleRes),
                subjudul = stringResource(DestinasiDetailPesanan.titleRes),
                onKembali = navigateBack,
                aksi = {
                    // Tombol ubah & hapus hanya untuk Staff dan Super Admin
                    if (bisaKelola && detail != null) {
                        IconButton(onClick = {
                            formViewModel.mulaiUbah(detail)
                            tampilFormPesanan = true
                        }) { Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_ubah)) }
                        IconButton(onClick = { tampilHapus = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus))
                        }
                    }
                }
            ) {
                // Ringkasan pesanan di dalam header: nama klien, desain, tahap, tenggat
                if (detail != null && tahap != null) {
                    Text(detail.namaKlien, style = MaterialTheme.typography.headlineSmall)
                    Text(detail.namaDesain, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgeTahap(tahap, terang = true)
                        InfoTenggat(deadline = detail.deadline, selesai = tahap == Tahap.SELESAI, terang = true)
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
            is StatusMuat.Sukses -> IsiDetailPesanan(
                detail = status.data,
                sesi = sesi,
                fotoReferensi = viewModel.fileFotoReferensi(status.data.fotoReferensi),
                isProses = viewModel.isProses,
                onMajukan = { tampilMajukan = true },
                onBuatInvoice = { scope.launch { viewModel.buatInvoice()?.let(navigateToInvoice) } },
                onLihatInvoice = navigateToInvoice,
                onTambahFeedback = {
                    feedbackFormViewModel.mulaiTambah(status.data.id, status.data.kodePesanan)
                    tampilFormFeedback = true
                },
                onUbahFeedback = {
                    feedbackFormViewModel.mulaiUbah(it)
                    tampilFormFeedback = true
                },
                onHapusFeedback = { feedbackDihapus = it },
                modifier = modifierIsi
            )
        }
    }

    // ---------------- Form ubah pesanan ----------------
    if (tampilFormPesanan) {
        FormPesananSheet(
            viewModel = formViewModel,
            onTutup = { tampilFormPesanan = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilFormPesanan = false
                        viewModel.muatDetail()
                        viewModel.tampilkanPesan(pesanDiperbarui)
                    }
                }
            }
        )
    }

    // ---------------- Form tambah / ubah feedback ----------------
    if (tampilFormFeedback) {
        FormFeedbackSheet(
            viewModel = feedbackFormViewModel,
            onTutup = { tampilFormFeedback = false },
            onSimpan = {
                scope.launch {
                    if (feedbackFormViewModel.simpan()) {
                        tampilFormFeedback = false
                        viewModel.muatDetail()
                        viewModel.tampilkanPesan(pesanFeedback)
                    }
                }
            }
        )
    }

    // ---------------- Hapus pesanan (REQ-PSN-08) ----------------
    if (tampilHapus) {
        DialogHapus(
            onBatal = { tampilHapus = false },
            onKonfirmasi = {
                tampilHapus = false
                scope.launch { if (viewModel.hapusPesanan()) navigateBack() }
            }
        )
    }

    // ---------------- Majukan tahap + catatan (REQ-PRG-02) ----------------
    val tahapBerikutnya = tahap?.berikutnya
    if (tampilMajukan && tahap != null && tahapBerikutnya != null) {
        var catatan by rememberSaveable { mutableStateOf("") }
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_majukan_judul),
            pesan = "",
            teksKonfirmasi = stringResource(R.string.progres_majukan),
            onBatal = { tampilMajukan = false },
            onKonfirmasi = {
                tampilMajukan = false
                scope.launch { if (viewModel.majukanTahap(catatan)) viewModel.tampilkanPesan(pesanProgres) }
            },
            konten = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.dialog_majukan_pesan, stringResource(tahap.labelRes), stringResource(tahapBerikutnya.labelRes)))
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("${stringResource(R.string.progres_catatan)} ${stringResource(R.string.label_opsional)}") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            }
        )
    }

    // ---------------- Hapus feedback (REQ-FDB-04) ----------------
    feedbackDihapus?.let { feedback ->
        DialogHapus(
            onBatal = { feedbackDihapus = null },
            onKonfirmasi = {
                feedbackDihapus = null
                scope.launch { if (viewModel.hapusFeedback(feedback)) viewModel.tampilkanPesan(pesanDihapus) }
            }
        )
    }
}

/*
 * Isi detail pesanan dalam satu LazyColumn berisi kartu-kartu seksi yang
 * seragam. Komponen ini hanya menampilkan data; aksi dikirim lewat callback.
 */
@Composable
private fun IsiDetailPesanan(
    detail: DataDetailPesanan,
    sesi: Sesi,
    fotoReferensi: File?,
    isProses: Boolean,
    onMajukan: () -> Unit,
    onBuatInvoice: () -> Unit,
    onLihatInvoice: (Int) -> Unit,
    onTambahFeedback: () -> Unit,
    onUbahFeedback: (DataFeedback) -> Unit,
    onHapusFeedback: (DataFeedback) -> Unit,
    modifier: Modifier = Modifier
) {
    val bisaKelola = sesi.peran.bisaKelolaData
    val tahap = Tahap.dari(detail.tahap)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!bisaKelola) item { LabelHanyaBaca() }

        // Progres produksi + tombol majukan (REQ-PRG-01..04)
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_progres), ikon = Icons.Outlined.Timeline) {
                StepperTahap(tahap = tahap)
                if (bisaKelola) {
                    val berikutnya = tahap.berikutnya
                    if (berikutnya != null) {
                        TombolProses(
                            teks = stringResource(R.string.progres_majukan_ke, stringResource(berikutnya.labelRes)),
                            isLoading = isProses,
                            onClick = onMajukan,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // REQ-PRG-04: tombol Majukan tidak ditampilkan jika sudah Selesai
                        Text(
                            stringResource(R.string.progres_sudah_selesai),
                            color = warnaTahap(Tahap.SELESAI),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Data klien
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_klien), ikon = Icons.Outlined.Person) {
                BarisInfo(stringResource(R.string.pesanan_nama_klien), detail.namaKlien)
                BarisInfo(stringResource(R.string.pesanan_no_hp_klien), detail.noHpKlien)
                BarisInfo(
                    stringResource(R.string.pesanan_alamat_klien),
                    detail.alamatKlien?.takeIf { it.isNotBlank() } ?: stringResource(R.string.label_strip)
                )
            }
        }

        // Ukuran badan
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_ukuran), ikon = Icons.Outlined.Straighten) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbinUkuran(stringResource(R.string.pesanan_lingkar_dada), detail.lingkarDada, Modifier.weight(1f))
                    UbinUkuran(stringResource(R.string.pesanan_lingkar_pinggang), detail.lingkarPinggang, Modifier.weight(1f))
                    UbinUkuran(stringResource(R.string.pesanan_lingkar_pinggul), detail.lingkarPinggul, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UbinUkuran(stringResource(R.string.pesanan_panjang_lengan), detail.panjangLengan, Modifier.weight(1f))
                    UbinUkuran(stringResource(R.string.pesanan_panjang_baju), detail.panjangBaju, Modifier.weight(1f))
                    Box(Modifier.weight(1f))
                }
            }
        }

        // Data pesanan
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_pesanan), ikon = Icons.Outlined.ShoppingBag) {
                BarisInfo(stringResource(R.string.pesanan_kode), detail.kodePesanan)
                BarisInfo(stringResource(R.string.pesanan_desain), detail.namaDesain)
                BarisInfo(
                    stringResource(R.string.pesanan_bahan),
                    "${detail.namaBahan} (${detail.warnaBahan}), ${stringResource(R.string.format_meter, formatAngka(detail.jumlahBahan))}"
                )
                BarisInfo(stringResource(R.string.pesanan_staff_pj), detail.namaStaff)
                BarisInfo(stringResource(R.string.pesanan_tanggal_pesan), formatTanggal(detail.tanggalPesan))
                BarisInfo(stringResource(R.string.pesanan_tenggat), formatTanggal(detail.deadline))
                if (!detail.catatan.isNullOrBlank()) BarisInfo(stringResource(R.string.pesanan_catatan), detail.catatan)
            }
        }

        // Harga & pembayaran + invoice (invoice hanya untuk Staff dan Super Admin)
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_pembayaran), ikon = Icons.Outlined.Payments) {
                BarisInfo(stringResource(R.string.pesanan_harga_total), formatRupiah(detail.hargaTotal))
                BarisInfo(stringResource(R.string.pesanan_dp), formatRupiah(detail.dp))
                GarisPemisah()
                BarisInfo(stringResource(R.string.pesanan_sisa_bayar), formatRupiah(detail.sisaBayar), tebal = true)
                if (bisaKelola) {
                    if (detail.invoiceId != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(detail.nomorInvoice.orEmpty(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            BadgeStatusInvoice(StatusInvoice.dari(detail.statusInvoice))
                        }
                        OutlinedButton(
                            onClick = { onLihatInvoice(detail.invoiceId) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.invoice_detail)) }
                    } else {
                        // REQ-INV-01: tombol Buat Invoice di detail pesanan
                        OutlinedButton(
                            onClick = onBuatInvoice,
                            enabled = !isProses,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.invoice_buat)) }
                    }
                }
            }
        }

        // Foto referensi dari penyimpanan lokal (REQ-PSN-05)
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_foto_referensi), ikon = Icons.Outlined.Image) {
                if (detail.fotoReferensi.isNullOrBlank()) {
                    Text(stringResource(R.string.label_tidak_ada_foto), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    GambarLokal(
                        model = fotoReferensi,
                        contentDescription = stringResource(R.string.cd_foto_referensi),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.foto_preview_height)).clip(MaterialTheme.shapes.medium)
                    )
                }
            }
        }

        // REQ-PSN-02: riwayat ukuran badan dari semua pesanan dengan nomor HP yang sama
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_riwayat_ukuran), ikon = Icons.Outlined.History) {
                detail.riwayatUkuran.forEachIndexed { index, ukuran ->
                    if (index > 0) GarisPemisah()
                    Row {
                        Text(
                            ukuran.kodePesanan,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (ukuran.id == detail.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatTanggal(ukuran.tanggalPesan), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "Dada ${formatAngka(ukuran.lingkarDada)} · Pinggang ${formatAngka(ukuran.lingkarPinggang)} · " +
                            "Pinggul ${formatAngka(ukuran.lingkarPinggul)} · Lengan ${formatAngka(ukuran.panjangLengan)} · " +
                            "Baju ${formatAngka(ukuran.panjangBaju)} (cm)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // REQ-PRG-03: riwayat progres diurutkan berdasarkan waktu
        item {
            KartuSeksi(judul = stringResource(R.string.pesanan_seksi_riwayat_progres), ikon = Icons.Outlined.Timeline) {
                detail.riwayatProgres.forEachIndexed { index, riwayat ->
                    val tahapRiwayat = Tahap.dari(riwayat.tahap)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Titik warna tahap + garis penghubung ke catatan berikutnya
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.padding(top = 4.dp).size(10.dp).clip(CircleShape).background(warnaTahap(tahapRiwayat)))
                            if (index < detail.riwayatProgres.lastIndex) {
                                Box(Modifier.width(2.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(tahapRiwayat.labelRes), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${formatWaktu(riwayat.waktu)} · ${stringResource(R.string.format_oleh, riwayat.namaUser)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!riwayat.catatan.isNullOrBlank()) Text(riwayat.catatan, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Feedback pesanan (REQ-FDB-02): terbaru di atas
        item {
            KartuSeksi(
                judul = stringResource(R.string.feedback_judul),
                ikon = Icons.Outlined.Forum,
                aksi = if (bisaKelola) {
                    {
                        TextButton(onClick = onTambahFeedback) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(stringResource(R.string.feedback_tambah), modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                } else null
            ) {
                if (detail.feedback.isEmpty()) {
                    Text(stringResource(R.string.feedback_kosong), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                detail.feedback.forEachIndexed { index, feedback ->
                    if (index > 0) GarisPemisah()
                    IsiFeedback(
                        feedback = feedback,
                        tampilKodePesanan = false,
                        // REQ-FDB-03: Ubah hanya untuk penulis; REQ-FDB-04: Hapus untuk penulis / Super Admin
                        bisaUbah = bisaKelola && feedback.userId == sesi.userId,
                        bisaHapus = bisaKelola && (feedback.userId == sesi.userId || sesi.peran == Peran.SUPER_ADMIN),
                        onUbah = { onUbahFeedback(feedback) },
                        onHapus = { onHapusFeedback(feedback) }
                    )
                }
            }
        }
    }
}

// Ubin kecil berisi satu ukuran badan: nilai (cm) besar dan label di bawahnya
@Composable
private fun UbinUkuran(label: String, nilai: Double, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.format_cm, formatAngka(nilai)), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2)
    }
}

/*
 * Penanda lima tahap produksi (SRS 3.8): lingkaran bernomor dihubungkan
 * garis. Tahap yang sudah dilalui diberi centang dan warna khas tahapnya.
 */
@Composable
fun StepperTahap(tahap: Tahap, modifier: Modifier = Modifier) {
    val abu = MaterialTheme.colorScheme.outlineVariant
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Tahap.entries.forEach { item ->
            val sudah = item.ordinal <= tahap.ordinal
            val warna = if (sudah) warnaTahap(item) else abu
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
                    // Garis kiri & kanan lingkaran sebagai penghubung antar tahap
                    if (item.ordinal > 0) {
                        Box(Modifier.align(Alignment.CenterStart).fillMaxWidth(0.5f).height(2.dp).background(warna))
                    }
                    if (item.berikutnya != null) {
                        val warnaKanan = if (item.ordinal < tahap.ordinal) warnaTahap(item.berikutnya!!) else abu
                        Box(Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.5f).height(2.dp).background(warnaKanan))
                    }
                    Box(
                        modifier = Modifier.size(26.dp).clip(CircleShape).background(if (sudah) warna else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (sudah) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        } else {
                            Text("${item.ordinal + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(
                    stringResource(item.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = if (item == tahap) FontWeight.Bold else FontWeight.Normal,
                    color = if (item == tahap) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
