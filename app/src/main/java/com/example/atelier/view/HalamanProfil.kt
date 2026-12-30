package com.example.atelier.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import com.example.atelier.view.komponen.tumpukKeAtas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.modeldata.DataUser
import com.example.atelier.modeldata.Peran
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiProfil
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.BadgeStatus
import com.example.atelier.view.komponen.BarisInfo
import com.example.atelier.view.komponen.DialogKonfirmasi
import com.example.atelier.view.komponen.KartuSeksi
import com.example.atelier.view.komponen.KotakError
import com.example.atelier.view.komponen.TampilanMemuat
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.ProfilViewModel
import com.example.atelier.viewmodel.StatusMuat

/*
 * UC-03 Melihat Profil: nama, email, peran, dan tombol Logout yang selalu
 * didahului dialog konfirmasi (REQ-PRF-01, REQ-PRF-02). Avatar besar
 * menumpuk di bagian bawah header gradien.
 */
@Composable
fun HalamanProfil(
    sesi: Sesi,
    canNavigateBack: Boolean,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
        val modifierIsi = Modifier.padding(innerPadding).fillMaxSize()
        when (val status = viewModel.status) {
            is StatusMuat.Memuat -> Column(modifierIsi) {
                HeaderProfil(canNavigateBack, navigateBack)
                TampilanMemuat()
            }
            // Saat server gagal, data dari sesi tetap ditampilkan agar Logout tetap bisa dilakukan
            is StatusMuat.Gagal -> IsiProfil(
                canNavigateBack = canNavigateBack,
                navigateBack = navigateBack,
                user = DataUser(sesi.userId, sesi.nama, sesi.email, sesi.peran.name),
                isLogout = viewModel.isLogout,
                onLogout = { tampilDialogLogout = true },
                pesanGagal = status.pesan,
                modifier = modifierIsi
            )
            is StatusMuat.Sukses -> IsiProfil(
                canNavigateBack = canNavigateBack,
                navigateBack = navigateBack,
                user = status.data,
                isLogout = viewModel.isLogout,
                onLogout = { tampilDialogLogout = true },
                modifier = modifierIsi
            )
        }
    }

    // REQ-PRF-02: logout selalu didahului dialog konfirmasi; batal -> tetap di Profil
    if (tampilDialogLogout) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_logout_judul),
            pesan = stringResource(R.string.dialog_logout_pesan),
            teksKonfirmasi = stringResource(R.string.profil_logout),
            berbahaya = true,
            ikon = Icons.AutoMirrored.Outlined.Logout,
            onKonfirmasi = {
                tampilDialogLogout = false
                viewModel.logout()
            },
            onBatal = { tampilDialogLogout = false }
        )
    }
}

// Header gradien halaman Profil; bagian bawahnya diberi ruang untuk avatar yang menumpuk
@Composable
private fun HeaderProfil(canNavigateBack: Boolean, navigateBack: () -> Unit) {
    AppBarAtelier(
        judul = stringResource(DestinasiProfil.titleRes),
        subjudul = stringResource(R.string.profil_subjudul),
        onKembali = if (canNavigateBack) navigateBack else null
    ) {
        Spacer(Modifier.height(48.dp))
    }
}

// Isi profil: header, avatar besar menumpuk di header, nama, badge peran, kartu info, dan tombol Logout
@Composable
private fun IsiProfil(
    canNavigateBack: Boolean,
    navigateBack: () -> Unit,
    user: DataUser,
    isLogout: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    pesanGagal: String? = null
) {
    val peran = Peran.dari(user.role)
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        HeaderProfil(canNavigateBack, navigateBack)
        Column(
            modifier = Modifier.fillMaxWidth().tumpukKeAtas(44.dp).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        AvatarInisial(
            nama = user.nama,
            ukuran = 96,
            modifier = Modifier.border(4.dp, MaterialTheme.colorScheme.background, CircleShape)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(user.nama, style = MaterialTheme.typography.headlineSmall)
            if (peran != null) BadgeStatus(stringResource(peran.labelRes), MaterialTheme.colorScheme.primary)
        }
        if (pesanGagal != null) KotakError(pesanGagal)

        KartuSeksi(judul = stringResource(R.string.profil_judul), ikon = Icons.Outlined.Person) {
            BarisInfo(stringResource(R.string.profil_nama), user.nama, ikon = Icons.Outlined.Person)
            BarisInfo(stringResource(R.string.profil_email), user.email, ikon = Icons.Outlined.Email)
            BarisInfo(stringResource(R.string.profil_peran), peran?.let { stringResource(it.labelRes) } ?: user.role, ikon = Icons.Outlined.Badge)
        }

        // REQ-PRF-02: tombol Logout hanya tersedia di halaman Profil
        OutlinedButton(
            onClick = onLogout,
            enabled = !isLogout,
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.button_height))
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
            Text(stringResource(R.string.profil_logout), modifier = Modifier.padding(start = 8.dp))
        }
        }
    }
}
