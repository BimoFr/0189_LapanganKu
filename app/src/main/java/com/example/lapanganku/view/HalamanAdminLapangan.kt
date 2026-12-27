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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DaftarLapanganViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdminLapangan(
    perluMuatUlang: Boolean,
    onSelesaiMuatUlang: () -> Unit,
    onTambahLapangan: () -> Unit,
    onDetailLapangan: (Int) -> Unit,
    onUbahLapangan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarLapanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var lapanganUntukDihapus by remember { mutableStateOf<DataLapangan?>(null) }

    LaunchedEffect(perluMuatUlang) {
        if (perluMuatUlang) {
            viewModel.muatLapangan(resetHalaman = true)
            onSelesaiMuatUlang()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.judul_admin_lapangan),
                canNavigateBack = false,
                actions = {
                    IconButton(
                        onClick = { viewModel.muatLapangan(resetHalaman = true) },
                        enabled = !uiState.sedangMemuat
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambahLapangan,
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = MaterialTheme.shapes.large
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.judul_tambah_lapangan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(innerPadding)
        ) {
            // Bar Pencarian & Filter
            Surface(
                color = SurfaceWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpasiLapangan.lg)
                ) {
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
                        judul = "Belum ada data lapangan",
                        pesan = "Tekan tombol + di kanan bawah untuk menambahkan lapangan baru."
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = SpasiLapangan.lg,
                            end = SpasiLapangan.lg,
                            top = SpasiLapangan.lg,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar Lapangan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SlateInk
                                )
                                Text(
                                    text = "Total ${uiState.totalData} data",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateMuted
                                )
                            }
                        }

                        uiState.pesanAksi?.let { pesan ->
                            item {
                                BannerPesan(
                                    pesan = pesan,
                                    jenis = if (uiState.aksiGagal) JenisBanner.ERROR else JenisBanner.SUKSES
                                )
                            }
                        }

                        items(
                            items = uiState.daftarLapangan,
                            key = { it.id }
                        ) { lapangan ->
                            KartuLapanganAdmin(
                                lapangan = lapangan,
                                onDetail = { onDetailLapangan(lapangan.id) },
                                onUbah = { onUbahLapangan(lapangan.id) },
                                onHapus = {
                                    viewModel.bersihkanPesanAksi()
                                    lapanganUntukDihapus = lapangan
                                }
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

    lapanganUntukDihapus?.let { target ->
        DialogKonfirmasi(
            judul = "Hapus Lapangan",
            pesan = "Apakah Anda yakin ingin menghapus \"${target.nama}\"? Tindakan ini akan ditolak otomatis jika masih terdapat booking aktif.",
            labelKonfirmasi = "Hapus",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                val idTarget = target.id
                lapanganUntukDihapus = null
                viewModel.hapusLapangan(idTarget)
            },
            onBatal = { lapanganUntukDihapus = null }
        )
    }
}