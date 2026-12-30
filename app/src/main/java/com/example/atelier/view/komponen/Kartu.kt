package com.example.atelier.view.komponen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.atelier.ui.theme.AtelierGradien

/*
 * Kartu dasar aplikasi: putih, sudut 20dp, bayangan lembut. Semua kartu
 * (item daftar, seksi detail, statistik) memakai gaya ini agar seragam.
 */
@Composable
fun KartuPolos(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    konten: @Composable ColumnScope.() -> Unit
) {
    val warna = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    val bayangan = CardDefaults.cardElevation(defaultElevation = 1.5.dp, pressedElevation = 4.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = warna, elevation = bayangan, content = konten)
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = warna, elevation = bayangan, content = konten)
    }
}

// Ikon di dalam kotak membulat berwarna lembut (penanda seksi, statistik, item daftar)
@Composable
fun IkonBulat(ikon: ImageVector, warna: Color, modifier: Modifier = Modifier, ukuran: Int = 40) {
    Box(
        modifier = modifier
            .size(ukuran.dp)
            .clip(RoundedCornerShape((ukuran * 0.32f).dp))
            .background(warna.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, contentDescription = null, tint = warna, modifier = Modifier.size((ukuran * 0.55f).dp))
    }
}

/*
 * Kartu bagian (seksi) pada halaman detail: ikon + judul di atas, lalu isi.
 * Slot "aksi" untuk tombol kecil di kanan judul (mis. Tambah Feedback).
 */
@Composable
fun KartuSeksi(
    judul: String,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aksi: (@Composable RowScope.() -> Unit)? = null,
    konten: @Composable ColumnScope.() -> Unit
) {
    KartuPolos(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (ikon != null) {
                    IkonBulat(ikon, MaterialTheme.colorScheme.primary, ukuran = 34)
                    Box(Modifier.size(12.dp))
                }
                Text(judul, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                aksi?.invoke(this)
            }
            konten()
        }
    }
}

// Satu baris label (kiri, abu-abu) dan nilai (kanan) pada detail data
@Composable
fun BarisInfo(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier,
    tebal: Boolean = false,
    ikon: ImageVector? = null,
    warnaNilai: Color = Color.Unspecified
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (ikon != null) {
            Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
            Box(Modifier.size(10.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.45f))
        Text(
            nilai,
            style = if (tebal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (tebal) FontWeight.Bold else FontWeight.Medium,
            color = warnaNilai,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}

// Garis pemisah tipis antar baris
@Composable
fun GarisPemisah(modifier: Modifier = Modifier) =
    HorizontalDivider(modifier = modifier, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

// Garis putus-putus ala struk belanja (dipakai pada tampilan invoice)
@Composable
fun GarisPutus(modifier: Modifier = Modifier) {
    val warna = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
        drawLine(warna, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
    }
}

// Judul bagian di luar kartu dengan garis aksen gradien di kirinya
@Composable
fun JudulSeksi(teks: String, modifier: Modifier = Modifier, aksi: (@Composable () -> Unit)? = null) {
    Row(modifier = modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).clip(CircleShape).background(AtelierGradien.emas))
        Text(teks, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp).weight(1f))
        aksi?.invoke()
    }
}

// Avatar huruf awal nama di lingkaran bergradien; warnanya dipilih dari nama
@Composable
fun AvatarInisial(nama: String, modifier: Modifier = Modifier, ukuran: Int = 44) {
    val warna = AtelierGradien.avatar[Math.floorMod(nama.hashCode(), AtelierGradien.avatar.size)]
    val inisial = nama.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
    Box(
        modifier = modifier.size(ukuran.dp).clip(CircleShape).background(Brush.linearGradient(warna)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            inisial,
            color = Color.White,
            style = if (ukuran >= 64) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// Kartu statistik (REQ-DASH-01..03): ikon berwarna, nilai besar, dan label
@Composable
fun KartuStatistik(
    judul: String,
    nilai: String,
    ikon: ImageVector,
    modifier: Modifier = Modifier,
    warna: Color = MaterialTheme.colorScheme.primary
) {
    KartuPolos(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IkonBulat(ikon, warna)
            Text(nilai, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(judul, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

/*
 * Kartu unggulan (hero) berlatar gradien dengan teks putih, untuk SATU angka
 * terpenting di sebuah halaman (mis. pendapatan bulan ini).
 */
@Composable
fun KartuHero(
    judul: String,
    nilai: String,
    ikon: ImageVector,
    modifier: Modifier = Modifier,
    latar: Brush = AtelierGradien.emas,
    keterangan: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(latar)
            .dekorasiLingkaran()
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IkonBulat(ikon, Color.White, ukuran = 36)
                Text(judul, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.padding(start = 10.dp))
            }
            Text(nilai, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            if (keterangan != null) {
                Text(keterangan, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

/*
 * Pola item daftar yang dipakai di SEMUA halaman daftar agar terstruktur:
 * [leading]  label kecil berwarna (overline)    [trailing]
 *            judul
 *            subjudul
 *            [bawah: badge / info tambahan]
 */
@Composable
fun ItemDaftar(
    judul: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    subjudul: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    bawah: (@Composable () -> Unit)? = null
) {
    KartuPolos(modifier = modifier, onClick = onClick) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) {
                leading()
                Box(Modifier.size(14.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (overline != null) {
                    Text(overline, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text(judul, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subjudul != null) {
                    Text(subjudul, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (bawah != null) {
                    Box(Modifier.padding(top = 6.dp)) { bawah() }
                }
            }
            if (trailing != null) {
                Box(Modifier.size(12.dp))
                trailing()
            }
        }
    }
}
