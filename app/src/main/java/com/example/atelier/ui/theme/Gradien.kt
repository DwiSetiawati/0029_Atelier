package com.example.atelier.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/*
 * Kumpulan gradien khas Atelier untuk header halaman, kartu unggulan,
 * avatar, dan tombol utama: plum tua -> plum -> rose (nuansa butik).
 */

// Warna tambahan untuk gradien (melengkapi palet di Color.kt)
val AtelierPlumTua = Color(0xFF4A1F36)
val AtelierRose = Color(0xFFB0577F)
val AtelierChampagne = Color(0xFFE3B98A)
val AtelierSage = Color(0xFF6F8F7A)

// Objek berisi semua kuas gradien yang dipakai di UI
object AtelierGradien {
    // Gradien utama untuk header setiap halaman dan tombol utama
    val header: Brush = Brush.linearGradient(listOf(AtelierPlumTua, AtelierPrimary, AtelierRose))

    // Gradien hangat untuk kartu unggulan (mis. pendapatan bulan ini)
    val emas: Brush = Brush.linearGradient(listOf(AtelierPrimary, AtelierRose, AtelierChampagne))

    // Gradien hijau sage untuk informasi positif (laporan pendapatan)
    val sage: Brush = Brush.linearGradient(listOf(Color(0xFF2F4A3A), AtelierTertiary, AtelierSage))

    // Lapisan gelap di bawah foto agar teks putih di atasnya tetap terbaca
    val scrimFoto: Brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC1A0E14)))

    // Pasangan warna avatar; dipilih dari nama sehingga satu orang selalu sewarna
    val avatar: List<List<Color>> = listOf(
        listOf(AtelierPrimary, AtelierRose),
        listOf(Color(0xFF8A6A3A), AtelierChampagne),
        listOf(AtelierTertiary, AtelierSage),
        listOf(Color(0xFF5B4B8A), Color(0xFF9C8ADE)),
        listOf(Color(0xFF1E6B86), Color(0xFF5FB3CF))
    )
}
