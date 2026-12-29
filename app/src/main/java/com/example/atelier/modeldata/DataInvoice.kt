package com.example.atelier.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Item daftar invoice (REQ-INV-04)
@Serializable
data class DataInvoice(
    val id: Int = 0,
    @SerialName("pesanan_id")
    val pesananId: Int = 0,
    @SerialName("nomor_invoice")
    val nomorInvoice: String = "",
    @SerialName("tanggal_invoice")
    val tanggalInvoice: String = "",
    val status: String = "",
    @SerialName("tanggal_lunas")
    val tanggalLunas: String? = null,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String = "",
    val total: Long = 0
)

// Detail invoice beserta data pesanan untuk ditampilkan & diekspor ke PDF (REQ-INV-05)
@Serializable
data class DataDetailInvoice(
    val id: Int = 0,
    @SerialName("pesanan_id")
    val pesananId: Int = 0,
    @SerialName("nomor_invoice")
    val nomorInvoice: String = "",
    @SerialName("tanggal_invoice")
    val tanggalInvoice: String = "",
    @SerialName("metode_bayar")
    val metodeBayar: String? = null,
    val status: String = "",
    @SerialName("tanggal_lunas")
    val tanggalLunas: String? = null,
    @SerialName("file_pdf")
    val filePdf: String? = null,
    @SerialName("kode_pesanan")
    val kodePesanan: String = "",
    @SerialName("nama_klien")
    val namaKlien: String = "",
    @SerialName("no_hp_klien")
    val noHpKlien: String = "",
    @SerialName("alamat_klien")
    val alamatKlien: String? = null,
    @SerialName("tanggal_pesan")
    val tanggalPesan: String = "",
    val deadline: String = "",
    @SerialName("jumlah_bahan")
    val jumlahBahan: Double = 0.0,
    val tahap: String = "",
    val total: Long = 0,
    val dp: Long = 0,
    @SerialName("sisa_bayar")
    val sisaBayar: Long = 0,
    @SerialName("nama_desain")
    val namaDesain: String = "",
    @SerialName("kategori_desain")
    val kategoriDesain: String = "",
    @SerialName("nama_bahan")
    val namaBahan: String = "",
    @SerialName("warna_bahan")
    val warnaBahan: String = ""
)

// Body POST /api/invoice: invoice dibuat dari id pesanan
@Serializable
data class RequestBuatInvoice(
    @SerialName("pesanan_id")
    val pesananId: Int
)

/*
 * Body PUT /api/invoice/{id}. Field null tidak dikirim (explicitNulls = false),
 * sehingga body yang hanya berisi file_pdf dapat dipakai setelah ekspor PDF.
 */
@Serializable
data class RequestUbahInvoice(
    val status: String? = null,
    @SerialName("metode_bayar")
    val metodeBayar: String? = null,
    @SerialName("tanggal_lunas")
    val tanggalLunas: String? = null,
    @SerialName("file_pdf")
    val filePdf: String? = null
)

// Response DELETE /api/invoice/{id}
@Serializable
data class DataHapusInvoice(
    @SerialName("nomor_invoice")
    val nomorInvoice: String = "",
    @SerialName("file_pdf")
    val filePdf: String? = null
)
