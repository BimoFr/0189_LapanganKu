package com.example.lapanganku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.repositori.KonfigurasiApi
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceSubtle
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DetailLapanganViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.formatRupiah

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanDetailLapangan(
    lapanganId: Int,
    adalahAdmin: Boolean,
    onKembali: () -> Unit,
    onUbahLapangan: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: DetailLapanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(lapanganId) {
        viewModel.muatDetail(lapanganId)
    }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.judul_detail_lapangan),
                canNavigateBack = true,
                navigateUp = onKembali,
                actions = {
                    IconButton(
                        onClick = { viewModel.muatUlang() },
                        enabled = !uiState.sedangMemuat
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang detail"
                        )
                    }
                }
            )
        },
        bottomBar = {
            val data = uiState.lapangan
            if (adalahAdmin && data != null && onUbahLapangan != null) {
                Surface(color = SurfaceWhite) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = BorderHairline)
                        Box(modifier = Modifier.padding(SpasiLapangan.lg)) {
                            TombolUtama(
                                teks = stringResource(R.string.judul_edit_lapangan),
                                onClick = { onUbahLapangan(data.id) },
                                ikon = Icons.Rounded.Edit
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.sedangMemuat && uiState.lapangan == null -> {
                LayarMemuat(modifier = Modifier.padding(innerPadding))
            }

            uiState.pesanError != null && uiState.lapangan == null -> {
                LayarError(
                    pesan = uiState.pesanError!!,
                    onCobaLagi = { viewModel.muatUlang() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.lapangan != null -> {
                val lapangan = uiState.lapangan!!
                val urlFoto = KonfigurasiApi.buatUrlGambar(lapangan.foto)
                val daftarFasilitas = lapangan.fasilitas
                    .orEmpty()
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundOffWhite)
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Foto Lapangan Besar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(236.dp)
                    ) {
                        GambarLapangan(
                            modelGambar = urlFoto,
                            jenis = lapangan.jenis,
                            deskripsiKonten = lapangan.nama,
                            modifier = Modifier.fillMaxSize()
                        )

                        LencanaJenisOlahraga(
                            jenis = lapangan.jenis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(SpasiLapangan.lg)
                        )

                        if (adalahAdmin) {
                            LencanaStatus(
                                status = lapangan.status,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(SpasiLapangan.lg)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpasiLapangan.lg),
                        verticalArrangement = Arrangement.spacedBy(SpasiLapangan.lg)
                    ) {
                        // Kartu Ringkasan Utama
                        KartuPermukaan {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = lapangan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SlateInk,
                                    modifier = Modifier.weight(1f)
                                )
                                BarisRating(
                                    rataRataRating = lapangan.rataRataRating,
                                    totalUlasan = lapangan.totalUlasan,
                                    latarPill = true
                                )
                            }

                            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = SlateMuted,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Text(
                                    text = lapangan.lokasi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(SpasiLapangan.lg))
                            HorizontalDivider(color = BorderHairline)
                            Spacer(modifier = Modifier.height(SpasiLapangan.md))

                            Text(
                                text = "Tarif Sewa Standar",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = formatRupiah(lapangan.hargaPerJam),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = " / jam",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        // Kartu Fasilitas
                        KartuPermukaan {
                            Text(
                                text = "Fasilitas",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateInk
                            )
                            Spacer(modifier = Modifier.height(SpasiLapangan.md))
                            if (daftarFasilitas.isEmpty()) {
                                Text(
                                    text = "Belum ada rincian fasilitas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm),
                                    verticalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                                ) {
                                    daftarFasilitas.forEach { item ->
                                        Surface(
                                            color = SurfaceSubtle,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BorderHairline)
                                        ) {
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SlateInk,
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 6.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Kartu Deskripsi
                        KartuPermukaan {
                            Text(
                                text = "Deskripsi Lapangan",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateInk
                            )
                            Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                            Text(
                                text = lapangan.deskripsi?.takeIf { it.isNotBlank() }
                                    ?: "Belum ada deskripsi tambahan untuk lapangan ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateSecondary
                            )
                        }

                        // Informasi Kesiapan Modul Berikutnya (tanpa dummy data/tombol mati)
                        if (!adalahAdmin) {
                            BannerPesan(
                                pesan = "Pemilihan tanggal, slot jadwal tersedia, pemesanan (Booking), dan daftar ulasan akan tampil di halaman ini pada Modul Slot (REQ-14) dan Ulasan (REQ-28).",
                                jenis = JenisBanner.INFO
                            )
                        }
                    }
                }
            }
        }
    }
}