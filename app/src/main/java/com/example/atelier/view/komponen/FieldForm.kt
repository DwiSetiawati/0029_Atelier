package com.example.atelier.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.ButtonDefaults
import com.example.atelier.ui.theme.AtelierGradien
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.atelier.R
import com.example.atelier.utilitas.formatTanggalPanjang
import com.example.atelier.utilitas.millisKeTanggal
import com.example.atelier.utilitas.tanggalKeMillis

/*
 * Komponen form. Sesuai SRS 4.1, form ditampilkan di dalam bottom sheet
 * dan setiap field menampilkan pesan kesalahan di bawahnya.
 */

/*
 * Bottom sheet berisi form: ikon + judul, isi yang dapat di-scroll, pesan
 * error dari server, serta tombol Batal dan Simpan di bagian bawah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetForm(
    judul: String,
    isLoading: Boolean,
    onSimpan: () -> Unit,
    onTutup: () -> Unit,
    pesanError: String? = null,
    teksSimpan: String = stringResource(R.string.action_simpan),
    konten: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { if (!isLoading) onTutup() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Judul sheet dengan ikon di dalam lingkaran gradien
            Row(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space_xl)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).background(AtelierGradien.header, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.EditNote, contentDescription = null, tint = Color.White)
                }
                Text(text = judul, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 12.dp))
            }
            // Isi form yang dapat di-scroll
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.space_xl), vertical = dimensionResource(R.dimen.space_lg)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_md)),
                content = konten
            )
            if (pesanError != null) {
                KotakError(
                    pesan = pesanError,
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space_xl))
                )
            }
            // Tombol aksi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.space_xl)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_md))
            ) {
                OutlinedButton(
                    onClick = onTutup,
                    enabled = !isLoading,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.button_height))
                ) { Text(stringResource(R.string.action_batal)) }
                TombolProses(
                    teks = teksSimpan,
                    isLoading = isLoading,
                    onClick = onSimpan,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/*
 * Tombol utama bergradien plum-rose. Saat proses berjalan, teks diganti
 * indikator memuat dan tombol tidak dapat diketuk (mencegah kirim ganda).
 */
@Composable
fun TombolProses(
    teks: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = Color.White
        ),
        modifier = modifier
            .height(dimensionResource(R.dimen.button_height))
            .background(AtelierGradien.header, CircleShape)
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.icon_md)), strokeWidth = 2.dp, color = Color.White)
        } else {
            if (ikon != null) {
                Icon(ikon, contentDescription = null)
                Spacer(Modifier.size(8.dp))
            }
            Text(teks)
        }
    }
}

// Kotak pesan kesalahan dari server (mis. "Stok bahan tidak mencukupi")
@Composable
fun KotakError(pesan: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(dimensionResource(R.dimen.space_md)), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Text(
                text = pesan,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

// Judul kecil pemisah bagian di dalam form (mis. "Data Klien")
@Composable
fun JudulSeksiForm(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

// Field teks dengan label, ikon opsional, dan pesan kesalahan di bawah field
@Composable
fun FieldTeks(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    @StringRes error: Int? = null,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    suffix: String? = null,
    prefix: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        isError = error != null,
        supportingText = when {
            error != null -> ({ Text(stringResource(error)) })
            supportingText != null -> ({ Text(supportingText) })
            else -> null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None
        ),
        singleLine = singleLine,
        minLines = minLines,
        enabled = enabled,
        suffix = suffix?.let { { Text(it) } },
        prefix = prefix?.let { { Text(it) } },
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        leadingIcon = leadingIcon
    )
}

/*
 * Dropdown pilihan (nilai ENUM atau data relasi seperti desain/bahan).
 * "keteranganOpsi" menampilkan baris kecil di bawah setiap pilihan,
 * contoh harga desain atau stok bahan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FieldDropdown(
    label: String,
    opsi: List<T>,
    terpilih: T?,
    teksOpsi: @Composable (T) -> String,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes error: Int? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    keteranganOpsi: (@Composable (T) -> String?)? = null
) {
    var terbuka by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = terbuka && enabled,
        onExpandedChange = { if (enabled) terbuka = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = terpilih?.let { teksOpsi(it) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            label = { Text(label) },
            isError = error != null,
            supportingText = when {
                error != null -> ({ Text(stringResource(error)) })
                supportingText != null -> ({ Text(supportingText) })
                else -> null
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled)
        )
        ExposedDropdownMenu(expanded = terbuka && enabled, onDismissRequest = { terbuka = false }) {
            opsi.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(teksOpsi(item))
                            keteranganOpsi?.invoke(item)?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

/*
 * Field tanggal (format yyyy-MM-dd untuk API) yang ditampilkan dalam format
 * panjang Bahasa Indonesia dan dipilih melalui kalender DatePicker Material 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggal(
    label: String,
    tanggal: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes error: Int? = null
) {
    var tampilDialog by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (tanggal.isBlank()) "" else formatTanggalPanjang(tanggal),
            onValueChange = {},
            readOnly = true,
            shape = MaterialTheme.shapes.small,
            label = { Text(label) },
            isError = error != null,
            supportingText = error?.let { { Text(stringResource(it)) } },
            trailingIcon = {
                IconButton(onClick = { tampilDialog = true }) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = stringResource(R.string.cd_pilih_tanggal))
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan transparan agar seluruh field dapat diketuk untuk membuka kalender
        Surface(
            onClick = { tampilDialog = true },
            color = Color.Transparent,
            modifier = Modifier
                .matchParentSize()
                .padding(top = 8.dp, bottom = if (error != null) 24.dp else 0.dp)
        ) {}
    }

    if (tampilDialog) {
        val state = rememberDatePickerState(initialSelectedDateMillis = tanggalKeMillis(tanggal))
        DatePickerDialog(
            onDismissRequest = { tampilDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPilih(millisKeTanggal(it)) }
                    tampilDialog = false
                }) { Text(stringResource(R.string.action_ya)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) { Text(stringResource(R.string.action_batal)) }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
