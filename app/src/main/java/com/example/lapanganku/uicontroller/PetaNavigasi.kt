package com.example.lapanganku.uicontroller

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lapanganku.R
import com.example.lapanganku.repositori.SesiPengguna
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.EmeraldTint
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.uicontroller.route.DestinasiAdminBooking
import com.example.lapanganku.uicontroller.route.DestinasiAdminLapangan
import com.example.lapanganku.uicontroller.route.DestinasiAdminPembayaran
import com.example.lapanganku.uicontroller.route.DestinasiAdminProfil
import com.example.lapanganku.uicontroller.route.DestinasiAdminSlot
import com.example.lapanganku.uicontroller.route.DestinasiBerandaPelanggan
import com.example.lapanganku.uicontroller.route.DestinasiBookingPelanggan
import com.example.lapanganku.uicontroller.route.DestinasiDetailLapangan
import com.example.lapanganku.uicontroller.route.DestinasiEditLapangan
import com.example.lapanganku.uicontroller.route.DestinasiLogin
import com.example.lapanganku.uicontroller.route.DestinasiProfilPelanggan
import com.example.lapanganku.uicontroller.route.DestinasiRegister
import com.example.lapanganku.uicontroller.route.DestinasiTambahLapangan
import com.example.lapanganku.view.HalamanAdminLapangan
import com.example.lapanganku.view.HalamanBerandaPelanggan
import com.example.lapanganku.view.HalamanDetailLapangan
import com.example.lapanganku.view.HalamanFormLapangan
import com.example.lapanganku.view.HalamanLogin
import com.example.lapanganku.view.HalamanPlaceholderTab
import com.example.lapanganku.view.HalamanProfil
import com.example.lapanganku.view.HalamanRegister
import com.example.lapanganku.view.HalamanSplash
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.SesiViewModel
import com.example.lapanganku.viewmodel.StatusSesi

private const val KEY_REFRESH_LAPANGAN = "refresh_lapangan"

private data class ItemTabNavigasi(
    val route: String,
    val labelRes: Int,
    val ikonAktif: ImageVector,
    val ikonNonAktif: ImageVector
)

@Composable
fun LapanganKuApp(
    modifier: Modifier = Modifier,
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsStateWithLifecycle()
    val sedangLogout by sesiViewModel.sedangLogout.collectAsStateWithLifecycle()

    when (val status = statusSesi) {
        is StatusSesi.Memuat -> HalamanSplash(modifier = modifier)

        is StatusSesi.BelumMasuk -> NavigasiAuth(modifier = modifier)

        is StatusSesi.SudahMasuk -> {
            if (status.sesi.role.equals("admin", ignoreCase = true)) {
                NavigasiAdmin(
                    sesi = status.sesi,
                    sedangLogout = sedangLogout,
                    onLogout = { sesiViewModel.logout() },
                    modifier = modifier
                )
            } else {
                NavigasiPelanggan(
                    sesi = status.sesi,
                    sedangLogout = sedangLogout,
                    onLogout = { sesiViewModel.logout() },
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun NavigasiAuth(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onKembaliKeLogin = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun NavigasiPelanggan(
    sesi: SesiPengguna,
    sedangLogout: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val daftarTab = listOf(
        ItemTabNavigasi(
            route = DestinasiBerandaPelanggan.route,
            labelRes = R.string.tab_beranda,
            ikonAktif = Icons.Rounded.Home,
            ikonNonAktif = Icons.Outlined.Home
        ),
        ItemTabNavigasi(
            route = DestinasiBookingPelanggan.route,
            labelRes = R.string.tab_booking,
            ikonAktif = Icons.Rounded.CalendarMonth,
            ikonNonAktif = Icons.Outlined.CalendarMonth
        ),
        ItemTabNavigasi(
            route = DestinasiProfilPelanggan.route,
            labelRes = R.string.tab_profil,
            ikonAktif = Icons.Rounded.Person,
            ikonNonAktif = Icons.Outlined.Person
        )
    )

    val ruteTab = daftarTab.map { it.route }.toSet()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val tampilkanBottomBar = backStackEntry?.destination?.route in ruteTab

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        bottomBar = {
            if (tampilkanBottomBar) {
                BarNavigasiBawah(navController = navController, daftarTab = daftarTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiBerandaPelanggan.route,
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) },
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(DestinasiBerandaPelanggan.route) {
                HalamanBerandaPelanggan(
                    namaPengguna = sesi.nama,
                    onPilihLapangan = { idLapangan ->
                        navController.navigate(DestinasiDetailLapangan.buatRute(idLapangan))
                    }
                )
            }
            composable(
                route = DestinasiDetailLapangan.routeDenganArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailLapangan.lapanganIdArg) {
                        type = NavType.IntType
                    }
                )
            ) { entry ->
                val lapanganId = entry.arguments?.getInt(DestinasiDetailLapangan.lapanganIdArg) ?: 0
                HalamanDetailLapangan(
                    lapanganId = lapanganId,
                    adalahAdmin = false,
                    onKembali = { navController.popBackStack() }
                )
            }
            composable(DestinasiBookingPelanggan.route) {
                HalamanPlaceholderTab(
                    judul = stringResource(R.string.tab_booking),
                    deskripsi = "Riwayat pemesanan, status pembayaran, dan aksi pembatalan akan terhubung ke backend pada tahap Modul Booking (REQ-17–REQ-21).",
                    ikon = Icons.Rounded.CalendarMonth
                )
            }
            composable(DestinasiProfilPelanggan.route) {
                HalamanProfil(
                    sesi = sesi,
                    sedangLogout = sedangLogout,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun NavigasiAdmin(
    sesi: SesiPengguna,
    sedangLogout: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val daftarTab = listOf(
        ItemTabNavigasi(
            route = DestinasiAdminLapangan.route,
            labelRes = R.string.tab_lapangan,
            ikonAktif = Icons.Rounded.SportsSoccer,
            ikonNonAktif = Icons.Outlined.SportsSoccer
        ),
        ItemTabNavigasi(
            route = DestinasiAdminSlot.route,
            labelRes = R.string.tab_slot,
            ikonAktif = Icons.Rounded.Schedule,
            ikonNonAktif = Icons.Outlined.Schedule
        ),
        ItemTabNavigasi(
            route = DestinasiAdminBooking.route,
            labelRes = R.string.tab_booking,
            ikonAktif = Icons.Rounded.CalendarMonth,
            ikonNonAktif = Icons.Outlined.CalendarMonth
        ),
        ItemTabNavigasi(
            route = DestinasiAdminPembayaran.route,
            labelRes = R.string.tab_pembayaran,
            ikonAktif = Icons.Rounded.Payments,
            ikonNonAktif = Icons.Outlined.Payments
        ),
        ItemTabNavigasi(
            route = DestinasiAdminProfil.route,
            labelRes = R.string.tab_profil,
            ikonAktif = Icons.Rounded.Person,
            ikonNonAktif = Icons.Outlined.Person
        )
    )

    val ruteTab = daftarTab.map { it.route }.toSet()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val tampilkanBottomBar = backStackEntry?.destination?.route in ruteTab

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        bottomBar = {
            if (tampilkanBottomBar) {
                BarNavigasiBawah(navController = navController, daftarTab = daftarTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiAdminLapangan.route,
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) },
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(DestinasiAdminLapangan.route) { entry ->
                val perluMuatUlang by entry.savedStateHandle
                    .getStateFlow(KEY_REFRESH_LAPANGAN, false)
                    .collectAsStateWithLifecycle()

                HalamanAdminLapangan(
                    perluMuatUlang = perluMuatUlang,
                    onSelesaiMuatUlang = {
                        entry.savedStateHandle[KEY_REFRESH_LAPANGAN] = false
                    },
                    onTambahLapangan = {
                        navController.navigate(DestinasiTambahLapangan.route)
                    },
                    onDetailLapangan = { idLapangan ->
                        navController.navigate(DestinasiDetailLapangan.buatRute(idLapangan))
                    },
                    onUbahLapangan = { idLapangan ->
                        navController.navigate(DestinasiEditLapangan.buatRute(idLapangan))
                    }
                )
            }
            composable(
                route = DestinasiDetailLapangan.routeDenganArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailLapangan.lapanganIdArg) {
                        type = NavType.IntType
                    }
                )
            ) { entry ->
                val lapanganId = entry.arguments?.getInt(DestinasiDetailLapangan.lapanganIdArg) ?: 0
                HalamanDetailLapangan(
                    lapanganId = lapanganId,
                    adalahAdmin = true,
                    onKembali = { navController.popBackStack() },
                    onUbahLapangan = { id ->
                        navController.navigate(DestinasiEditLapangan.buatRute(id))
                    }
                )
            }
            composable(DestinasiTambahLapangan.route) {
                HalamanFormLapangan(
                    lapanganId = null,
                    onKembali = { navController.popBackStack() },
                    onBerhasilSimpan = {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(KEY_REFRESH_LAPANGAN, true)
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = DestinasiEditLapangan.routeDenganArgs,
                arguments = listOf(
                    navArgument(DestinasiEditLapangan.lapanganIdArg) {
                        type = NavType.IntType
                    }
                )
            ) { entry ->
                val lapanganId = entry.arguments?.getInt(DestinasiEditLapangan.lapanganIdArg) ?: 0
                HalamanFormLapangan(
                    lapanganId = lapanganId,
                    onKembali = { navController.popBackStack() },
                    onBerhasilSimpan = {
                        navController.getBackStackEntry(DestinasiAdminLapangan.route)
                            .savedStateHandle[KEY_REFRESH_LAPANGAN] = true
                        navController.popBackStack()
                    }
                )
            }
            composable(DestinasiAdminSlot.route) {
                HalamanPlaceholderTab(
                    judul = stringResource(R.string.judul_admin_slot),
                    deskripsi = "Pengelolaan slot jadwal harian dan ketersediaan lapangan akan terhubung ke backend pada Modul Slot (REQ-14–REQ-16).",
                    ikon = Icons.Rounded.Schedule
                )
            }
            composable(DestinasiAdminBooking.route) {
                HalamanPlaceholderTab(
                    judul = stringResource(R.string.judul_admin_booking),
                    deskripsi = "Daftar seluruh booking pelanggan dan pembaruan status akan terhubung ke backend pada Modul Booking (REQ-17–REQ-21).",
                    ikon = Icons.Rounded.CalendarMonth
                )
            }
            composable(DestinasiAdminPembayaran.route) {
                HalamanPlaceholderTab(
                    judul = stringResource(R.string.judul_admin_pembayaran),
                    deskripsi = "Verifikasi bukti transfer dan konfirmasi pembayaran tunai akan terhubung ke backend pada Modul Pembayaran (REQ-22–REQ-26).",
                    ikon = Icons.Rounded.Payments
                )
            }
            composable(DestinasiAdminProfil.route) {
                HalamanProfil(
                    sesi = sesi,
                    sedangLogout = sedangLogout,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun BarNavigasiBawah(
    navController: NavHostController,
    daftarTab: List<ItemTabNavigasi>
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinasiAktif = backStackEntry?.destination

    Column {
        HorizontalDivider(thickness = 1.dp, color = BorderHairline)
        NavigationBar(
            containerColor = SurfaceWhite,
            tonalElevation = 0.dp
        ) {
            daftarTab.forEach { tab ->
                val terpilih = destinasiAktif?.hierarchy?.any { it.route == tab.route } == true
                val label = stringResource(tab.labelRes)
                NavigationBarItem(
                    selected = terpilih,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (terpilih) tab.ikonAktif else tab.ikonNonAktif,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = EmeraldTint,
                        unselectedIconColor = SlateMuted,
                        unselectedTextColor = SlateMuted
                    )
                )
            }
        }
    }
}