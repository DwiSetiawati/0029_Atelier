package com.example.atelier.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.atelier.R
import com.example.atelier.ui.theme.AtelierGradien

/*
 * Header (Top App Bar) yang dipakai SEMUA halaman (SRS 4.1): latar gradien
 * plum-rose, sudut bawah membulat, tombol kembali (opsional), judul &
 * subjudul putih, serta tombol aksi di kanan. Slot "konten" berada di dalam
 * header, dipakai untuk kolom pencarian (halaman daftar) atau ringkasan
 * (halaman detail), sehingga susunan setiap halaman selalu sama.
 */
@Composable
fun AppBarAtelier(
    judul: String,
    modifier: Modifier = Modifier,
    subjudul: String? = null,
    onKembali: (() -> Unit)? = null,
    aksi: @Composable RowScope.() -> Unit = {},
    konten: (@Composable ColumnScope.() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(AtelierGradien.header)
            .dekorasiLingkaran()
    ) {
        // Semua teks & ikon di dalam header berwarna putih
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Column(modifier = Modifier.statusBarsPadding().padding(bottom = if (konten != null) 16.dp else 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onKembali != null) {
                        IconButton(onClick = onKembali) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_kembali))
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        Text(judul, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (subjudul != null) {
                            Text(
                                subjudul,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, content = aksi)
                }
                if (konten != null) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp), content = konten)
                }
            }
        }
    }
}

/*
 * Ornamen halus di belakang header: satu lingkaran besar transparan di
 * kanan atas dan satu di kiri bawah (seperti motif kancing butik).
 */
fun Modifier.dekorasiLingkaran(warna: Color = Color.White): Modifier = drawBehind {
    drawCircle(warna.copy(alpha = 0.07f), radius = size.height * 0.85f, center = Offset(size.width * 0.95f, -size.height * 0.2f))
    drawCircle(warna.copy(alpha = 0.05f), radius = size.height * 0.45f, center = Offset(size.width * 0.05f, size.height * 1.05f))
}

/*
 * Menaikkan komponen sejauh "jarak" sehingga menumpuk di atas bagian bawah
 * header (dipakai untuk kartu hero Beranda & avatar Profil), sekaligus
 * mengurangi tinggi yang dilaporkan agar tidak meninggalkan ruang kosong.
 */
fun Modifier.tumpukKeAtas(jarak: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val geser = jarak.roundToPx()
    layout(placeable.width, (placeable.height - geser).coerceAtLeast(0)) {
        placeable.place(0, -geser)
    }
}
