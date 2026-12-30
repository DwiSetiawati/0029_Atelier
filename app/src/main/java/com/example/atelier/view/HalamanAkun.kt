package com.example.atelier.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.Peran
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiAkun
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.BadgeStatus
import com.example.atelier.view.komponen.BarisFilter
import com.example.atelier.view.komponen.DialogHapus
import com.example.atelier.view.komponen.FieldDropdown
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.KolomCari
import com.example.atelier.view.komponen.KontenDaftar
import com.example.atelier.view.komponen.SheetForm
import com.example.atelier.viewmodel.AkunFormViewModel
import com.example.atelier.viewmodel.AkunViewModel
import com.example.atelier.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

/*
 * UC-12 Mengelola Akun (Registrasi) - hanya Super Admin (REQ-AKN-06):
 * registrasi, daftar, ubah, hapus, dan cari akun dengan filter peran.
 * Ketuk kartu akun untuk mengubah; tombol tempat sampah untuk menghapus.
 */
@Composable
fun HalamanAkun(
    sesi: Sesi,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AkunViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: AkunFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilForm by rememberSaveable { mutableStateOf(false) }
    var akunDihapus by remember { mutableStateOf<DataUser?>(null) }
    val pesanTerdaftar = stringResource(R.string.akun_msg_terdaftar)
    val pesanTersimpan = stringResource(R.string.msg_data_tersimpan)
    val pesanDihapus = stringResource(R.string.msg_data_dihapus)
    val pesanGagalHapus = stringResource(R.string.akun_error_hapus)

    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSelesai()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppBarAtelier(judul = stringResource(DestinasiAkun.titleRes), onKembali = navigateBack) {
                KolomCari(
                    nilai = viewModel.kataKunci,
                    onNilaiBerubah = viewModel::updateKataKunci,
                    hint = stringResource(R.string.akun_cari_hint)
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
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text(stringResource(R.string.akun_tambah)) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            // Filter peran (?role=)
            BarisFilter(
                opsi = Peran.entries,
                terpilih = viewModel.filterPeran,
                label = { stringResource(it.labelRes) },
                onPilih = viewModel::updateFilterPeran
            )
            KontenDaftar(
                status = viewModel.status,
                sedangMencari = viewModel.kataKunci.isNotBlank() || viewModel.filterPeran != null,
                onCobaLagi = { viewModel.muatAkun() }
            ) { daftar ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.id }) { user ->
                        val akunSendiri = user.id == sesi.userId
                        ItemAkun(
                            user = user,
                            akunSendiri = akunSendiri,
                            onUbah = {
                                formViewModel.mulaiUbah(user, akunSendiri)
                                tampilForm = true
                            },
                            onHapus = {
                                // REQ-AKN-04: akun sendiri tidak dapat dihapus
                                if (akunSendiri) viewModel.tampilkanPesan(pesanGagalHapus) else akunDihapus = user
                            }
                        )
                    }
                }
            }
        }
    }

    // Form registrasi / ubah akun
    if (tampilForm) {
        FormAkunSheet(
            viewModel = formViewModel,
            onTutup = { tampilForm = false },
            onSimpan = {
                scope.launch {
                    val modeUbah = formViewModel.uiState.isModeUbah
                    if (formViewModel.simpan()) {
                        tampilForm = false
                        viewModel.muatAkun()
                        viewModel.tampilkanPesan(if (modeUbah) pesanTersimpan else pesanTerdaftar)
                    }
                }
            }
        )
    }

    // Konfirmasi hapus akun
    akunDihapus?.let { user ->
        DialogHapus(
            onBatal = { akunDihapus = null },
            onKonfirmasi = {
                akunDihapus = null
                scope.launch { if (viewModel.hapusAkun(user)) viewModel.tampilkanPesan(pesanDihapus) }
            }
        )
    }
}

/*
 * REQ-AKN-02: item akun berisi avatar, nama (ditandai "(Anda)" untuk akun
 * sendiri), email, badge peran, dan tombol hapus.
 */
@Composable
private fun ItemAkun(user: DataUser, akunSendiri: Boolean, onUbah: () -> Unit, onHapus: () -> Unit) {
    ItemDaftar(
        judul = user.nama + if (akunSendiri) " ${stringResource(R.string.akun_anda)}" else "",
        subjudul = user.email,
        onClick = onUbah,
        leading = { AvatarInisial(nama = user.nama) },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Warna badge berbeda untuk setiap peran
                Peran.dari(user.role)?.let { peran ->
                    val warna = when (peran) {
                        Peran.SUPER_ADMIN -> MaterialTheme.colorScheme.primary
                        Peran.STAFF -> MaterialTheme.colorScheme.secondary
                        Peran.DESAINER -> MaterialTheme.colorScheme.tertiary
                    }
                    BadgeStatus(stringResource(peran.labelRes), warna)
                }
                IconButton(onClick = onHapus) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_hapus), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    )
}

/*
 * REQ-AKN-01 & REQ-AKN-03: form registrasi / ubah akun dalam bottom sheet.
 * Saat mengubah akun sendiri, dropdown peran dinonaktifkan.
 */
@Composable
private fun FormAkunSheet(
    viewModel: AkunFormViewModel,
    onTutup: () -> Unit,
    onSimpan: () -> Unit
) {
    val state = viewModel.uiState
    var tampilPassword by rememberSaveable { mutableStateOf(false) }
    SheetForm(
        judul = stringResource(if (state.isModeUbah) R.string.akun_form_ubah else R.string.akun_form_tambah),
        isLoading = state.isLoading,
        pesanError = state.pesanError,
        onSimpan = onSimpan,
        onTutup = onTutup
    ) {
        FieldTeks(
            nilai = state.nama,
            onNilaiBerubah = viewModel::updateNama,
            label = stringResource(R.string.akun_nama),
            error = state.errorNama
        )
        FieldTeks(
            nilai = state.email,
            onNilaiBerubah = viewModel::updateEmail,
            label = stringResource(R.string.akun_email),
            error = state.errorEmail,
            keyboardType = KeyboardType.Email
        )
        FieldTeks(
            nilai = state.password,
            onNilaiBerubah = viewModel::updatePassword,
            label = stringResource(if (state.isModeUbah) R.string.akun_password_baru else R.string.akun_password),
            error = state.errorPassword,
            supportingText = if (state.isModeUbah) stringResource(R.string.akun_password_hint_ubah) else stringResource(R.string.akun_error_password_min),
            keyboardType = KeyboardType.Password,
            visualTransformation = if (tampilPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { tampilPassword = !tampilPassword }) {
                    Icon(
                        if (tampilPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(
                            if (tampilPassword) R.string.login_sembunyikan_password else R.string.login_tampilkan_password
                        )
                    )
                }
            }
        )
        FieldDropdown(
            label = stringResource(R.string.akun_peran),
            opsi = Peran.entries,
            terpilih = state.peran,
            teksOpsi = { stringResource(it.labelRes) },
            onPilih = viewModel::updatePeran,
            error = state.errorPeran,
            enabled = !state.isAkunSendiri,
            // REQ-AKN-03: peran akun sendiri tidak dapat diubah
            supportingText = if (state.isAkunSendiri) stringResource(R.string.akun_error_peran_sendiri) else null
        )
    }
}
