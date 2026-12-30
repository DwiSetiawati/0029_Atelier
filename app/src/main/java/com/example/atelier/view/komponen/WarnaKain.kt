package com.example.atelier.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * Mengubah nama warna kain berbahasa Indonesia (field bahan.warna, contoh
 * "Biru Navy", "Putih Gading", "Dusty Pink") menjadi warna nyata agar
 * daftar bahan menampilkan contoh warna (swatch). Kata kunci dicocokkan
 * dari yang paling spesifik; jika tidak dikenal, warna dipilih dari nama.
 */
private val kamusWarna: List<Pair<String, Color>> = listOf(
    "dusty pink" to Color(0xFFD8A7A7),
    "merah muda" to Color(0xFFF4A6C0),
    "biru navy" to Color(0xFF1F2E55),
    "navy" to Color(0xFF1F2E55),
    "dongker" to Color(0xFF1F2E55),
    "putih gading" to Color(0xFFF3EAD3),
    "gading" to Color(0xFFF3EAD3),
    "broken white" to Color(0xFFF2EFE6),
    "maroon" to Color(0xFF7B1E2B),
    "marun" to Color(0xFF7B1E2B),
    "burgundy" to Color(0xFF6D1A36),
    "merah" to Color(0xFFC62828),
    "pink" to Color(0xFFF48FB1),
    "salem" to Color(0xFFF4A492),
    "peach" to Color(0xFFFFCBA4),
    "oranye" to Color(0xFFEF6C00),
    "orange" to Color(0xFFEF6C00),
    "kuning" to Color(0xFFFBC02D),
    "emas" to Color(0xFFC9A227),
    "gold" to Color(0xFFC9A227),
    "krem" to Color(0xFFEADBC0),
    "cream" to Color(0xFFEADBC0),
    "beige" to Color(0xFFD9C3A0),
    "nude" to Color(0xFFD7B49E),
    "mocca" to Color(0xFF8B6B4F),
    "coklat" to Color(0xFF6D4C41),
    "cokelat" to Color(0xFF6D4C41),
    "sage" to Color(0xFF9CAF88),
    "emerald" to Color(0xFF2E7D5B),
    "tosca" to Color(0xFF1FA39A),
    "hijau" to Color(0xFF388E3C),
    "biru muda" to Color(0xFF81D4FA),
    "biru" to Color(0xFF1E88E5),
    "lilac" to Color(0xFFC8A2C8),
    "lavender" to Color(0xFFB39DDB),
    "ungu" to Color(0xFF7E57C2),
    "silver" to Color(0xFFBDBDBD),
    "abu" to Color(0xFF9E9E9E),
    "hitam" to Color(0xFF212121),
    "putih" to Color(0xFFFAFAFA)
)

private val warnaCadangan = listOf(
    Color(0xFFB0577F), Color(0xFF8A6A3A), Color(0xFF4F6B58), Color(0xFF5B4B8A), Color(0xFF1E6B86)
)

// Mencari warna yang paling cocok dengan nama warna kain
fun warnaDariNama(nama: String): Color {
    val kecil = nama.lowercase().trim()
    return kamusWarna.firstOrNull { (kunci, _) -> kecil.contains(kunci) }?.second
        ?: warnaCadangan[Math.floorMod(kecil.hashCode(), warnaCadangan.size)]
}

/*
 * Lingkaran contoh warna kain (swatch) dengan sedikit kilau agar terlihat
 * seperti bahan, dan garis tepi tipis agar warna terang tetap terlihat.
 */
@Composable
fun SwatchKain(namaWarna: String, modifier: Modifier = Modifier, ukuran: Int = 44) {
    val warna = warnaDariNama(namaWarna)
    Box(
        modifier = modifier
            .size(ukuran.dp)
            .clip(CircleShape)
            .background(warna)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.3f), Color.Transparent)))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
    )
}
