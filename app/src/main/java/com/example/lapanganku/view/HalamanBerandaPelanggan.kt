package com.example.lapanganku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceSubtle
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DaftarLapanganViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@Composable
fun HalamanBerandaPelanggan(
    namaPengguna: String,
    onPilihLapangan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarLapanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val namaDepan = namaPengguna.trim().substringBefore(" ").ifBlank { "Pemain" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundOffWhite)
    ) {
        // Header Beranda Bersih
        Surface(
            color = SurfaceWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = SpasiLapangan.lg,
                        end = SpasiLapangan.lg,
                        top = SpasiLapangan.md,
                        bottom = SpasiLapangan.lg
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Halo, $namaDepan",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SlateInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Siap main futsal atau badminton hari ini?",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateSecondary
                        )
                    }

                    Surface(
                        color = SurfaceSubtle,
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { viewModel.muatLapangan(resetHalaman = true) },
                            enabled = !uiState.sedangMemuat
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat ulang daftar lapangan",
                                tint = SlateInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                BarPencarianLapangan(
                    query = uiState.query,
                    onQueryChange = viewModel::updateQuery,
                    onCari = viewModel::cariLapangan,
                    onBersihkan = viewModel::bersihkanPencarian
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                BarFilterJenisLapangan(
                    jenisTerpilih = uiState.filterJenis,
                    onPilihJenis = viewModel::pilihFilterJenis
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = BorderHairline)

        // Konten Daftar Lapangan
        when {
            uiState.sedangMemuat && uiState.daftarLapangan.isEmpty() -> {
                LayarMemuat()
            }

            uiState.pesanError != null && uiState.daftarLapangan.isEmpty() -> {
                LayarError(
                    pesan = uiState.pesanError!!,
                    onCobaLagi = { viewModel.muatLapangan(resetHalaman = true) }
                )
            }

            uiState.daftarLapangan.isEmpty() -> {
                LayarKosong(
                    judul = "Lapangan tidak ditemukan",
                    pesan = if (uiState.query.isNotBlank() || uiState.filterJenis != null) {
                        "Coba ubah kata kunci pencarian atau pilih kategori olahraga lain."
                    } else {
                        "Belum ada lapangan aktif yang tersedia saat ini."
                    }
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(SpasiLapangan.lg),
                    verticalArrangement = Arrangement.spacedBy(SpasiLapangan.lg)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (uiState.filterJenis) {
                                    "futsal" -> "Lapangan Futsal"
                                    "badminton" -> "Lapangan Badminton"
                                    else -> "Rekomendasi Lapangan"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateInk
                            )
                            Text(
                                text = "${uiState.totalData} lapangan",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                        }
                    }

                    uiState.pesanAksi?.let { pesan ->
                        item {
                            BannerPesan(
                                pesan = pesan,
                                jenis = if (uiState.aksiGagal) JenisBanner.ERROR else JenisBanner.INFO
                            )
                        }
                    }

                    items(
                        items = uiState.daftarLapangan,
                        key = { it.id }
                    ) { lapangan ->
                        KartuLapanganPelanggan(
                            lapangan = lapangan,
                            onClick = { onPilihLapangan(lapangan.id) }
                        )
                    }

                    if (uiState.halamanSaatIni < uiState.totalHalaman) {
                        item {
                            if (uiState.sedangMuatLanjutan) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = SpasiLapangan.sm),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            } else {
                                TombolSekunder(
                                    teks = "Muat Lebih Banyak",
                                    onClick = { viewModel.muatLapangan(resetHalaman = false) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}