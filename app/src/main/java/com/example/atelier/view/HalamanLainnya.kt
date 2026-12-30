package com.example.atelier.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.atelier.ui.theme.AtelierGradien
import com.example.atelier.view.komponen.BadgeStatus
import com.example.atelier.view.komponen.KartuPolos
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.atelier.R
import com.example.atelier.modeldata.Peran
import com.example.atelier.repositori.Sesi
import com.example.atelier.uicontroller.route.DestinasiAkun
import com.example.atelier.uicontroller.route.DestinasiFeedback
import com.example.atelier.uicontroller.route.DestinasiInvoice
import com.example.atelier.uicontroller.route.DestinasiLainnya
import com.example.atelier.uicontroller.route.DestinasiLaporan
import com.example.atelier.uicontroller.route.DestinasiProfil
import com.example.atelier.view.komponen.AppBarAtelier
import com.example.atelier.view.komponen.AvatarInisial
import com.example.atelier.view.komponen.ItemDaftar
import com.example.atelier.view.komponen.JudulSeksi

// Satu menu pada halaman Lainnya: judul, keterangan, ikon, dan route tujuan
private data class MenuLainnya(val judulRes: Int, val keteranganRes: Int, val ikon: ImageVector, val latar: Brush, val route: String)

/*
 * REQ-AUTH-05: menu Lainnya Super Admin berisi Invoice, Feedback, Akun,
 * Laporan, Profil; menu Lainnya Staff berisi Invoice, Feedback, Profil.
 * Tampil sebagai kartu profil (membuka Profil) lalu grid ubin menu bergradien.
 */
@Composable
fun HalamanLainnya(
    sesi: Sesi,
    navigateTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Daftar menu disusun sesuai peran
    val menu = buildList {
        add(MenuLainnya(R.string.nav_invoice, R.string.invoice_subjudul, Icons.AutoMirrored.Outlined.ReceiptLong, AtelierGradien.emas, DestinasiInvoice.route))
        add(MenuLainnya(R.string.nav_feedback, R.string.feedback_subjudul, Icons.Outlined.Forum, AtelierGradien.sage, DestinasiFeedback.route))
        if (sesi.peran == Peran.SUPER_ADMIN) {
            add(MenuLainnya(R.string.nav_akun, R.string.akun_subjudul, Icons.Outlined.ManageAccounts, AtelierGradien.header, DestinasiAkun.route))
            add(MenuLainnya(R.string.nav_laporan, R.string.laporan_subjudul, Icons.Outlined.Assessment, Brush.linearGradient(listOf(Color(0xFF1E6B86), Color(0xFF5FB3CF))), DestinasiLaporan.route))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { AppBarAtelier(judul = stringResource(DestinasiLainnya.titleRes)) }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kartu profil singkat selebar layar (membuka halaman Profil)
            item(span = { GridItemSpan(2) }) {
                ItemDaftar(
                    judul = sesi.nama,
                    subjudul = sesi.email,
                    onClick = { navigateTo(DestinasiProfil.route) },
                    leading = { AvatarInisial(nama = sesi.nama, ukuran = 52) },
                    trailing = { Panah() },
                    bawah = { BadgeStatus(stringResource(sesi.peran.labelRes), MaterialTheme.colorScheme.primary) }
                )
            }
            item(span = { GridItemSpan(2) }) { JudulSeksi(stringResource(R.string.nav_lainnya)) }
            items(menu, key = { it.route }) { item -> UbinMenu(item = item, onClick = { navigateTo(item.route) }) }
        }
    }
}

// Ubin menu: ikon di kotak bergradien, judul, dan keterangan singkat
@Composable
private fun UbinMenu(item: MenuLainnya, onClick: () -> Unit) {
    KartuPolos(onClick = onClick) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(item.latar),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.ikon, contentDescription = null, tint = Color.White)
            }
            Column {
                Text(stringResource(item.judulRes), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(item.keteranganRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

// Ikon panah kanan sebagai penanda item dapat dibuka
@Composable
private fun Panah() {
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
}
