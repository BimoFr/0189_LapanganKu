package com.example.lapanganku.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.EmeraldTint
import com.example.lapanganku.ui.theme.ErrorMutedRed
import com.example.lapanganku.ui.theme.OnEmeraldContainer
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SurfaceSubtle
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.AdminSlotViewModel
import com.example.lapanganku.viewmodel.FormSlotViewModel
import com.example.lapanganku.viewmodel.MAKS_HARI_SLOT
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.formatJam
import com.example.lapanganku.viewmodel.formatRupiah
import com.example.lapanganku.viewmodel.formatTanggal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdminSlot(
    modifier: Modifier = Modifier,
    viewModel: AdminSlotViewModel = viewModel(factory = PenyediaViewModel.Factory),
    formViewModel: FormSlotViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var tampilkanPilihLapangan by rememberSaveable { mutableStateOf(false) }
    var tampilkanKalenderFilter by rememberSaveable { mutableStateOf(false) }
    var tampilkanSheetForm by rememberSaveable { mutableStateOf(false) }
    var slotUntukDihapus by remember { mutableStateOf<DataSlot?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(R.string.judul_admin_slot),
                canNavigateBack = false,
                actions = {
                    IconButton(
                        onClick = { viewModel.muatLapangan() },
                        enabled = !uiState.sedangMemuatLapangan && !uiState.sedangMemuatSlot
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang slot"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            val lapanganAktif = uiState.lapanganTerpilih
            if (lapanganAktif != null) {
                FloatingActionButton(
                    onClick = {
                        viewModel.bersihkanPesanAksi()
                        formViewModel.siapkanTambah(
                            lapanganId = lapanganAktif.id,
                            namaLapangan = lapanganAktif.nama,
                            hargaDefault = lapanganAktif.hargaPerJam
                        )
                        tampilkanSheetForm = true
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Slot Jadwal"
                    )
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.sedangMemuatLapangan && uiState.daftarLapangan.isEmpty() -> {
                LayarMemuat(modifier = Modifier.padding(innerPadding))
            }

            uiState.pesanErrorLapangan != null && uiState.daftarLapangan.isEmpty() -> {
                LayarError(
                    pesan = uiState.pesanErrorLapangan!!,
                    onCobaLagi = { viewModel.muatLapangan() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.daftarLapangan.isEmpty() -> {
                LayarKosong(
                    judul = "Belum ada lapangan",
                    pesan = "Tambahkan data lapangan terlebih dahulu pada tab Lapangan sebelum membuat slot jadwal.",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                val lapanganTerpilih = uiState.lapanganTerpilih

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundOffWhite)
                        .padding(innerPadding)
                ) {
                    // Header Pemilih Lapangan + Filter Slot
                    Surface(
                        color = SurfaceWhite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(SpasiLapangan.lg),
                            verticalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
                        ) {
                            if (lapanganTerpilih != null) {
                                PemilihLapanganSlot(
                                    lapangan = lapanganTerpilih,
                                    onClick = { tampilkanPilihLapangan = true }
                                )
                            }

                            BarPencarianLapangan(
                                query = uiState.queryJam,
                                onQueryChange = viewModel::updateQueryJam,
                                onCari = viewModel::cariSlot,
                                onBersihkan = viewModel::bersihkanPencarian,
                                placeholder = "Cari jam mulai atau selesai (mis. 19:00)..."
                            )

                            BarFilterTanggalCepat(
                                tanggalTerpilih = uiState.filterTanggal,
                                onPilihTanggal = viewModel::pilihFilterTanggal,
                                onBukaKalender = { tampilkanKalenderFilter = true }
                            )

                            BarFilterStatusSlot(
                                statusTerpilih = uiState.filterStatus,
                                onPilihStatus = viewModel::pilihFilterStatus
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = BorderHairline)

                    // Daftar Slot Jadwal
                    when {
                        uiState.sedangMemuatSlot && uiState.daftarSlot.isEmpty() -> {
                            LayarMemuat()
                        }

                        uiState.pesanErrorSlot != null && uiState.daftarSlot.isEmpty() -> {
                            LayarError(
                                pesan = uiState.pesanErrorSlot!!,
                                onCobaLagi = { viewModel.muatSlot(resetHalaman = true) }
                            )
                        }

                        uiState.daftarSlot.isEmpty() -> {
                            LayarKosong(
                                judul = "Belum ada slot jadwal",
                                pesan = "Tekan tombol + di kanan bawah untuk menambahkan jadwal baru pada lapangan ini."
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
                                            text = "Daftar Slot Jadwal",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SlateInk
                                        )
                                        Text(
                                            text = "Total ${uiState.totalData} slot",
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
                                    items = uiState.daftarSlot,
                                    key = { it.id }
                                ) { slot ->
                                    KartuSlotAdmin(
                                        slot = slot,
                                        onUbah = {
                                            viewModel.bersihkanPesanAksi()
                                            formViewModel.siapkanUbah(
                                                slot = slot,
                                                namaLapangan = lapanganTerpilih?.nama.orEmpty()
                                            )
                                            tampilkanSheetForm = true
                                        },
                                        onHapus = {
                                            viewModel.bersihkanPesanAksi()
                                            slotUntukDihapus = slot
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
                                                onClick = { viewModel.muatSlot(resetHalaman = false) }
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

    if (tampilkanPilihLapangan) {
        DialogPilihLapanganSlot(
            daftarLapangan = uiState.daftarLapangan,
            idTerpilih = uiState.lapanganTerpilih?.id,
            onPilih = { lapangan ->
                tampilkanPilihLapangan = false
                viewModel.pilihLapangan(lapangan)
            },
            onBatal = { tampilkanPilihLapangan = false }
        )
    }

    if (tampilkanKalenderFilter) {
        DialogPilihTanggalSlot(
            tanggalAwal = uiState.filterTanggal,
            batasiRentang92Hari = false,
            onPilihTanggal = { tanggal ->
                tampilkanKalenderFilter = false
                viewModel.pilihFilterTanggal(tanggal)
            },
            onBatal = { tampilkanKalenderFilter = false }
        )
    }

    if (tampilkanSheetForm) {
        SheetFormSlot(
            viewModel = formViewModel,
            onTutup = { tampilkanSheetForm = false },
            onBerhasil = { pesanSukses ->
                tampilkanSheetForm = false
                Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                viewModel.tampilkanPesanSukses(pesanSukses)
                viewModel.muatSlot(resetHalaman = true)
            }
        )
    }

    slotUntukDihapus?.let { target ->
        DialogKonfirmasi(
            judul = "Hapus Slot Jadwal",
            pesan = "Yakin ingin menghapus slot ${formatTanggal(target.tanggal)} pukul ${formatJam(target.jamMulai)}–${formatJam(target.jamSelesai)}?",
            labelKonfirmasi = "Hapus",
            labelBatal = stringResource(R.string.batal),
            destruktif = true,
            onKonfirmasi = {
                val idTarget = target.id
                slotUntukDihapus = null
                viewModel.hapusSlot(idTarget)
            },
            onBatal = { slotUntukDihapus = null }
        )
    }
}

@Composable
private fun PemilihLapanganSlot(
    lapangan: DataLapangan,
    onClick: () -> Unit
) {
    val ikon = if (lapangan.jenis.equals("badminton", ignoreCase = true)) {
        Icons.Rounded.SportsTennis
    } else {
        Icons.Rounded.SportsSoccer
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = EmeraldTint,
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lapangan Dipilih",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnEmeraldContainer.copy(alpha = 0.75f)
                )
                Text(
                    text = lapangan.nama,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnEmeraldContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LencanaStatus(status = lapangan.status)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Ganti lapangan",
                tint = OnEmeraldContainer
            )
        }
    }
}

@Composable
private fun DialogPilihLapanganSlot(
    daftarLapangan: List<DataLapangan>,
    idTerpilih: Int?,
    onPilih: (DataLapangan) -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = SurfaceWhite,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = "Pilih Lapangan",
                style = MaterialTheme.typography.titleLarge,
                color = SlateInk
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
            ) {
                items(
                    items = daftarLapangan,
                    key = { it.id }
                ) { lapangan ->
                    val aktif = lapangan.id == idTerpilih
                    Surface(
                        color = if (aktif) EmeraldTint else SurfaceSubtle,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            width = if (aktif) 1.5.dp else 1.dp,
                            color = if (aktif) EmeraldPrimary else BorderHairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onPilih(lapangan) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lapangan.nama,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (aktif) OnEmeraldContainer else SlateInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${lapangan.jenis.replaceFirstChar { it.uppercase() }} · ${formatRupiah(lapangan.hargaPerJam)}/jam",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateSecondary
                                )
                            }
                            if (aktif) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                LencanaStatus(status = lapangan.status)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onBatal) {
                Text(
                    text = "Tutup",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetFormSlot(
    viewModel: FormSlotViewModel,
    onTutup: () -> Unit,
    onBerhasil: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var tampilkanDatePicker by rememberSaveable { mutableStateOf(false) }
    var tampilkanJamMulai by rememberSaveable { mutableStateOf(false) }
    var tampilkanJamSelesai by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!uiState.sedangMenyimpan) onTutup() },
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = SpasiLapangan.xl,
                    end = SpasiLapangan.xl,
                    bottom = SpasiLapangan.xl
                ),
            verticalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
        ) {
            Column {
                Text(
                    text = if (uiState.adalahModeUbah) "Ubah Slot Jadwal" else "Tambah Slot Jadwal",
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateInk
                )
                if (uiState.namaLapangan.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.namaLapangan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPrimary
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            // Pemilih Tanggal (terkunci hari ini s.d. +92 hari)
            BidangPilihWaktu(
                label = "Tanggal Jadwal",
                nilaiTampil = formatTanggal(uiState.tanggal),
                ikon = Icons.Rounded.CalendarToday,
                teksBantuan = "Hari ini s.d. maksimal $MAKS_HARI_SLOT hari ke depan",
                pesanError = uiState.errorTanggal,
                enabled = !uiState.sedangMenyimpan,
                onClick = { tampilkanDatePicker = true }
            )

            // Pemilih Jam Mulai & Jam Selesai (TimePicker 24 Jam)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.md)
            ) {
                BidangPilihWaktu(
                    label = "Jam Mulai",
                    nilaiTampil = "${uiState.jamMulai} WIB",
                    ikon = Icons.Rounded.AccessTime,
                    pesanError = uiState.errorJamMulai,
                    enabled = !uiState.sedangMenyimpan,
                    onClick = { tampilkanJamMulai = true },
                    modifier = Modifier.weight(1f)
                )

                BidangPilihWaktu(
                    label = "Jam Selesai",
                    nilaiTampil = "${uiState.jamSelesai} WIB",
                    ikon = Icons.Rounded.AccessTime,
                    pesanError = uiState.errorJamSelesai,
                    enabled = !uiState.sedangMenyimpan,
                    onClick = { tampilkanJamSelesai = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Input Harga Slot
            val hargaPreview = uiState.harga.toIntOrNull()?.takeIf { it > 0 }?.let {
                "Preview: ${formatRupiah(it)}"
            }
            InputTeksLapangan(
                nilai = uiState.harga,
                onNilaiChange = viewModel::updateHarga,
                label = "Harga Slot (Rp)",
                placeholder = "120000",
                pesanError = uiState.errorHarga,
                teksBantuan = hargaPreview ?: "Masukkan nominal angka bulat tanpa titik",
                ikonDepan = Icons.Rounded.Payments,
                enabled = !uiState.sedangMenyimpan,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            // Pemilih Status Slot (Tersedia / Ditutup)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Status Slot",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                ) {
                    listOf("tersedia" to "Tersedia", "ditutup" to "Ditutup").forEach { (nilai, label) ->
                        val aktif = uiState.status == nilai
                        Surface(
                            onClick = {
                                if (!uiState.sedangMenyimpan) viewModel.updateStatus(nilai)
                            },
                            enabled = !uiState.sedangMenyimpan,
                            shape = MaterialTheme.shapes.medium,
                            color = if (aktif) EmeraldTint else SurfaceWhite,
                            border = BorderStroke(
                                width = if (aktif) 1.5.dp else 1.dp,
                                color = if (aktif) EmeraldPrimary else BorderHairline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (aktif) OnEmeraldContainer else SlateSecondary
                                )
                            }
                        }
                    }
                }
            }

            uiState.pesanError?.let { pesan ->
                BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.xs))

            TombolUtama(
                teks = if (uiState.adalahModeUbah) "Simpan Perubahan" else "Simpan Slot",
                onClick = { viewModel.simpan(onBerhasil) },
                sedangMemuat = uiState.sedangMenyimpan
            )
        }
    }

    if (tampilkanDatePicker) {
        DialogPilihTanggalSlot(
            tanggalAwal = uiState.tanggal,
            batasiRentang92Hari = true,
            onPilihTanggal = { tanggalBaru ->
                tampilkanDatePicker = false
                viewModel.updateTanggal(tanggalBaru)
            },
            onBatal = { tampilkanDatePicker = false }
        )
    }

    if (tampilkanJamMulai) {
        DialogPilihJamSlot(
            judul = "Pilih Jam Mulai",
            jamAwal = uiState.jamMulai,
            onPilihJam = { jamBaru ->
                tampilkanJamMulai = false
                viewModel.updateJamMulai(jamBaru)
            },
            onBatal = { tampilkanJamMulai = false }
        )
    }

    if (tampilkanJamSelesai) {
        DialogPilihJamSlot(
            judul = "Pilih Jam Selesai",
            jamAwal = uiState.jamSelesai,
            onPilihJam = { jamBaru ->
                tampilkanJamSelesai = false
                viewModel.updateJamSelesai(jamBaru)
            },
            onBatal = { tampilkanJamSelesai = false }
        )
    }
}

@Composable
private fun BidangPilihWaktu(
    label: String,
    nilaiTampil: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    teksBantuan: String? = null,
    pesanError: String? = null,
    enabled: Boolean = true
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (pesanError != null) ErrorMutedRed else SlateSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            onClick = { if (enabled) onClick() },
            enabled = enabled,
            shape = MaterialTheme.shapes.medium,
            color = if (enabled) SurfaceWhite else SurfaceSubtle,
            border = BorderStroke(
                width = 1.dp,
                color = if (pesanError != null) ErrorMutedRed else BorderHairline
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = if (pesanError != null) ErrorMutedRed else EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = nilaiTampil,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        when {
            pesanError != null -> {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pesanError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorMutedRed
                )
            }

            teksBantuan != null -> {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = teksBantuan,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }
        }
    }
}