package com.example.atelier.view.komponen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.atelier.R

/*
 * Dialog konfirmasi untuk aksi hapus, memajukan tahap, dan logout
 * (SRS 4.1 & 5.2). "berbahaya" = true membuat tombol konfirmasi berwarna
 * merah. Slot "konten" dipakai jika dialog butuh isian (mis. catatan).
 */
@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    teksKonfirmasi: String = stringResource(R.string.action_ya),
    berbahaya: Boolean = false,
    ikon: ImageVector = Icons.AutoMirrored.Outlined.HelpOutline,
    konten: (@Composable () -> Unit)? = null
) {
    val warnaUtama = if (berbahaya) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onBatal,
        icon = { IkonBulat(ikon, warnaUtama, ukuran = 52) },
        title = { Text(judul, textAlign = TextAlign.Center) },
        text = konten ?: { Text(pesan, textAlign = TextAlign.Center) },
        confirmButton = {
            Button(
                onClick = onKonfirmasi,
                colors = ButtonDefaults.buttonColors(containerColor = warnaUtama)
            ) { Text(teksKonfirmasi) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.action_batal)) }
        }
    )
}

// Dialog konfirmasi khusus untuk menghapus data
@Composable
fun DialogHapus(
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    pesan: String = stringResource(R.string.dialog_hapus_pesan)
) {
    DialogKonfirmasi(
        judul = stringResource(R.string.dialog_hapus_judul),
        pesan = pesan,
        onKonfirmasi = onKonfirmasi,
        onBatal = onBatal,
        teksKonfirmasi = stringResource(R.string.action_hapus),
        berbahaya = true,
        ikon = Icons.Outlined.DeleteForever
    )
}
