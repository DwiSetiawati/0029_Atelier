package com.example.atelier.repositori

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.atelier.modeldata.DataDetailInvoice
import com.example.atelier.modeldata.DataLaporan
import com.example.atelier.modeldata.FileLaporan
import com.example.atelier.modeldata.MetodeBayar
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.utilitas.formatAngka
import com.example.atelier.utilitas.formatRupiah
import com.example.atelier.utilitas.formatTanggalPanjang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Folder di internal storage aplikasi (filesDir) untuk setiap jenis file (SRS 2.1)
enum class FolderLokal(val nama: String) {
    SKETSA("sketsa"),
    REFERENSI("referensi"),
    INVOICE("invoice"),
    LAPORAN("laporan")
}

/*
 * Penyimpanan file lokal (persyaratan File Storage pedoman):
 * - foto sketsa desain & foto referensi klien (REQ-DSN-02, REQ-PSN-05)
 * - file PDF invoice dengan PdfDocument (REQ-INV-05)
 * - file CSV laporan pendapatan beserta daftar & isinya (REQ-LAP-02, REQ-LAP-03)
 * Database hanya menyimpan nama filenya (SRS 2.7).
 */
class PenyimpananLokal(context: Context) {
    private val appContext = context.applicationContext

    // Mengembalikan folder di filesDir untuk jenis file tertentu (dibuat jika belum ada)
    private fun folder(folder: FolderLokal): File =
        File(appContext.filesDir, folder.nama).apply { if (!exists()) mkdirs() }

    // Mengembalikan file jika ada; null jika nama kosong atau file sudah tidak ada
    fun ambilFile(nama: String?, folder: FolderLokal): File? {
        if (nama.isNullOrBlank()) return null
        return File(folder(folder), nama).takeIf { it.exists() }
    }

    // Menyalin foto yang dipilih ke internal storage, mengembalikan nama filenya
    suspend fun simpanFoto(uri: Uri, folder: FolderLokal): String = withContext(Dispatchers.IO) {
        val nama = "${folder.nama}_${System.currentTimeMillis()}.jpg"
        val tujuan = File(folder(folder), nama)
        appContext.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Foto tidak dapat dibaca" }
            tujuan.outputStream().use { output -> input.copyTo(output) }
        }
        nama
    }

    // Menghapus file dari penyimpanan lokal (misalnya foto lama atau PDF invoice)
    suspend fun hapusFile(nama: String?, folder: FolderLokal) = withContext(Dispatchers.IO) {
        if (!nama.isNullOrBlank()) File(folder(folder), nama).delete()
    }

    // Membuat Uri content:// lewat FileProvider agar file dapat dibuka aplikasi lain
    fun uriUntukDibagikan(file: File): Uri =
        FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)

    /* ------------------------------------------------------------ */
    /* PDF invoice (REQ-INV-05)                                      */
    /* ------------------------------------------------------------ */

    /*
     * Membuat file invoice_<nomor_invoice>.pdf berisi nomor & tanggal invoice,
     * data klien, desain, bahan, total, DP, sisa bayar, dan status.
     */
    suspend fun simpanPdfInvoice(invoice: DataDetailInvoice): String = withContext(Dispatchers.IO) {
        val nama = "invoice_${invoice.nomorInvoice}.pdf"
        val dokumen = PdfDocument()
        try {
            val halaman = dokumen.startPage(PdfDocument.PageInfo.Builder(LEBAR_A4, TINGGI_A4, 1).create())
            gambarInvoice(halaman.canvas, invoice)
            dokumen.finishPage(halaman)
            File(folder(FolderLokal.INVOICE), nama).outputStream().use { dokumen.writeTo(it) }
        } finally {
            dokumen.close()
        }
        nama
    }

    // Menggambar isi invoice (teks, garis, total, status) di halaman PDF ukuran A4
    private fun gambarInvoice(canvas: android.graphics.Canvas, inv: DataDetailInvoice) {
        val plum = Color.rgb(0x7A, 0x3E, 0x5C)
        val abu = Color.rgb(0x51, 0x43, 0x47)
        val judul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = plum; textSize = 26f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subjudul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = plum; textSize = 13f; typeface = Typeface.DEFAULT_BOLD
        }
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = abu; textSize = 11f }
        val isi = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 11f }
        val tebal = Paint(isi).apply { typeface = Typeface.DEFAULT_BOLD }
        val garis = Paint().apply { color = Color.rgb(0xD5, 0xC2, 0xC7); strokeWidth = 1f }
        val kanan = LEBAR_A4 - MARGIN

        var y = 70f
        canvas.drawText("ATELIER", MARGIN, y, judul)
        val teksInvoice = "INVOICE"
        canvas.drawText(teksInvoice, kanan - judul.measureText(teksInvoice), y, judul)
        y += 18f
        canvas.drawText("Butik busana custom", MARGIN, y, label)
        val teksNomor = inv.nomorInvoice
        canvas.drawText(teksNomor, kanan - tebal.measureText(teksNomor), y, tebal)
        y += 16f
        val teksTanggal = "Tanggal: ${formatTanggalPanjang(inv.tanggalInvoice)}"
        canvas.drawText(teksTanggal, kanan - label.measureText(teksTanggal), y, label)
        y += 14f
        canvas.drawLine(MARGIN, y, kanan, y, garis)

        // Menggambar satu baris label - nilai
        fun baris(teksLabel: String, nilai: String, paintNilai: Paint = isi) {
            y += 20f
            canvas.drawText(teksLabel, MARGIN, y, label)
            canvas.drawText(nilai, MARGIN + 150f, y, paintNilai)
        }

        y += 30f
        canvas.drawText("Data Klien", MARGIN, y, subjudul)
        baris("Nama klien", inv.namaKlien)
        baris("Nomor HP", inv.noHpKlien)
        baris("Alamat", inv.alamatKlien?.takeIf { it.isNotBlank() } ?: "-")

        y += 30f
        canvas.drawText("Detail Pesanan", MARGIN, y, subjudul)
        baris("Kode pesanan", inv.kodePesanan)
        baris("Tanggal pesan", formatTanggalPanjang(inv.tanggalPesan))
        baris("Desain", inv.namaDesain)
        baris("Bahan", "${inv.namaBahan} (${inv.warnaBahan}), ${formatAngka(inv.jumlahBahan)} m")

        y += 30f
        canvas.drawText("Rincian Pembayaran", MARGIN, y, subjudul)
        y += 8f
        canvas.drawLine(MARGIN, y, kanan, y, garis)
        // Menggambar satu baris nominal uang rata kanan
        fun barisUang(teksLabel: String, nilai: Long, paintNilai: Paint = isi) {
            y += 22f
            canvas.drawText(teksLabel, MARGIN, y, label)
            val teks = formatRupiah(nilai)
            canvas.drawText(teks, kanan - paintNilai.measureText(teks), y, paintNilai)
        }
        barisUang("Total", inv.total)
        barisUang("DP (uang muka)", inv.dp)
        y += 10f
        canvas.drawLine(MARGIN, y, kanan, y, garis)
        barisUang("Sisa bayar", inv.sisaBayar, Paint(tebal).apply { textSize = 13f })

        y += 36f
        val status = StatusInvoice.dari(inv.status)
        val teksStatus = if (status == StatusInvoice.LUNAS) "LUNAS" else "BELUM LUNAS"
        val paintStatus = Paint(tebal).apply {
            textSize = 15f
            color = if (status == StatusInvoice.LUNAS) Color.rgb(0x2E, 0x7D, 0x32) else Color.rgb(0xE6, 0x51, 0x00)
        }
        canvas.drawText("Status: $teksStatus", MARGIN, y, paintStatus)
        if (status == StatusInvoice.LUNAS) {
            val metode = when (MetodeBayar.dari(inv.metodeBayar)) {
                MetodeBayar.TUNAI -> "Tunai"
                MetodeBayar.TRANSFER -> "Transfer"
                null -> "-"
            }
            y += 18f
            canvas.drawText("Dilunasi ${formatTanggalPanjang(inv.tanggalLunas)} via $metode", MARGIN, y, label)
        }

        canvas.drawText("Terima kasih telah mempercayakan busana Anda kepada Atelier.", MARGIN, TINGGI_A4 - 50f, label)
    }

    /* ------------------------------------------------------------ */
    /* CSV laporan pendapatan (REQ-LAP-02, REQ-LAP-03)               */
    /* ------------------------------------------------------------ */

    /*
     * Menyimpan file laporan_pendapatan_<tahun-bulan>.csv berisi nomor invoice,
     * kode pesanan, nama klien, tanggal lunas, dan total.
     */
    suspend fun simpanCsvLaporan(laporan: DataLaporan): String = withContext(Dispatchers.IO) {
        val nama = "laporan_pendapatan_${laporan.bulan}.csv"
        val isi = buildString {
            appendLine("nomor_invoice,kode_pesanan,nama_klien,tanggal_lunas,total")
            laporan.daftarInvoice.forEach { inv ->
                appendLine(
                    listOf(inv.nomorInvoice, inv.kodePesanan, inv.namaKlien, inv.tanggalLunas, inv.total.toString())
                        .joinToString(",") { it.keCsv() }
                )
            }
        }
        File(folder(FolderLokal.LAPORAN), nama).writeText(isi, Charsets.UTF_8)
        nama
    }

    // Daftar file laporan yang sudah diekspor, terbaru di atas
    suspend fun daftarFileLaporan(): List<FileLaporan> = withContext(Dispatchers.IO) {
        folder(FolderLokal.LAPORAN).listFiles { file -> file.extension.equals("csv", ignoreCase = true) }
            .orEmpty()
            .sortedByDescending { it.lastModified() }
            .map { FileLaporan(nama = it.name, ukuranByte = it.length(), terakhirDiubah = it.lastModified()) }
    }

    // Membaca isi file teks (CSV) dari penyimpanan lokal
    suspend fun bacaFileTeks(nama: String, folder: FolderLokal): String = withContext(Dispatchers.IO) {
        File(folder(folder), nama).readText(Charsets.UTF_8)
    }

    // Membungkus nilai dengan tanda kutip jika mengandung koma/kutip agar format CSV benar
    private fun String.keCsv(): String =
        if (any { it == ',' || it == '"' || it == '\n' }) "\"${replace("\"", "\"\"")}\"" else this

    companion object {
        // Ukuran kertas A4 dalam point (1/72 inci)
        private const val LEBAR_A4 = 595
        private const val TINGGI_A4 = 842
        private const val MARGIN = 48f
    }
}
