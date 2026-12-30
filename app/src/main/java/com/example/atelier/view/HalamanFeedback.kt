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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataFeedback
import com.example.atelier.modeldata.JenisFeedback
import com.example.atelier.modeldata.Peran
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiFeedback
import com.example.atelier.utilitas.formatWaktu
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.BadgeJenisFeedback
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.FieldDropdown
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.KartuPolos
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.viewmodel.FeedbackFormViewModel
import com.example.atelier.viewmodel.FeedbackViewModel
import com.example.atelier.viewmodel.MAKS_ISI_FEEDBACK
import com.example.atelier.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

/*
 * Menu Feedback (Staff & Super Admin): daftar feedback terbaru di atas dengan
 * pencarian kode pesanan / isi dan filter jenis (REQ-FDB-02, REQ-FDB-05).
 * Feedback baru ditambahkan dari detail pesanan (UC-08 langkah 1).
 */
@Composable
fun HalamanFeedback(
    sesi: Sesi,
    navigateBack: () -> Unit,
    navigateToPesanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedbackViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: FeedbackFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    var feedbackDihapus by remember { mutableStateOf<DataFeedback?>(null) }
    val pesanDiperbarui = stringResource(R.string.feedback_msg_diperbarui)
    val pesanDihapus = stringResource(R.string.msg_data_dihapus)

    LaunchedEffect(Unit) { viewModel.muatFeedback() }
    // Tampilkan pesan dari ViewModel (mis. "Gagal: bukan penulis feedback")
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
                judul = stringResource(DestinasiFeedback.titleRes),
                onKembali = navigateBack
            ) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.feedback_cari_hint)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            BarisFilter(
                opsi = JenisFeedback.entries,
                terpilih = viewModel.filterJenis,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterJenis
            )
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterJenis != null,
                onCobaLagi = { viewModel.muatFeedback() },
                pesanKosong = stringResource(R.string.feedback_kosong)
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { feedback ->
                        // Ketuk kartu untuk membuka detail pesanan terkait
                        KartuPolos(onClick = { navigateToPesanan(feedback.pesananId) }) {
                            IsiFeedback(
                                modifier = Modifier.padding(16.dp),
                                feedback = feedback,
                                tampilKodePesanan = true,
                                bisaUbah = feedback.userId == sesi.userId,
                                bisaHapus = feedback.userId == sesi.userId || sesi.peran == Peran.SUPER_ADMIN,
                                onUbah = {
                                    formViewModel.mulaiUbah(feedback)
                                    tampilForm = true
                                },
                                onHapus = { feedbackDihapus = feedback }
                            )
                        }
                    }
                }
            }
        }
    }

    // Form ubah feedback
    if (tampilForm) {
        FormFeedbackSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatFeedback()
                        viewModel.tampilkanPesan(pesanDiperbarui)
                    }
                }
            }
        )
    }

    // Konfirmasi hapus feedback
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
 * Isi satu feedback: avatar & nama penulis, waktu, badge jenis, kode pesanan,
 * lalu isi feedback di dalam gelembung. Tombol Ubah hanya tampil untuk penulisnya (REQ-FDB-03);
 * tombol Hapus untuk penulis atau Super Admin (REQ-FDB-04).
 */
@Composable
fun IsiFeedback(
    feedback: DataFeedback,
    tampilKodePesanan: Boolean,
    bisaUbah: Boolean,
    bisaHapus: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarInisial(nama = feedback.namaUser, ukuran = 36)
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                Text(feedback.namaUser, style = MaterialTheme.typography.titleSmall)
                Text(formatWaktu(feedback.waktu), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (bisaUbah) {
                IconButton(onClick = onUbah) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_ubah), modifier = Modifier.size(20.dp))
                }
            }
            if (bisaHapus) {
                IconButton(onClick = onHapus) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus), modifier = Modifier.size(20.dp))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JenisFeedback.dari(feedback.jenis)?.let { BadgeJenisFeedback(it) }
            if (tampilKodePesanan) {
                Text(
                    feedback.kodePesanan + (feedback.namaKlien?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Isi feedback di dalam gelembung percakapan
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
        ) {
            Text(feedback.isi, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

// Form tambah / ubah feedback dalam bottom sheet (REQ-FDB-01)
@Composable
fun FormFeedbackSheet(
    viewModel: FeedbackFormViewModel,
    onTutup: () -> Unit,
    onSimpan: () -> Unit
) {
    val state = viewModel.uiState
    SheetForm(
        judul = stringResource(if (state.isModeUbah) R.string.feedback_form_ubah else R.string.feedback_form_tambah),
        isLoading = state.isLoading,
        pesanError = state.pesanError,
        onSimpan = onSimpan,
        onTutup = onTutup
    ) {
        Text(
            "${stringResource(R.string.invoice_kode_pesanan)}: ${state.kodePesanan}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FieldDropdown(
            label = stringResource(R.string.feedback_jenis),
            opsi = JenisFeedback.entries,
            terpilih = state.jenis,
            teksOpsi = { stringResource(it.labelRes) },
            onPilih = viewModel::updateJenis,
            error = state.errorJenis
        )
        // Penghitung karakter x/500 di bawah field isi
        FieldTeks(
            nilai = state.isi,
            onNilaiBerubah = viewModel::updateIsi,
            label = stringResource(R.string.feedback_isi),
            error = state.errorIsi,
            singleLine = false,
            minLines = 4,
            supportingText = stringResource(R.string.feedback_counter, state.isi.trim().length)
                .takeIf { state.isi.length <= MAKS_ISI_FEEDBACK }
        )
    }
}
