package com.example.atelier.view.komponen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.atelier.R

/*
 * Kolom pencarian berbentuk kapsul putih yang diletakkan di dalam header
 * gradien. Nilai yang diketik dikirim ke API sebagai parameter ?search=
 * (SRS 4.3). Tombol silang menghapus kata kunci sekaligus.
 */
@Composable
fun KolomCari(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(hint, maxLines = 1) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_cari), tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (nilai.isNotEmpty()) {
                IconButton(onClick = { onNilaiBerubah("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_bersihkan_filter))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

/*
 * Baris filter chip yang dapat digeser ke samping (?tahap=, ?role=,
 * ?jenis=, ?status=, ?kategori=). "Semua" berarti filter tidak dipakai (null).
 */
@Composable
fun <T> BarisFilter(
    opsi: List<T>,
    terpilih: T?,
    label: @Composable (T) -> String,
    onPilih: (T?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ChipFilter(stringResource(R.string.label_semua), terpilih == null) { onPilih(null) }
        opsi.forEach { item ->
            ChipFilter(label(item), item == terpilih) { onPilih(item) }
        }
    }
}

// Satu chip filter berbentuk kapsul; chip terpilih berwarna plum dengan centang
@Composable
private fun ChipFilter(teks: String, terpilih: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = terpilih,
        onClick = onClick,
        label = { Text(teks) },
        shape = CircleShape,
        leadingIcon = if (terpilih) ({ Icon(Icons.Filled.Check, contentDescription = null) }) else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = terpilih,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = Color.Transparent
        )
    )
}
