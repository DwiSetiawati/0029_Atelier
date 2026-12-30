package com.example.atelier.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atelier.R
import com.example.atelier.ui.theme.AtelierGradien
import com.example.atelier.view.komponen.FieldTeks
import com.example.atelier.view.komponen.KotakError
import com.example.atelier.view.komponen.TombolProses
import com.example.atelier.view.komponen.dekorasiLingkaran
import com.example.atelier.viewmodel.LoginViewModel
import com.example.atelier.viewmodel.PenyediaViewModel

/*
 * UC-01 Login (SRS 3.1): bagian atas gradien berisi logo dan nama aplikasi,
 * lalu kartu putih berisi field email, password, dan satu tombol Masuk.
 * Tidak ada halaman registrasi publik karena akun didaftarkan Super Admin.
 */
@Composable
fun HalamanLogin(
    onLoginBerhasil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    var tampilPassword by rememberSaveable { mutableStateOf(false) }
    var tampilKartu by rememberSaveable { mutableStateOf(false) }

    // Memicu animasi kartu sekali saat halaman dibuka
    LaunchedEffect(Unit) { tampilKartu = true }
    // Pindah ke Beranda setelah login berhasil (REQ-AUTH-03)
    LaunchedEffect(uiState.isSuccess) { if (uiState.isSuccess) onLoginBerhasil() }

    Box(modifier = modifier.fillMaxSize()) {
        // Latar gradien setengah layar bagian atas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(AtelierGradien.header)
                .dekorasiLingkaran()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            LogoAtelier(terang = true)
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall, color = Color.White)
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))

            // Kartu form login yang muncul dengan animasi geser dari bawah
            AnimatedVisibility(visible = tampilKartu, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })) {
                Card(
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_md))
                    ) {
                        Text(stringResource(R.string.login_judul), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.login_subjudul), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        // REQ-AUTH-02: pesan kesalahan tampil di bawah field
                        FieldTeks(
                            nilai = uiState.email,
                            onNilaiBerubah = viewModel::updateEmail,
                            label = stringResource(R.string.login_email),
                            error = uiState.errorEmail,
                            keyboardType = KeyboardType.Email,
                            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) }
                        )
                        FieldTeks(
                            nilai = uiState.password,
                            onNilaiBerubah = viewModel::updatePassword,
                            label = stringResource(R.string.login_password),
                            error = uiState.errorPassword,
                            keyboardType = KeyboardType.Password,
                            visualTransformation = if (tampilPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                // Tombol mata untuk menampilkan / menyembunyikan password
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
                        // Pesan dari server, contoh "Email atau password salah"
                        if (uiState.pesanError != null) KotakError(uiState.pesanError)
                        TombolProses(
                            teks = stringResource(R.string.login_masuk),
                            isLoading = uiState.isLoading,
                            onClick = viewModel::login,
                            ikon = Icons.AutoMirrored.Outlined.Login,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(Modifier.navigationBarsPadding().height(24.dp))
        }
    }
}

/*
 * Logo aplikasi: ikon busana di dalam lingkaran. "terang" = true dipakai
 * di atas latar gradien (lingkaran putih transparan + cincin putih).
 */
@Composable
fun LogoAtelier(modifier: Modifier = Modifier, terang: Boolean = false) {
    Box(
        modifier = modifier
            .size(dimensionResource(R.dimen.logo_size))
            .border(2.dp, Color.White.copy(alpha = if (terang) 0.5f else 0f), CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(if (terang) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Checkroom, contentDescription = stringResource(R.string.cd_logo), tint = Color.White, modifier = Modifier.size(44.dp))
    }
}
