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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DaftarBookingViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.formatLabelStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdminBooking(
    modifier: Modifier = Modifier,
    viewModel: DaftarBookingViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var aksiStatusTerpilih by remember { mutableStateOf<Pair<DataBooking, String>?>(null) }
    var bookingUntukDihapus by remember { mutableStateOf<DataBooking?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.judul_admin_booking),
                canNavigateBack = false,
                actions = {
                    IconButton(
                        onClick = { viewModel.muatBooking(resetHalaman = true) },
                        enabled = !uiState.sedangMemuat
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang booking"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(innerPadding)
        ) {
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
                        onCari = viewModel::cariBooking,
                        onBersihkan = viewModel::bersihkanPencarian,
                        placeholder = "Cari kode booking atau nama pelanggan..."
                    )
                    Spacer(modifier = Modifier.height(SpasiLapangan.md))
                    BarFilterStatusBooking(
                        statusTerpilih = uiState.filterStatus,
                        onPilihStatus = viewModel::pilihFilterStatus
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderHairline)

            when {
                uiState.sedangMemuat && uiState.daftarBooking.isEmpty() -> {
                    LayarMemuat()
                }

                uiState.pesanError != null && uiState.daftarBooking.isEmpty() -> {
                    LayarError(
                        pesan = uiState.pesanError!!,
                        onCobaLagi = { viewModel.muatBooking(resetHalaman = true) }
                    )
                }

                uiState.daftarBooking.isEmpty() -> {
                    LayarKosong(
                        judul = "Belum ada data booking",
                        pesan = "Booking dari pelanggan akan tampil di halaman ini."
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(SpasiLapangan.lg),
                        verticalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar Booking",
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
                            items = uiState.daftarBooking,
                            key = { it.id }
                        ) { booking ->
                            KartuBookingAdmin(
                                booking = booking,
                                onUbahStatus = { statusTarget ->
                                    viewModel.bersihkanPesanAksi()
                                    aksiStatusTerpilih = booking to statusTarget
                                },
                                onHapus = {
                                    viewModel.bersihkanPesanAksi()
                                    bookingUntukDihapus = booking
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
                                        onClick = { viewModel.muatBooking(resetHalaman = false) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    aksiStatusTerpilih?.let { (target, statusBaru) ->
        val adalahBatal = statusBaru == "dibatalkan"
        val pesanKonfirmasi = if (adalahBatal) {
            "Yakin ingin membatalkan booking ${target.kodeBooking}? Slot jadwal akan otomatis dipulihkan menjadi tersedia."
        } else {
            "Ubah status booking ${target.kodeBooking} menjadi \"${formatLabelStatus(statusBaru)}\"?"
        }

        DialogKonfirmasi(
            judul = "Perbarui Status Booking",
            pesan = pesanKonfirmasi,
            labelKonfirmasi = if (adalahBatal) "Batalkan" else "Ya, Ubah",
            labelBatal = stringResource(R.string.batal),
            destruktif = adalahBatal,
            onKonfirmasi = {
                aksiStatusTerpilih = null
                viewModel.ubahStatusBookingAdmin(target.id, statusBaru)
            },
            onBatal = { aksiStatusTerpilih = null }
        )
    }

    bookingUntukDihapus?.let { target ->
        DialogKonfirmasi(
            judul = "Hapus Data Booking",
            pesan = "Hapus permanen data booking ${target.kodeBooking}? Tindakan ini tidak dapat dibatalkan.",
            labelKonfirmasi = "Hapus",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                val idTarget = target.id
                bookingUntukDihapus = null
                viewModel.hapusBookingAdmin(idTarget)
            },
            onBatal = { bookingUntukDihapus = null }
        )
    }
}