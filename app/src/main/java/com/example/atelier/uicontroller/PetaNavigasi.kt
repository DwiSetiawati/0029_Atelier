package com.example.atelier.uicontroller

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.atelier.R
import com.example.atelier.modeldata.Peran
import com.example.atelier.repositori.Sesi
import com.example.atelier.repositori.StatusSesi
import com.example.atelier.uicontroller.route.DestinasiAkun
import com.example.atelier.uicontroller.route.DestinasiBahan
import com.example.atelier.uicontroller.route.DestinasiBeranda
import com.example.atelier.uicontroller.route.DestinasiDetailBahan
import com.example.atelier.uicontroller.route.DestinasiDetailDesain
import com.example.atelier.uicontroller.route.DestinasiDetailInvoice
import com.example.atelier.uicontroller.route.DestinasiDetailPesanan
import com.example.atelier.uicontroller.route.DestinasiFeedback
import com.example.atelier.uicontroller.route.DestinasiInvoice
import com.example.atelier.uicontroller.route.DestinasiKatalog
import com.example.atelier.uicontroller.route.DestinasiLainnya
import com.example.atelier.uicontroller.route.DestinasiLaporan
import com.example.atelier.uicontroller.route.DestinasiLogin
import com.example.atelier.uicontroller.route.DestinasiPesanan
import com.example.atelier.uicontroller.route.DestinasiProfil
import com.example.atelier.uicontroller.route.DestinasiRiwayatBahan
import com.example.atelier.uicontroller.route.DestinasiSplash
import com.example.atelier.view.HalamanAkun
import com.example.atelier.view.HalamanBahan
import com.example.atelier.view.HalamanBeranda
import com.example.atelier.view.HalamanDetailBahan
import com.example.atelier.view.HalamanDetailDesain
import com.example.atelier.view.HalamanDetailInvoice
import com.example.atelier.view.HalamanDetailPesanan
import com.example.atelier.view.HalamanFeedback
import com.example.atelier.view.HalamanInvoice
import com.example.atelier.view.HalamanKatalog
import com.example.atelier.view.HalamanLainnya
import com.example.atelier.view.HalamanLaporan
import com.example.atelier.view.HalamanLogin
import com.example.atelier.view.HalamanPesanan
import com.example.atelier.view.HalamanProfil
import com.example.atelier.view.HalamanRiwayatBahan
import com.example.atelier.view.HalamanSplash
import com.example.atelier.view.komponen.TampilanKosong
import com.example.atelier.viewmodel.PenyediaViewModel
import com.example.atelier.viewmodel.SesiViewModel

// Sesi login yang sedang aktif, dibaca oleh setiap halaman terlindungi
val LocalSesi = compositionLocalOf<Sesi?> { null }

// Item menu bawah (Bottom Navigation)
private data class ItemNavigasi(
    val route: String,
    val labelRes: Int,
    val ikon: ImageVector,
    val ikonTerpilih: ImageVector
)

/*
 * REQ-AUTH-05: menu bawah Super Admin & Staff berisi Beranda, Pesanan,
 * Katalog, Bahan, dan Lainnya; menu bawah Desainer berisi Beranda, Pesanan,
 * Katalog, dan Profil.
 */
private fun menuBawah(peran: Peran): List<ItemNavigasi> {
    val beranda = ItemNavigasi(DestinasiBeranda.route, R.string.nav_beranda, Icons.Outlined.Home, Icons.Filled.Home)
    val pesanan = ItemNavigasi(DestinasiPesanan.route, R.string.nav_pesanan, Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag)
    val katalog = ItemNavigasi(DestinasiKatalog.route, R.string.nav_katalog, Icons.Outlined.Checkroom, Icons.Filled.Checkroom)
    return if (peran == Peran.DESAINER) {
        listOf(
            beranda, pesanan, katalog,
            ItemNavigasi(DestinasiProfil.route, R.string.nav_profil, Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
        )
    } else {
        listOf(
            beranda, pesanan, katalog,
            ItemNavigasi(DestinasiBahan.route, R.string.nav_bahan, Icons.Outlined.Inventory2, Icons.Filled.Inventory2),
            ItemNavigasi(DestinasiLainnya.route, R.string.nav_lainnya, Icons.Outlined.MoreHoriz, Icons.Filled.MoreHoriz)
        )
    }
}

/*
 * Bottom Navigation berbentuk kapsul melayang dengan sudut membulat dan
 * bayangan (SRS 4.1). Item terpilih diberi indikator plum muda.
 */
@Composable
private fun MenuBawah(menu: List<ItemNavigasi>, routeSekarang: String?, onPilih: (String) -> Unit) {
    Surface(
        modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 10.dp,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp, windowInsets = WindowInsets(0, 0, 0, 0)) {
            menu.forEach { item ->
                val terpilih = item.route == routeSekarang
                NavigationBarItem(
                    selected = terpilih,
                    onClick = { onPilih(item.route) },
                    icon = { Icon(if (terpilih) item.ikonTerpilih else item.ikon, contentDescription = null) },
                    label = { Text(stringResource(item.labelRes)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

/*
 * Komposabel akar aplikasi: memantau sesi, menampilkan menu bawah sesuai
 * peran, dan memuat NavHost berisi seluruh halaman (Navigation Compose).
 */
@Composable
fun AtelierApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val routeSekarang = backStackEntry?.destination?.route
    val sesi = (statusSesi as? StatusSesi.Aktif)?.sesi

    /*
     * Pengaturan halaman berdasarkan sesi:
     * - REQ-AUTH-01: saat aplikasi dibuka, Beranda dibuka jika refresh token
     *   masih berlaku; jika tidak, halaman Login ditampilkan.
     * - REQ-SES-02 & REQ-PRF-03: jika sesi dihapus (refresh token ditolak atau
     *   logout), halaman Login dibuka dan riwayat navigasi dihapus.
     */
    LaunchedEffect(statusSesi) {
        val route = navController.currentDestination?.route
        when (val status = statusSesi) {
            is StatusSesi.Memuat -> Unit
            is StatusSesi.TidakAda -> if (route != DestinasiLogin.route) navController.bukaHalamanAwal(DestinasiLogin.route)
            is StatusSesi.Aktif -> if (route == DestinasiSplash.route) {
                if (status.sesi.masihBerlaku) navController.bukaHalamanAwal(DestinasiBeranda.route)
                else sesiViewModel.akhiriSesi()
            }
        }
    }

    val menu = sesi?.let { menuBawah(it.peran) }.orEmpty()
    val tampilMenuBawah = menu.any { it.route == routeSekarang }

    Scaffold(
        modifier = modifier,
        // Inset sistem ditangani oleh Scaffold di setiap halaman
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // Menu bawah hanya tampil di halaman utama (menu bawah) sesuai peran
            if (tampilMenuBawah) {
                MenuBawah(menu = menu, routeSekarang = routeSekarang, onPilih = { navController.bukaTab(it) })
            }
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalSesi provides sesi) {
            NavHost(
                navController = navController,
                startDestination = DestinasiSplash.route,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                composable(DestinasiSplash.route) { HalamanSplash() }

                composable(DestinasiLogin.route) {
                    HalamanLogin(onLoginBerhasil = { navController.bukaHalamanAwal(DestinasiBeranda.route) })
                }

                halamanTerlindungi(navController)
            }
        }
    }
}

/*
 * Halaman yang hanya dapat dibuka setelah login. Hak akses tiap halaman juga
 * diperiksa di sini (selain menu yang disembunyikan); server tetap menolak
 * request dari peran yang tidak berhak (SRS 5.3).
 */
private fun NavGraphBuilder.halamanTerlindungi(navController: NavHostController) {
    val kembali: () -> Unit = { navController.navigateUp() }
    val keDetailPesanan: (Int) -> Unit = { navController.navigate(DestinasiDetailPesanan.buatRoute(it)) }
    val keDetailInvoice: (Int) -> Unit = { navController.navigate(DestinasiDetailInvoice.buatRoute(it)) }
    val keDetailBahan: (Int) -> Unit = { navController.navigate(DestinasiDetailBahan.buatRoute(it)) }
    val semuaPeran = Peran.entries.toSet()
    val pengelola = setOf(Peran.SUPER_ADMIN, Peran.STAFF)
    val superAdmin = setOf(Peran.SUPER_ADMIN)

    halaman(DestinasiBeranda.route, semuaPeran) { s ->
        HalamanBeranda(sesi = s, navigateToPesanan = keDetailPesanan, navigateToBahan = keDetailBahan)
    }
    halaman(DestinasiPesanan.route, semuaPeran) { s ->
        HalamanPesanan(sesi = s, navigateToDetail = keDetailPesanan)
    }
    halamanDenganId(DestinasiDetailPesanan.routeWithArgs, DestinasiDetailPesanan.idArg, semuaPeran) { s ->
        HalamanDetailPesanan(sesi = s, navigateBack = kembali, navigateToInvoice = keDetailInvoice)
    }
    halaman(DestinasiKatalog.route, semuaPeran) { s ->
        HalamanKatalog(sesi = s, navigateToDetail = { navController.navigate(DestinasiDetailDesain.buatRoute(it)) })
    }
    halamanDenganId(DestinasiDetailDesain.routeWithArgs, DestinasiDetailDesain.idArg, semuaPeran) { s ->
        HalamanDetailDesain(sesi = s, navigateBack = kembali)
    }
    halaman(DestinasiBahan.route, pengelola) {
        HalamanBahan(navigateToDetail = keDetailBahan)
    }
    halamanDenganId(DestinasiDetailBahan.routeWithArgs, DestinasiDetailBahan.idArg, pengelola) {
        HalamanDetailBahan(
            navigateBack = kembali,
            navigateToRiwayat = { navController.navigate(DestinasiRiwayatBahan.buatRoute(it)) }
        )
    }
    halamanDenganId(DestinasiRiwayatBahan.routeWithArgs, DestinasiRiwayatBahan.idArg, pengelola) {
        HalamanRiwayatBahan(navigateBack = kembali)
    }
    halaman(DestinasiLainnya.route, pengelola) { s ->
        HalamanLainnya(sesi = s, navigateTo = { navController.navigate(it) })
    }
    halaman(DestinasiInvoice.route, pengelola) {
        HalamanInvoice(navigateBack = kembali, navigateToDetail = keDetailInvoice)
    }
    halamanDenganId(DestinasiDetailInvoice.routeWithArgs, DestinasiDetailInvoice.idArg, pengelola) {
        HalamanDetailInvoice(navigateBack = kembali, navigateToPesanan = keDetailPesanan)
    }
    halaman(DestinasiFeedback.route, pengelola) { s ->
        HalamanFeedback(sesi = s, navigateBack = kembali, navigateToPesanan = keDetailPesanan)
    }
    halaman(DestinasiAkun.route, superAdmin) { s ->
        HalamanAkun(sesi = s, navigateBack = kembali)
    }
    halaman(DestinasiLaporan.route, superAdmin) {
        HalamanLaporan(navigateBack = kembali)
    }
    halaman(DestinasiProfil.route, semuaPeran) { s ->
        // Profil adalah menu bawah untuk Desainer, dan sub-menu Lainnya untuk peran lain
        HalamanProfil(sesi = s, canNavigateBack = s.peran != Peran.DESAINER, navigateBack = kembali)
    }
}

// Mendaftarkan halaman tanpa argumen beserta peran yang boleh membukanya
private fun NavGraphBuilder.halaman(
    route: String,
    peranDiizinkan: Set<Peran>,
    konten: @Composable (Sesi) -> Unit
) {
    composable(route) { DenganAkses(peranDiizinkan, konten) }
}

// Mendaftarkan halaman detail yang menerima argumen id (Int)
private fun NavGraphBuilder.halamanDenganId(
    routeWithArgs: String,
    idArg: String,
    peranDiizinkan: Set<Peran>,
    konten: @Composable (Sesi) -> Unit
) {
    composable(routeWithArgs, arguments = listOf(navArgument(idArg) { type = NavType.IntType })) {
        DenganAkses(peranDiizinkan, konten)
    }
}

// Menampilkan halaman jika peran pengguna diizinkan; selain itu tampil pesan akses ditolak
@Composable
private fun DenganAkses(peranDiizinkan: Set<Peran>, konten: @Composable (Sesi) -> Unit) {
    val sesi = LocalSesi.current
    when {
        // Sesi baru saja berakhir; halaman Login akan segera dibuka
        sesi == null -> Box(Modifier.fillMaxSize())
        sesi.peran in peranDiizinkan -> konten(sesi)
        else -> TampilanKosong(stringResource(R.string.error_akses_ditolak))
    }
}

// Membuka halaman awal (Login / Beranda) dan menghapus seluruh riwayat navigasi
private fun NavHostController.bukaHalamanAwal(route: String) {
    navigate(route) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}

// Berpindah antar menu bawah tanpa menumpuk halaman
private fun NavHostController.bukaTab(route: String) {
    navigate(route) {
        popUpTo(DestinasiBeranda.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
