package com.example.atelier.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Tipografi Atelier: judul besar (headline & titleLarge) memakai huruf serif
 * agar bernuansa butik, sedangkan isi, label, dan judul kecil memakai
 * sans-serif agar mudah dibaca. Aturan ini berlaku sama di semua halaman.
 */
private val Bawaan = Typography()

val Typography = Typography(
    displaySmall = Bawaan.displaySmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    headlineMedium = Bawaan.headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    headlineSmall = Bawaan.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
    titleLarge = Bawaan.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
    titleMedium = Bawaan.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Bawaan.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Bawaan.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)
