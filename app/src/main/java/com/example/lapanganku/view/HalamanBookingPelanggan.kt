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
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.DaftarBookingViewModel
import com.example.lapanganku.viewmodel.FormUlasanViewModel
import com.example.lapanganku.viewmodel.KirimPembayaranViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBookingPelanggan(
    modifier: Modifier = Modifier,
    viewModel: DaftarBookingViewModel = viewModel(factory = PenyediaViewModel.Factory),
    kirimPembayaranViewModel: KirimPembayaranViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formUlasanViewModel: FormUlasanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var bookingEditCatatan by remember { mutableStateOf<DataBooking?>(null) }
    var bookingUntukBatal by remember { mutableStateOf<DataBooking?>(null) }
    var bookingHapusPembayaran by remember { mutableStateOf<DataBooking?>(null) }
    var tampilkanSheetBayar by rememberSaveable { mutableStateOf(false) }
    var tampilkanSheetUlasan by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = "Booking Saya",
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
                        placeholder = "Cari kode booking (mis. BK-2026...)..."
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
                        judul = "Belum ada riwayat booking",
                        pesan = "Pilih lapangan dan slot jadwal di tab Beranda untuk mulai memesan."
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
                                    text = "Riwayat Pemesanan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SlateInk
                                )
                                Text(
                                    text = "${uiState.totalData} booking",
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
                            val namaLapangan = booking.slot?.lapangan?.nama ?: "Lapangan"
                            KartuBookingPelanggan(
                                booking = booking,
                                onUbahCatatan = {
                                    viewModel.bersihkanErrorCatatan()
                                    bookingEditCatatan = booking
                                },
                                onBatalkan = {
                                    viewModel.bersihkanPesanAksi()
                                    bookingUntukBatal = booking
                                },
                                onBayar = {
                                    viewModel.bersihkanPesanAksi()
                                    kirimPembayaranViewModel.siapkan(booking)
                                    tampilkanSheetBayar = true
                                },
                                onHapusPembayaran = {
                                    viewModel.bersihkanPesanAksi()
                                    bookingHapusPembayaran = booking
                                },
                                onUlas = {
                                    viewModel.bersihkanPesanAksi()
                                    formUlasanViewModel.siapkanTambah(
                                        bookingId = booking.id,
                                        kodeBooking = booking.kodeBooking,
                                        namaLapangan = namaLapangan
                                    )
                                    tampilkanSheetUlasan = true
                                },
                                onUbahUlasan = booking.ulasan?.let { ulasanLama ->
                                    {
                                        viewModel.bersihkanPesanAksi()
                                        formUlasanViewModel.siapkanUbah(
                                            ulasanId = ulasanLama.id,
                                            namaLapangan = namaLapangan,
                                            ratingAwal = ulasanLama.rating,
                                            komentarAwal = ulasanLama.komentar,
                                            subjudul = booking.kodeBooking
                                        )
                                        tampilkanSheetUlasan = true
                                    }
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

    if (tampilkanSheetBayar) {
        SheetKirimPembayaran(
            viewModel = kirimPembayaranViewModel,
            onTutup = {
                tampilkanSheetBayar = false
                kirimPembayaranViewModel.bersihkan()
            },
            onBerhasil = { pesan ->
                tampilkanSheetBayar = false
                kirimPembayaranViewModel.bersihkan()
                Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                viewModel.tampilkanPesanSukses(pesan)
                viewModel.muatBooking(resetHalaman = true)
            }
        )
    }

    if (tampilkanSheetUlasan) {
        SheetFormUlasan(
            viewModel = formUlasanViewModel,
            onTutup = {
                tampilkanSheetUlasan = false
                formUlasanViewModel.bersihkan()
            },
            onBerhasil = { pesan ->
                tampilkanSheetUlasan = false
                formUlasanViewModel.bersihkan()
                Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                viewModel.tampilkanPesanSukses(pesan)
                viewModel.muatBooking(resetHalaman = true)
            }
        )
    }

    bookingEditCatatan?.let { target ->
        DialogUbahCatatanBooking(
            kodeBooking = target.kodeBooking,
            catatanAwal = target.catatan.orEmpty(),
            sedangMenyimpan = uiState.sedangMenyimpanCatatan,
            pesanError = uiState.errorCatatanDialog,
            onSimpan = { catatanBaru ->
                viewModel.ubahCatatan(target.id, catatanBaru) { pesan ->
                    bookingEditCatatan = null
                    Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                }
            },
            onBatal = { bookingEditCatatan = null }
        )
    }

    bookingUntukBatal?.let { target ->
        DialogKonfirmasi(
            judul = "Batalkan Booking",
            pesan = "Yakin ingin membatalkan booking ${target.kodeBooking}? Slot jadwal akan otomatis kembali tersedia untuk pelanggan lain.",
            labelKonfirmasi = "Ya, Batalkan",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                val idTarget = target.id
                bookingUntukBatal = null
                viewModel.batalkanBookingPelanggan(idTarget)
            },
            onBatal = { bookingUntukBatal = null }
        )
    }

    bookingHapusPembayaran?.let { target ->
        val pembayaranId = target.pembayaran?.id ?: 0
        DialogKonfirmasi(
            judul = "Batalkan Pembayaran",
            pesan = "Hapus bukti pembayaran untuk ${target.kodeBooking}? Status booking akan kembali ke Menunggu Pembayaran agar Anda bisa mengirim ulang.",
            labelKonfirmasi = "Ya, Hapus",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                bookingHapusPembayaran = null
                if (pembayaranId > 0) {
                    kirimPembayaranViewModel.hapusPembayaranMenunggu(pembayaranId) { berhasil, pesan ->
                        Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                        if (berhasil) {
                            viewModel.tampilkanPesanSukses(pesan)
                            viewModel.muatBooking(resetHalaman = true)
                        }
                    }
                }
            },
            onBatal = { bookingHapusPembayaran = null }
        )
    }
}