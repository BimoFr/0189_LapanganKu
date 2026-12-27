package com.example.lapanganku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lapanganku.R
import com.example.lapanganku.repositori.SesiPengguna
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldContainer
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.EmeraldTint
import com.example.lapanganku.ui.theme.OnEmeraldContainer
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceSubtle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfil(
    sesi: SesiPengguna,
    sedangLogout: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilkanDialogLogout by rememberSaveable { mutableStateOf(false) }
    val adalahAdmin = sesi.role.equals("admin", ignoreCase = true)

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.tab_profil),
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(SpasiLapangan.lg),
            verticalArrangement = Arrangement.spacedBy(SpasiLapangan.lg)
        ) {
            // Kartu Header Akun
            KartuPermukaan(paddingIsi = PaddingValues(SpasiLapangan.xl)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = EmeraldContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = buatInisialNama(sesi.nama),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(SpasiLapangan.lg))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sesi.nama.ifBlank { "-" },
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = if (adalahAdmin) EmeraldTint else SurfaceSubtle,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (adalahAdmin) EmeraldPrimary else SlateSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (adalahAdmin) "Administrator" else "Pelanggan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (adalahAdmin) OnEmeraldContainer else SlateSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Kartu Informasi Detail
            KartuPermukaan {
                Text(
                    text = "Informasi Akun",
                    style = MaterialTheme.typography.titleSmall,
                    color = SlateSecondary
                )
                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                BarisInfoProfil(
                    ikon = Icons.Rounded.Email,
                    label = stringResource(R.string.email),
                    nilai = sesi.email.ifBlank { "-" }
                )
                HorizontalDivider(
                    color = BorderHairline,
                    modifier = Modifier.padding(vertical = SpasiLapangan.md)
                )
                BarisInfoProfil(
                    ikon = Icons.Rounded.Phone,
                    label = stringResource(R.string.no_hp),
                    nilai = sesi.noHp.ifBlank { "-" }
                )
                HorizontalDivider(
                    color = BorderHairline,
                    modifier = Modifier.padding(vertical = SpasiLapangan.md)
                )
                BarisInfoProfil(
                    ikon = Icons.Rounded.Badge,
                    label = "Peran Akun",
                    nilai = if (adalahAdmin) "Admin Pengelola" else "Pelanggan"
                )
            }

            // Tombol Logout dengan Konfirmasi
            TombolDestruktif(
                teks = stringResource(R.string.logout),
                onClick = { tampilkanDialogLogout = true },
                sedangMemuat = sedangLogout,
                ikon = Icons.AutoMirrored.Rounded.Logout
            )
        }
    }

    if (tampilkanDialogLogout) {
        DialogKonfirmasi(
            judul = stringResource(R.string.perhatian),
            pesan = stringResource(R.string.tanya_logout),
            labelKonfirmasi = stringResource(R.string.logout),
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                tampilkanDialogLogout = false
                onLogout()
            },
            onBatal = { tampilkanDialogLogout = false }
        )
    }
}

@Composable
private fun BarisInfoProfil(
    ikon: ImageVector,
    label: String,
    nilai: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = SurfaceSubtle,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = SlateSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(SpasiLapangan.md))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = nilai,
                style = MaterialTheme.typography.bodyLarge,
                color = SlateInk
            )
        }
    }
}

private fun buatInisialNama(nama: String): String {
    val kata = nama.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        kata.isEmpty() -> "U"
        kata.size == 1 -> kata.first().take(2).uppercase()
        else -> "${kata.first().first()}${kata.last().first()}".uppercase()
    }
}