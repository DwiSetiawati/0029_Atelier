package com.example.atelier.view.komponen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.atelier.R
import com.example.atelier.viewmodel.StatusMuat

/*
 * Tampilan memuat, kosong, dan gagal (dengan tombol Coba Lagi) yang dipakai
 * pada setiap daftar data (SRS 4.1, SRS 4.4).
 */

// Indikator memuat di tengah layar
@Composable
fun TampilanMemuat(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

// Tampilan saat data masih kosong ("Belum ada data")
@Composable
fun TampilanKosong(pesan: String, modifier: Modifier = Modifier, ikon: ImageVector = Icons.Outlined.Inbox) {
    PesanTengah(ikon = ikon, judul = pesan, modifier = modifier)
}

// Tampilan saat hasil pencarian / filter kosong ("Data tidak ditemukan")
@Composable
fun TampilanTidakDitemukan(modifier: Modifier = Modifier) {
    PesanTengah(ikon = Icons.Outlined.SearchOff, judul = stringResource(R.string.state_data_tidak_ditemukan), modifier = modifier)
}

// Tampilan saat koneksi / server gagal, dengan tombol Coba Lagi (SRS 4.4)
@Composable
fun TampilanGagal(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    PesanTengah(
        ikon = Icons.Outlined.CloudOff,
        judul = stringResource(R.string.state_gagal_memuat),
        keterangan = pesan,
        modifier = modifier
    ) {
        Button(onClick = onCobaLagi, shape = CircleShape) { Text(stringResource(R.string.action_coba_lagi)) }
    }
}

// Susunan pesan di tengah: ikon dalam lingkaran, judul, keterangan, dan aksi opsional
@Composable
private fun PesanTengah(
    ikon: ImageVector,
    judul: String,
    modifier: Modifier = Modifier,
    keterangan: String? = null,
    aksi: (@Composable () -> Unit)? = null
) {
    Box(modifier = modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Ikon di dalam lingkaran lembut yang dikelilingi cincin tipis
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            }
            Text(judul, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (keterangan != null) {
                Text(
                    keterangan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            aksi?.invoke()
        }
    }
}

/*
 * Menampilkan konten daftar sesuai StatusMuat: skeleton saat memuat, gagal (Coba Lagi),
 * kosong ("Belum ada data" / "Data tidak ditemukan" saat mencari), atau isi.
 */
@Composable
fun <T> KontenDaftar(
    status: StatusMuat<List<T>>,
    sedangMencari: Boolean,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
    pesanKosong: String = stringResource(R.string.state_data_kosong),
    konten: @Composable (List<T>) -> Unit
) {
    when (status) {
        is StatusMuat.Memuat -> SkeletonDaftar(modifier)
        is StatusMuat.Gagal -> TampilanGagal(status.pesan, onCobaLagi, modifier)
        is StatusMuat.Sukses -> when {
            status.data.isNotEmpty() -> konten(status.data)
            sedangMencari -> TampilanTidakDitemukan(modifier)
            else -> TampilanKosong(pesanKosong, modifier)
        }
    }
}

/*
 * Kerangka (skeleton) daftar dengan efek kilau bergerak, ditampilkan saat
 * daftar sedang dimuat agar pengguna melihat bentuk konten yang akan muncul.
 */
@Composable
fun SkeletonDaftar(modifier: Modifier = Modifier, jumlah: Int = 5) {
    val transisi = rememberInfiniteTransition(label = "kilau")
    val geser by transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1300, easing = LinearEasing)),
        label = "geserKilau"
    )
    val dasar = MaterialTheme.colorScheme.surfaceVariant
    val kilau = Brush.linearGradient(
        colors = listOf(dasar.copy(alpha = 0.9f), dasar.copy(alpha = 0.35f), dasar.copy(alpha = 0.9f)),
        start = Offset(geser - 400f, 0f),
        end = Offset(geser, 0f)
    )
    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(jumlah) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(kilau))
                Column(Modifier.padding(start = 14.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth(0.35f).height(10.dp).clip(CircleShape).background(kilau))
                    Box(Modifier.fillMaxWidth(0.75f).height(14.dp).clip(CircleShape).background(kilau))
                    Box(Modifier.fillMaxWidth(0.55f).height(10.dp).clip(CircleShape).background(kilau))
                }
            }
        }
    }
}
