package com.example.atelier.utilitas

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// Format angka, uang, dan tanggal dalam Bahasa Indonesia (SRS 4.1)

val LocaleIndonesia: Locale = Locale.forLanguageTag("id-ID")

private val formatRibuan: NumberFormat = NumberFormat.getIntegerInstance(LocaleIndonesia)
private val formatDesimal = DecimalFormat("#,##0.#", DecimalFormatSymbols(LocaleIndonesia))
private val formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", LocaleIndonesia)
private val formatTanggalPanjang = DateTimeFormatter.ofPattern("d MMMM yyyy", LocaleIndonesia)
private val formatJam = DateTimeFormatter.ofPattern("HH:mm", LocaleIndonesia)
private val formatBulanTahun = DateTimeFormatter.ofPattern("MMMM yyyy", LocaleIndonesia)
private val parserWaktu = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

// 1170000 -> "Rp1.170.000"
fun formatRupiah(nilai: Long): String = "Rp${formatRibuan.format(nilai)}"

// 3.5 -> "3,5", 3.0 -> "3"
fun formatAngka(nilai: Double): String = formatDesimal.format(nilai)

// Input pengguna boleh memakai koma atau titik sebagai pemisah desimal
fun parseDesimal(teks: String): Double? = teks.trim().replace(',', '.').toDoubleOrNull()

// Teks angka untuk field input: 86.0 -> "86", 3.5 -> "3.5"
fun angkaKeInput(nilai: Double): String =
    if (nilai % 1.0 == 0.0) nilai.toLong().toString() else nilai.toString()

// Mengubah teks yyyy-MM-dd (atau datetime) menjadi LocalDate; null jika format salah
private fun parseTanggal(tanggal: String?): LocalDate? = try {
    tanggal?.take(10)?.let { LocalDate.parse(it) }
} catch (e: Exception) {
    null
}

// "2026-12-26" -> "26 Des 2026"
fun formatTanggal(tanggal: String?): String =
    parseTanggal(tanggal)?.format(formatTanggalPendek) ?: tanggal.orEmpty()

// "2026-12-26" -> "26 Desember 2026"
fun formatTanggalPanjang(tanggal: String?): String =
    parseTanggal(tanggal)?.format(formatTanggalPanjang) ?: tanggal.orEmpty()

// "2026-12-26 14:05:00" -> "26 Des 2026, 14:05"
fun formatWaktu(waktu: String?): String = try {
    val dt = LocalDateTime.parse(waktu, parserWaktu)
    "${dt.format(formatTanggalPendek)}, ${dt.format(formatJam)}"
} catch (e: Exception) {
    waktu.orEmpty()
}

// "2026-12" -> "Desember 2026"
fun formatBulan(bulan: String): String = try {
    YearMonth.parse(bulan).format(formatBulanTahun).replaceFirstChar { it.titlecase(LocaleIndonesia) }
} catch (e: Exception) {
    bulan
}

// Tanggal hari ini dalam format API (yyyy-MM-dd)
fun hariIni(): String = LocalDate.now().toString()

// Tanggal hari ini lengkap dengan nama hari, contoh "Sabtu, 26 Desember 2026"
fun formatHariIniLengkap(): String =
    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", LocaleIndonesia))

// Bulan berjalan dalam format API (yyyy-MM)
fun bulanIni(): String = YearMonth.now().toString()

// Jam saat ini (0-23), dipakai untuk sapaan pagi/siang/sore/malam
fun jamSekarang(): Int = LocalDateTime.now().hour

// Sisa hari menuju tenggat (negatif jika sudah lewat)
fun sisaHari(deadline: String?): Long? =
    parseTanggal(deadline)?.let { ChronoUnit.DAYS.between(LocalDate.now(), it) }

// Tanggal (yyyy-MM-dd) <-> epoch millis UTC untuk DatePicker Material 3
fun tanggalKeMillis(tanggal: String?): Long? =
    parseTanggal(tanggal)?.toEpochDay()?.times(24L * 60 * 60 * 1000)

// Mengubah epoch millis dari DatePicker menjadi teks yyyy-MM-dd
fun millisKeTanggal(millis: Long): String =
    LocalDate.ofEpochDay(Math.floorDiv(millis, 24L * 60 * 60 * 1000)).toString()

// Ukuran file: 2048 -> "2 KB"
fun formatUkuranFile(byte: Long): String = when {
    byte >= 1024 * 1024 -> "${formatAngka(byte / (1024.0 * 1024.0))} MB"
    byte >= 1024 -> "${formatAngka(byte / 1024.0)} KB"
    else -> "$byte B"
}
