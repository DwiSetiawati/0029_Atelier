package com.example.atelier.view.komponen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.atelier.ui.theme.AtelierPrimary
import com.example.atelier.ui.theme.AtelierRose

/*
 * Grafik sederhana yang digambar langsung dengan Canvas Compose (tanpa
 * library tambahan): diagram donat dan grafik batang beranimasi.
 */

// Satu potongan data diagram donat: warna dan nilainya
data class PotonganDonut(val warna: Color, val nilai: Float)

/*
 * Diagram donat beranimasi. Setiap potongan digambar sebagai busur yang
 * panjangnya sebanding dengan nilainya; busur "tumbuh" saat pertama tampil.
 * Slot "tengah" berisi teks di tengah donat (mis. total pesanan).
 */
@Composable
fun DiagramDonut(
    data: List<PotonganDonut>,
    modifier: Modifier = Modifier,
    ukuran: Dp = 130.dp,
    tebal: Dp = 18.dp,
    tengah: @Composable () -> Unit = {}
) {
    val progres = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progres.snapTo(0f)
        progres.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    val warnaKosong = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier = modifier.size(ukuran), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(ukuran)) {
            val stroke = tebal.toPx()
            val sisi = size.minDimension - stroke
            val kiriAtas = Offset((size.width - sisi) / 2, (size.height - sisi) / 2)
            val ukuranBusur = Size(sisi, sisi)
            val total = data.sumOf { it.nilai.toDouble() }.toFloat()
            // Lingkaran dasar abu-abu
            drawArc(warnaKosong, 0f, 360f, false, kiriAtas, ukuranBusur, style = Stroke(stroke))
            if (total > 0f) {
                var sudutAwal = -90f
                data.forEach { potongan ->
                    val sapuan = 360f * (potongan.nilai / total) * progres.value
                    if (sapuan > 0f) drawArc(potongan.warna, sudutAwal, sapuan, false, kiriAtas, ukuranBusur, style = Stroke(stroke))
                    sudutAwal += sapuan
                }
            }
        }
        tengah()
    }
}

// Legenda grafik: titik warna + label + nilai
@Composable
fun BarisLegenda(warna: Color, label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(warna))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(start = 8.dp))
        Text(nilai, style = MaterialTheme.typography.titleSmall)
    }
}

/*
 * Grafik batang vertikal beranimasi, contoh: pendapatan per tanggal dalam
 * satu bulan. Nilai tertinggi menjadi batang penuh; batang lain sebanding.
 */
@Composable
fun GrafikBatang(nilai: List<Float>, modifier: Modifier = Modifier, tinggi: Dp = 130.dp) {
    val progres = remember { Animatable(0f) }
    LaunchedEffect(nilai) {
        progres.snapTo(0f)
        progres.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
    }
    val warnaDasar = MaterialTheme.colorScheme.surfaceVariant
    val kuas = Brush.verticalGradient(listOf(AtelierRose, AtelierPrimary))
    Canvas(modifier = modifier.fillMaxWidth().height(tinggi)) {
        if (nilai.isEmpty()) return@Canvas
        val maks = (nilai.maxOrNull() ?: 0f).coerceAtLeast(1f)
        val lebarSlot = size.width / nilai.size
        val lebarBatang = (lebarSlot * 0.6f).coerceAtLeast(2f)
        val radius = CornerRadius(lebarBatang / 2, lebarBatang / 2)
        val garis = 3.dp.toPx()
        nilai.forEachIndexed { index, v ->
            val x = index * lebarSlot + (lebarSlot - lebarBatang) / 2
            drawRoundRect(warnaDasar, Offset(x, size.height - garis), Size(lebarBatang, garis), radius)
            if (v > 0f) {
                val h = (size.height * (v / maks) * progres.value).coerceAtLeast(garis)
                drawRoundRect(kuas, Offset(x, size.height - h), Size(lebarBatang, h), radius)
            }
        }
    }
}
