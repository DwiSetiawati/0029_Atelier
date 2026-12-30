package com.example.atelier.view.komponen

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.atelier.R
import com.example.atelier.modeldata.JenisFeedback
import com.example.atelier.modeldata.JenisRiwayatBahan
import com.example.atelier.modeldata.StatusInvoice
import com.example.atelier.modeldata.Tahap

/*
 * Badge kapsul berlatar warna lembut dengan teks berwarna sama. Dipakai
 * untuk tahap pesanan, status invoice, jenis feedback, dsb.
 * "terang" = true membuat badge putih transparan (untuk di atas header gradien).
 */
@Composable
fun BadgeStatus(teks: String, warna: Color, modifier: Modifier = Modifier, terang: Boolean = false) {
    Surface(
        color = if (terang) Color.White.copy(alpha = 0.2f) else warna.copy(alpha = 0.13f),
        contentColor = if (terang) Color.White else warna,
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(teks, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

// Warna khas setiap tahap produksi (nilai dari colors.xml)
@Composable
fun warnaTahap(tahap: Tahap): Color = colorResource(
    when (tahap) {
        Tahap.DESAIN -> R.color.tahap_desain
        Tahap.POTONG_KAIN -> R.color.tahap_potong_kain
        Tahap.JAHIT -> R.color.tahap_jahit
        Tahap.FITTING -> R.color.tahap_fitting
        Tahap.SELESAI -> R.color.tahap_selesai
    }
)

// Badge tahap progres pesanan (SRS 3.8)
@Composable
fun BadgeTahap(tahap: Tahap, modifier: Modifier = Modifier, terang: Boolean = false) =
    BadgeStatus(stringResource(tahap.labelRes), warnaTahap(tahap), modifier, terang)

// Warna status invoice: hijau untuk Lunas, oranye untuk Belum Lunas
@Composable
fun warnaStatusInvoice(status: StatusInvoice): Color =
    colorResource(if (status == StatusInvoice.LUNAS) R.color.status_lunas else R.color.status_belum_lunas)

// Badge status invoice (SRS 3.13)
@Composable
fun BadgeStatusInvoice(status: StatusInvoice, modifier: Modifier = Modifier, terang: Boolean = false) =
    BadgeStatus(stringResource(status.labelRes), warnaStatusInvoice(status), modifier, terang)

// Badge jenis feedback: merah kendala, biru pertanyaan, hijau informasi (SRS 3.9)
@Composable
fun BadgeJenisFeedback(jenis: JenisFeedback, modifier: Modifier = Modifier) = BadgeStatus(
    teks = stringResource(jenis.labelRes),
    warna = colorResource(
        when (jenis) {
            JenisFeedback.KENDALA -> R.color.feedback_kendala
            JenisFeedback.PERTANYAAN -> R.color.feedback_pertanyaan
            JenisFeedback.INFORMASI -> R.color.feedback_informasi
        }
    ),
    modifier = modifier
)

// Warna jenis riwayat bahan: merah untuk Pemakaian, hijau untuk Pengembalian
@Composable
fun warnaJenisRiwayat(jenis: JenisRiwayatBahan): Color =
    colorResource(if (jenis == JenisRiwayatBahan.PEMAKAIAN) R.color.riwayat_pemakaian else R.color.riwayat_pengembalian)

// Penanda stok bahan di bawah 5 meter (REQ-BHN-02)
@Composable
fun BadgeStokMenipis(modifier: Modifier = Modifier) =
    BadgeStatus(stringResource(R.string.bahan_stok_menipis), colorResource(R.color.stok_menipis), modifier)
