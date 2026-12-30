package com.example.lapanganku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.ElevasiLapangan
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
import com.example.lapanganku.viewmodel.BuatBookingViewModel
import com.example.lapanganku.viewmodel.formatJam
import com.example.lapanganku.viewmodel.formatRupiah
import com.example.lapanganku.viewmodel.formatTanggal

private val opsiFilterStatusBooking = listOf(
    null to "Semua",
    "menunggu_pembayaran" to "Menunggu Bayar",
    "menunggu_verifikasi" to "Verifikasi",
    "dikonfirmasi" to "Dikonfirmasi",
    "selesai" to "Selesai",
    "dibatalkan" to "Dibatalkan"
)

@Composable
fun BarFilterStatusBooking(
    statusTerpilih: String?,
    onPilihStatus: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiFilterStatusBooking) { (nilai, label) ->
            val aktif = statusTerpilih == nilai
            FilterChip(
                selected = aktif,
                onClick = { onPilihStatus(nilai) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                shape = RoundedCornerShape(50),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = aktif,
                    borderColor = BorderHairline,
                    selectedBorderColor = EmeraldPrimary
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceWhite,
                    labelColor = SlateSecondary,
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun KartuBookingPelanggan(
    booking: DataBooking,
    onUbahCatatan: () -> Unit,
    onBatalkan: () -> Unit,
    onBayar: (() -> Unit)? = null,
    onHapusPembayaran: (() -> Unit)? = null,
    onUlas: (() -> Unit)? = null,
    onUbahUlasan: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val statusLower = booking.status.lowercase()
    val lapangan = booking.slot?.lapangan

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = ElevasiLapangan.datar)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpasiLapangan.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.kodeBooking,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                LencanaStatus(status = booking.status)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Text(
                text = lapangan?.nama ?: "Lapangan #${booking.slot?.lapanganId ?: "-"}",
                style = MaterialTheme.typography.titleMedium,
                color = SlateInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!lapangan?.lokasi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = lapangan!!.lokasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Surface(
                color = SurfaceSubtle,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = SlateSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatTanggal(booking.slot?.tanggal),
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateInk
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${formatJam(booking.slot?.jamMulai)} – ${formatJam(booking.slot?.jamSelesai)} WIB",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateSecondary
                            )
                        }
                    }

                    Text(
                        text = formatRupiah(booking.totalHarga),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }

            if (!booking.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Notes,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp)
                    )
                    Text(
                        text = "Catatan: ${booking.catatan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSecondary
                    )
                }
            }

            // Jika pembayaran sebelumnya ditolak admin, tampilkan alasan penolakan
            if (booking.pembayaran?.status.equals("ditolak", ignoreCase = true) &&
                !booking.pembayaran?.catatanAdmin.isNullOrBlank()
            ) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                BannerPesan(
                    pesan = "Pembayaran ditolak: ${booking.pembayaran?.catatanAdmin}",
                    jenis = JenisBanner.PERINGATAN
                )
            }

            // Ringkasan ulasan yang sudah dikirim pada booking selesai
            if (statusLower == "selesai" && booking.ulasan != null) {
                val ulasanBooking = booking.ulasan
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                Surface(
                    color = EmeraldTint,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ulasan Anda",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnEmeraldContainer
                            )
                            BarisBintangStatis(rating = ulasanBooking.rating, ukuranBintang = 14.dp)
                        }
                        if (!ulasanBooking.komentar.isNullOrBlank()) {
                            Text(
                                text = ulasanBooking.komentar,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.md))
            HorizontalDivider(color = BorderHairline)
            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
            ) {
                OutlinedButton(
                    onClick = onUbahCatatan,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, BorderHairline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = SlateInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Catatan",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateInk
                    )
                }

                if (statusLower == "menunggu_pembayaran") {
                    OutlinedButton(
                        onClick = onBatalkan,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = ErrorMutedRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Batalkan",
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorMutedRed
                        )
                    }
                }

                if (statusLower == "selesai" && booking.ulasan != null && onUbahUlasan != null) {
                    OutlinedButton(
                        onClick = onUbahUlasan,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, EmeraldPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ubah Ulasan",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                    }
                }
            }

            if (statusLower == "menunggu_pembayaran" && onBayar != null) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                TombolUtama(
                    teks = if (booking.pembayaran?.status.equals("ditolak", ignoreCase = true)) {
                        "Unggah Ulang Pembayaran"
                    } else {
                        "Bayar Sekarang"
                    },
                    onClick = onBayar,
                    ikon = Icons.Rounded.Payments
                )
            }

            if (statusLower == "menunggu_verifikasi" &&
                booking.pembayaran?.status.equals("menunggu", ignoreCase = true) &&
                onHapusPembayaran != null
            ) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                TombolDestruktif(
                    teks = "Batalkan Pembayaran",
                    onClick = onHapusPembayaran,
                    ikon = Icons.Rounded.Delete
                )
            }

            if (statusLower == "selesai" && booking.ulasan == null && onUlas != null) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                TombolUtama(
                    teks = "Tulis Ulasan",
                    onClick = onUlas,
                    ikon = Icons.Rounded.Star
                )
            }
        }
    }
}

@Composable
fun KartuBookingAdmin(
    booking: DataBooking,
    onUbahStatus: (String) -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusLower = booking.status.lowercase()
    val lapangan = booking.slot?.lapangan

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = ElevasiLapangan.datar)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpasiLapangan.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.kodeBooking,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                LencanaStatus(status = booking.status)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            // Info Pelanggan
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = buildString {
                        append(booking.user?.nama?.ifBlank { "Pelanggan #${booking.userId}" } ?: "Pelanggan #${booking.userId}")
                        if (!booking.user?.noHp.isNullOrBlank()) {
                            append(" · ")
                            append(booking.user?.noHp)
                        }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = lapangan?.nama ?: "Lapangan #${booking.slot?.lapanganId ?: "-"}",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatTanggal(booking.slot?.tanggal)} · ${formatJam(booking.slot?.jamMulai)}–${formatJam(booking.slot?.jamSelesai)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateSecondary
                )
                Text(
                    text = formatRupiah(booking.totalHarga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
            }

            if (!booking.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(SpasiLapangan.xs))
                Text(
                    text = "Catatan: ${booking.catatan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.md))
            HorizontalDivider(color = BorderHairline)
            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            when (statusLower) {
                "menunggu_pembayaran", "menunggu_verifikasi" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                    ) {
                        OutlinedButton(
                            onClick = { onUbahStatus("dikonfirmasi") },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Konfirmasi",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary
                            )
                        }

                        OutlinedButton(
                            onClick = { onUbahStatus("dibatalkan") },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = ErrorMutedRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Batalkan",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorMutedRed
                            )
                        }
                    }
                }

                "dikonfirmasi" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                    ) {
                        OutlinedButton(
                            onClick = { onUbahStatus("selesai") },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Selesaikan",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary
                            )
                        }

                        OutlinedButton(
                            onClick = { onUbahStatus("dibatalkan") },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = ErrorMutedRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Batalkan",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorMutedRed
                            )
                        }
                    }
                }

                "dibatalkan", "selesai" -> {
                    OutlinedButton(
                        onClick = onHapus,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = ErrorMutedRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hapus Data Booking",
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorMutedRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetKonfirmasiBooking(
    viewModel: BuatBookingViewModel,
    onTutup: () -> Unit,
    onBerhasil: (booking: DataBooking, pesan: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lapangan = uiState.lapangan
    val slot = uiState.slot

    ModalBottomSheet(
        onDismissRequest = { if (!uiState.sedangMemproses) onTutup() },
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
            Text(
                text = "Konfirmasi Pemesanan",
                style = MaterialTheme.typography.titleLarge,
                color = SlateInk
            )

            HorizontalDivider(color = BorderHairline)

            if (lapangan != null && slot != null) {
                Surface(
                    color = EmeraldTint,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(SpasiLapangan.md),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = lapangan.nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnEmeraldContainer
                        )
                        Text(
                            text = "${formatTanggal(slot.tanggal)} · ${formatJam(slot.jamMulai)} – ${formatJam(slot.jamSelesai)} WIB",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnEmeraldContainer.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total: ${formatRupiah(slot.harga)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }
            }

            InputTeksLapangan(
                nilai = uiState.catatan,
                onNilaiChange = viewModel::updateCatatan,
                label = "Catatan Pemesanan (opsional)",
                placeholder = "Contoh: Bawa rompi cadangan / tim 10 orang",
                pesanError = uiState.errorCatatan,
                teksBantuan = "${uiState.catatan.trim().length}/255 karakter",
                enabled = !uiState.sedangMemproses,
                singleLine = false,
                modifier = Modifier.heightIn(min = 96.dp)
            )

            uiState.pesanError?.let { pesan ->
                BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.xs))

            TombolUtama(
                teks = "Konfirmasi Booking",
                onClick = { viewModel.buatBooking(onBerhasil) },
                sedangMemuat = uiState.sedangMemproses
            )
        }
    }
}

@Composable
fun DialogUbahCatatanBooking(
    kodeBooking: String,
    catatanAwal: String,
    sedangMenyimpan: Boolean,
    pesanError: String?,
    onSimpan: (String) -> Unit,
    onBatal: () -> Unit
) {
    var catatan by rememberSaveable(kodeBooking) { mutableStateOf(catatanAwal) }

    AlertDialog(
        onDismissRequest = { if (!sedangMenyimpan) onBatal() },
        containerColor = SurfaceWhite,
        shape = MaterialTheme.shapes.large,
        title = {
            Column {
                Text(
                    text = "Ubah Catatan Booking",
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateInk
                )
                Text(
                    text = kodeBooking,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary
                )
            }
        },
        text = {
            InputTeksLapangan(
                nilai = catatan,
                onNilaiChange = { catatan = it },
                label = "Catatan",
                placeholder = "Kosongkan jika tidak ada catatan",
                pesanError = pesanError,
                teksBantuan = "${catatan.trim().length}/255 karakter",
                enabled = !sedangMenyimpan,
                singleLine = false,
                modifier = Modifier.heightIn(min = 96.dp)
            )
        },
        dismissButton = {
            TextButton(
                onClick = onBatal,
                enabled = !sedangMenyimpan
            ) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSimpan(catatan) },
                enabled = !sedangMenyimpan
            ) {
                Text(
                    text = if (sedangMenyimpan) "Menyimpan..." else "Simpan",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
            }
        }
    )
}