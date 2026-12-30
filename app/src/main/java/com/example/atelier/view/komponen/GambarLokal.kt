package com.example.atelier.view.komponen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.atelier.R
import java.io.File

/*
 * Menampilkan foto dari penyimpanan lokal (File atau Uri) memakai Coil.
 * Jika file tidak ada atau gagal dibaca, ditampilkan placeholder (REQ-DSN-04).
 */
@Composable
fun GambarLokal(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (model == null) {
        PlaceholderGambar(modifier)
        return
    }
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = { PlaceholderGambar(Modifier.fillMaxSize()) },
        error = { PlaceholderGambar(Modifier.fillMaxSize()) }
    )
}

// Placeholder bergradien lembut (plum muda -> champagne) dengan ikon busana di tengah
@Composable
fun PlaceholderGambar(modifier: Modifier = Modifier) {
    val lembut = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer))
    Box(modifier = modifier.background(lembut), contentAlignment = Alignment.Center) {
        Icon(
            Icons.Outlined.Checkroom,
            contentDescription = stringResource(R.string.cd_placeholder),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            modifier = Modifier.size(48.dp)
        )
    }
}

/*
 * Pemilih foto (Photo Picker Android) untuk foto sketsa / foto referensi.
 * Foto yang dipilih belum disalin; penyalinan ke internal storage dilakukan
 * ViewModel saat tombol Simpan ditekan.
 */
@Composable
fun PemilihFoto(
    label: String,
    fileLama: File?,
    uriBaru: Uri?,
    onPilih: (Uri) -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Launcher Photo Picker: hanya gambar, tanpa izin penyimpanan
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPilih(uri)
    }
    val bukaPemilih = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val model: Any? = uriBaru ?: fileLama

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$label ${stringResource(R.string.label_opsional)}", style = MaterialTheme.typography.bodyMedium)
        if (model != null) {
            // Pratinjau foto yang sudah dipilih / tersimpan
            GambarLokal(
                model = model,
                contentDescription = label,
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = bukaPemilih) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Text(stringResource(R.string.action_ganti_foto), modifier = Modifier.padding(start = 6.dp))
                }
                TextButton(onClick = onHapus) {
                    Icon(Icons.Outlined.Delete, contentDescription = null)
                    Text(stringResource(R.string.action_hapus_foto), modifier = Modifier.padding(start = 6.dp))
                }
            }
        } else {
            // Area unggah bergaris tepi yang dapat diketuk
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                    .clickable(onClick = bukaPemilih),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Text(stringResource(R.string.action_pilih_foto), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
