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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
import com.example.lapanganku.uicontroller.route.DestinasiLogin
import com.example.lapanganku.uicontroller.route.DestinasiProfilPelanggan
import com.example.lapanganku.uicontroller.route.DestinasiRegister
import com.example.lapanganku.view.HalamanLogin
import com.example.lapanganku.view.HalamanPlaceholderTab
import com.example.lapanganku.view.HalamanProfil
import com.example.lapanganku.view.HalamanRegister
import com.example.lapanganku.view.HalamanSplash
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.SesiViewModel
import com.example.lapanganku.viewmodel.StatusSesi

private data class ItemTabNavigasi(
    val route: String,
    val labelRes: Int,
    val ikonAktif: ImageVector,
    val ikonNonAktif: ImageVector
)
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