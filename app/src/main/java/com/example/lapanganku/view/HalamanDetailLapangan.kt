package com.example.lapanganku.view

import android.widget.Toast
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.modeldata.DataUlasan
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
import com.example.lapanganku.viewmodel.BuatBookingViewModel
import com.example.lapanganku.viewmodel.DetailLapanganViewModel
import com.example.lapanganku.viewmodel.FormUlasanViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.formatJam
import com.example.lapanganku.viewmodel.formatRupiah
import com.example.lapanganku.viewmodel.formatTanggal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanDetailLapangan(
    lapanganId: Int,
    adalahAdmin: Boolean,
    userIdSaatIni: Int = 0,
    onKembali: () -> Unit,
    onUbahLapangan: ((Int) -> Unit)? = null,
    onBookingBerhasil: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DetailLapanganViewModel = viewModel(factory = PenyediaViewModel.Factory),
    buatBookingViewModel: BuatBookingViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formUlasanViewModel: FormUlasanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookingState by buatBookingViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }
    var tampilkanSheetBooking by rememberSaveable { mutableStateOf(false) }
    var tampilkanSheetEditUlasan by rememberSaveable { mutableStateOf(false) }
    var ulasanUntukDihapus by remember { mutableStateOf<DataUlasan?>(null) }

    LaunchedEffect(lapanganId) {
        viewModel.muatDetail(lapanganId)
    }

    LaunchedEffect(bookingState.konflikSlot) {
        if (bookingState.konflikSlot) {
            viewModel.muatSlot()
        }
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
            val slotDipilih = uiState.slotTerpilih

            when {
                adalahAdmin && data != null && onUbahLapangan != null -> {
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

                !adalahAdmin && data != null && slotDipilih != null -> {
                    Surface(color = SurfaceWhite) {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            HorizontalDivider(color = BorderHairline)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(SpasiLapangan.lg),
                                verticalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Slot Terpilih",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted
                                        )
                                        Text(
                                            text = "${formatTanggal(slotDipilih.tanggal)} · ${formatJam(slotDipilih.jamMulai)}–${formatJam(slotDipilih.jamSelesai)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SlateInk
                                        )
                                    }
                                    Text(
                                        text = formatRupiah(slotDipilih.harga),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                }

                                TombolUtama(
                                    teks = "Pesan Slot Ini",
                                    onClick = {
                                        buatBookingViewModel.siapkan(data, slotDipilih)
                                        tampilkanSheetBooking = true
                                    },
                                    ikon = Icons.Rounded.CalendarMonth
                                )
                            }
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

                        // Kartu Jadwal & Slot Tersedia (REQ-14, REQ-16)
                        KartuPermukaan {
                            Column {
                                Text(
                                    text = "Jadwal & Slot Lapangan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SlateInk
                                )
                                Text(
                                    text = if (adalahAdmin) {
                                        "Pratinjau jadwal yang terdaftar untuk lapangan ini"
                                    } else {
                                        "Pilih tanggal & jam tersedia (maks. 92 hari ke depan)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(SpasiLapangan.md))

                            BarFilterTanggalCepat(
                                tanggalTerpilih = uiState.tanggalFilter,
                                onPilihTanggal = viewModel::pilihTanggalFilter,
                                onBukaKalender = { tampilkanKalender = true }
                            )

                            Spacer(modifier = Modifier.height(SpasiLapangan.md))

                            when {
                                uiState.sedangMemuatSlot -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = SpasiLapangan.xl),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = EmeraldPrimary,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                uiState.pesanErrorSlot != null -> {
                                    BannerPesan(
                                        pesan = uiState.pesanErrorSlot!!,
                                        jenis = JenisBanner.ERROR
                                    )
                                    Spacer(modifier = Modifier.height(SpasiLapangan.xs))
                                    TextButton(onClick = { viewModel.muatSlot() }) {
                                        Text(
                                            text = "Muat Ulang Slot",
                                            color = EmeraldPrimary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                uiState.daftarSlot.isEmpty() -> {
                                    Surface(
                                        color = SurfaceSubtle,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(SpasiLapangan.lg)
                                        ) {
                                            Text(
                                                text = "Belum ada slot jadwal",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = SlateInk
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (uiState.tanggalFilter != null) {
                                                    "Tidak ada jadwal untuk ${formatTanggal(uiState.tanggalFilter)}. Coba pilih tanggal lain."
                                                } else {
                                                    "Admin belum menambahkan jadwal untuk lapangan ini."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SlateSecondary
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                                    ) {
                                        uiState.daftarSlot.forEach { slot ->
                                            KartuSlotPelanggan(
                                                slot = slot,
                                                terpilih = uiState.slotTerpilih?.id == slot.id,
                                                bisaDipilih = !adalahAdmin,
                                                onClick = { viewModel.pilihSlot(slot) }
                                            )
                                        }
                                    }
                                }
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

                        // Kartu Ulasan & Rating Pelanggan (REQ-28, REQ-29, REQ-30)
                        KartuPermukaan {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ulasan & Rating",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SlateInk
                                    )
                                    Text(
                                        text = if (adalahAdmin) {
                                            "Pantau dan moderasi ulasan pelanggan"
                                        } else {
                                            "Tulis ulasan dari tab Booking setelah sesi selesai"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted
                                    )
                                }
                                BarisRating(
                                    rataRataRating = lapangan.rataRataRating,
                                    totalUlasan = lapangan.totalUlasan,
                                    latarPill = true
                                )
                            }

                            Spacer(modifier = Modifier.height(SpasiLapangan.md))

                            BarPencarianLapangan(
                                query = uiState.queryUlasan,
                                onQueryChange = viewModel::updateQueryUlasan,
                                onCari = viewModel::cariUlasan,
                                onBersihkan = viewModel::bersihkanPencarianUlasan,
                                placeholder = "Cari komentar atau nama pengulas..."
                            )

                            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

                            BarFilterRatingUlasan(
                                ratingTerpilih = uiState.filterRating,
                                onPilihRating = viewModel::pilihFilterRating
                            )

                            uiState.pesanAksiUlasan?.let { pesan ->
                                Spacer(modifier = Modifier.height(SpasiLapangan.md))
                                BannerPesan(
                                    pesan = pesan,
                                    jenis = if (uiState.aksiUlasanGagal) JenisBanner.ERROR else JenisBanner.SUKSES
                                )
                            }

                            Spacer(modifier = Modifier.height(SpasiLapangan.md))

                            when {
                                uiState.sedangMemuatUlasan && uiState.daftarUlasan.isEmpty() -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = SpasiLapangan.xl),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = EmeraldPrimary,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                uiState.pesanErrorUlasan != null && uiState.daftarUlasan.isEmpty() -> {
                                    BannerPesan(
                                        pesan = uiState.pesanErrorUlasan!!,
                                        jenis = JenisBanner.ERROR
                                    )
                                    Spacer(modifier = Modifier.height(SpasiLapangan.xs))
                                    TextButton(onClick = { viewModel.muatUlasan(resetHalaman = true) }) {
                                        Text(
                                            text = "Muat Ulang Ulasan",
                                            color = EmeraldPrimary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                uiState.daftarUlasan.isEmpty() -> {
                                    Surface(
                                        color = SurfaceSubtle,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(SpasiLapangan.lg)
                                        ) {
                                            Text(
                                                text = "Belum ada ulasan",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = SlateInk
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (uiState.filterRating != null || uiState.queryUlasan.isNotBlank()) {
                                                    "Tidak ada ulasan yang cocok dengan filter saat ini."
                                                } else {
                                                    "Jadilah yang pertama memberikan ulasan setelah bermain di lapangan ini."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SlateSecondary
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                                    ) {
                                        uiState.daftarUlasan.forEach { ulasan ->
                                            KartuUlasan(
                                                ulasan = ulasan,
                                                adalahMilikSendiri = !adalahAdmin && userIdSaatIni > 0 && ulasan.userId == userIdSaatIni,
                                                adalahAdmin = adalahAdmin,
                                                onUbah = {
                                                    viewModel.bersihkanPesanAksiUlasan()
                                                    formUlasanViewModel.siapkanUbah(
                                                        ulasanId = ulasan.id,
                                                        namaLapangan = lapangan.nama,
                                                        ratingAwal = ulasan.rating,
                                                        komentarAwal = ulasan.komentar
                                                    )
                                                    tampilkanSheetEditUlasan = true
                                                },
                                                onHapus = {
                                                    viewModel.bersihkanPesanAksiUlasan()
                                                    ulasanUntukDihapus = ulasan
                                                }
                                            )
                                        }

                                        if (uiState.halamanUlasan < uiState.totalHalamanUlasan) {
                                            Spacer(modifier = Modifier.height(SpasiLapangan.xs))
                                            if (uiState.sedangMuatLanjutanUlasan) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = SpasiLapangan.sm),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = EmeraldPrimary,
                                                        strokeWidth = 2.5.dp,
                                                        modifier = Modifier.size(26.dp)
                                                    )
                                                }
                                            } else {
                                                TombolSekunder(
                                                    teks = "Muat Ulasan Lainnya",
                                                    onClick = { viewModel.muatUlasan(resetHalaman = false) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilkanKalender) {
        DialogPilihTanggalSlot(
            tanggalAwal = uiState.tanggalFilter,
            batasiRentang92Hari = !adalahAdmin,
            onPilihTanggal = { tanggalBaru ->
                tampilkanKalender = false
                viewModel.pilihTanggalFilter(tanggalBaru)
            },
            onBatal = { tampilkanKalender = false }
        )
    }

    if (tampilkanSheetBooking) {
        SheetKonfirmasiBooking(
            viewModel = buatBookingViewModel,
            onTutup = {
                tampilkanSheetBooking = false
                buatBookingViewModel.bersihkan()
            },
            onBerhasil = { booking, pesan ->
                tampilkanSheetBooking = false
                buatBookingViewModel.bersihkan()
                Toast.makeText(
                    context,
                    "$pesan (${booking.kodeBooking})",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.muatSlot()
                onBookingBerhasil()
            }
        )
    }

    if (tampilkanSheetEditUlasan) {
        SheetFormUlasan(
            viewModel = formUlasanViewModel,
            onTutup = {
                tampilkanSheetEditUlasan = false
                formUlasanViewModel.bersihkan()
            },
            onBerhasil = { pesan ->
                tampilkanSheetEditUlasan = false
                formUlasanViewModel.bersihkan()
                Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                viewModel.tampilkanPesanSuksesUlasan(pesan)
                viewModel.muatUlangSetelahUlasan()
            }
        )
    }

    ulasanUntukDihapus?.let { target ->
        val namaTarget = target.user?.nama?.takeIf { it.isNotBlank() } ?: "pelanggan ini"
        DialogKonfirmasi(
            judul = if (adalahAdmin) "Hapus Ulasan (Moderasi)" else "Hapus Ulasan",
            pesan = if (adalahAdmin) {
                "Yakin ingin menghapus ulasan dari $namaTarget? Rata-rata rating lapangan akan dihitung ulang secara otomatis."
            } else {
                "Yakin ingin menghapus ulasan Anda? Rata-rata rating lapangan akan diperbarui otomatis."
            },
            labelKonfirmasi = "Hapus",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                val idTarget = target.id
                ulasanUntukDihapus = null
                viewModel.hapusUlasan(idTarget) { pesan ->
                    Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
                }
            },
            onBatal = { ulasanUntukDihapus = null }
        )
    }
}