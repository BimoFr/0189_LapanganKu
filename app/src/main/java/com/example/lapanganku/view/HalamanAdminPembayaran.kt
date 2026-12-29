package com.example.lapanganku.view

import android.widget.Toast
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.modeldata.DataPembayaran
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DaftarPembayaranViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdminPembayaran(
    modifier: Modifier = Modifier,
    viewModel: DaftarPembayaranViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var urlBuktiPreview by rememberSaveable { mutableStateOf<String?>(null) }
    var pembayaranUntukTerima by remember { mutableStateOf<DataPembayaran?>(null) }
    var pembayaranUntukTolak by remember { mutableStateOf<DataPembayaran?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.judul_admin_pembayaran),
                canNavigateBack = false,
                actions = {
                    IconButton(
                        onClick = { viewModel.muatPembayaran(resetHalaman = true) },
                        enabled = !uiState.sedangMemuat
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang pembayaran"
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
                        onCari = viewModel::cariPembayaran,
                        onBersihkan = viewModel::bersihkanPencarian,
                        placeholder = "Cari kode booking atau nama pelanggan..."
                    )
                    Spacer(modifier = Modifier.height(SpasiLapangan.md))
                    BarFilterStatusPembayaran(
                        statusTerpilih = uiState.filterStatus,
                        onPilihStatus = viewModel::pilihFilterStatus
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderHairline)

            when {
                uiState.sedangMemuat && uiState.daftarPembayaran.isEmpty() -> {
                    LayarMemuat()
                }

                uiState.pesanError != null && uiState.daftarPembayaran.isEmpty() -> {
                    LayarError(
                        pesan = uiState.pesanError!!,
                        onCobaLagi = { viewModel.muatPembayaran(resetHalaman = true) }
                    )
                }

                uiState.daftarPembayaran.isEmpty() -> {
                    LayarKosong(
                        judul = "Belum ada data pembayaran",
                        pesan = "Pembayaran dari pelanggan akan tampil di halaman ini untuk diverifikasi."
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
                                    text = "Daftar Pembayaran",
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
                            items = uiState.daftarPembayaran,
                            key = { it.id }
                        ) { pembayaran ->
                            KartuPembayaranAdmin(
                                pembayaran = pembayaran,
                                onLihatBukti = { url -> urlBuktiPreview = url },
                                onTerima = {
                                    viewModel.bersihkanPesanAksi()
                                    pembayaranUntukTerima = pembayaran
                                },
                                onTolak = {
                                    viewModel.bersihkanPesanAksi()
                                    viewModel.bersihkanErrorAlasan()
                                    pembayaranUntukTolak = pembayaran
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
                                        onClick = { viewModel.muatPembayaran(resetHalaman = false) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    urlBuktiPreview?.let { url ->
        DialogPreviewBuktiTransfer(
            urlGambar = url,
            onTutup = { urlBuktiPreview = null }
        )
    }

    pembayaranUntukTerima?.let { target ->
        val kode = target.booking?.kodeBooking ?: "Booking #${target.bookingId}"
        DialogKonfirmasi(
            judul = "Terima Pembayaran",
            pesan = "Verifikasi pembayaran untuk $kode? Status booking akan otomatis berubah menjadi Dikonfirmasi.",
            labelKonfirmasi = "Ya, Terima",
            labelBatal = stringResource(R.string.batal),
            destruktif = false,
            onKonfirmasi = {
                val idTarget = target.id
                pembayaranUntukTerima = null
                viewModel.verifikasi(idTarget, "terverifikasi") { pesan ->
                    Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                }
            },
            onBatal = { pembayaranUntukTerima = null }
        )
    }

    pembayaranUntukTolak?.let { target ->
        val kode = target.booking?.kodeBooking ?: "Booking #${target.bookingId}"
        DialogTolakPembayaran(
            kodeBooking = kode,
            sedangMemproses = uiState.sedangVerifikasi,
            pesanError = uiState.errorAlasanTolak,
            onKonfirmasiTolak = { alasan ->
                viewModel.verifikasi(target.id, "ditolak", alasan) { pesan ->
                    pembayaranUntukTolak = null
                    Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                }
            },
            onBatal = { pembayaranUntukTolak = null }
        )
    }
}