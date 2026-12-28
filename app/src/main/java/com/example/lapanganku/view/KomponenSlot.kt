package com.example.lapanganku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.ElevasiLapangan
import com.example.lapanganku.ui.theme.EmeraldContainer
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
import com.example.lapanganku.viewmodel.apakahSlotSudahLewatWib
import com.example.lapanganku.viewmodel.formatJam
import com.example.lapanganku.viewmodel.formatRupiah
import com.example.lapanganku.viewmodel.formatTanggal
import com.example.lapanganku.viewmodel.formatTanggalDariMillisUtc
import com.example.lapanganku.viewmodel.millisUtcDariTanggal
import com.example.lapanganku.viewmodel.tanggalHariIniWib
import com.example.lapanganku.viewmodel.tanggalMaksSlotWib
import com.example.lapanganku.viewmodel.tanggalTambahHariWib
import java.util.Locale

private val opsiFilterStatusSlot = listOf(
    null to "Semua",
    "tersedia" to "Tersedia",
    "dipesan" to "Dipesan",
    "ditutup" to "Ditutup"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPilihTanggalSlot(
    tanggalAwal: String?,
    batasiRentang92Hari: Boolean = true,
    onPilihTanggal: (String) -> Unit,
    onBatal: () -> Unit
) {
    val hariIniStr = remember { tanggalHariIniWib() }
    val maksStr = remember { tanggalMaksSlotWib() }
    val batasMinUtc = remember(hariIniStr) { millisUtcDariTanggal(hariIniStr) ?: 0L }
    val batasMaksUtc = remember(maksStr) { millisUtcDariTanggal(maksStr) ?: Long.MAX_VALUE }
    val tahunMin = remember(hariIniStr) { hariIniStr.take(4).toIntOrNull() ?: 2026 }
    val tahunMaks = remember(maksStr) { maksStr.take(4).toIntOrNull() ?: (tahunMin + 1) }

    val millisAwal = remember(tanggalAwal, batasiRentang92Hari) {
        val kandidat = tanggalAwal?.let { millisUtcDariTanggal(it) }
        when {
            kandidat == null -> batasMinUtc
            batasiRentang92Hari -> kandidat.coerceIn(batasMinUtc, batasMaksUtc)
            else -> kandidat
        }
    }

    val selectableDates = remember(batasiRentang92Hari, batasMinUtc, batasMaksUtc, tahunMin, tahunMaks) {
        if (batasiRentang92Hari) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis in batasMinUtc..batasMaksUtc
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year in tahunMin..tahunMaks
                }
            }
        } else {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = true
                override fun isSelectableYear(year: Int): Boolean = true
            }
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = millisAwal,
        yearRange = if (batasiRentang92Hari) tahunMin..tahunMaks else (tahunMin - 1)..(tahunMaks + 1),
        selectableDates = selectableDates
    )

    DatePickerDialog(
        onDismissRequest = onBatal,
        colors = DatePickerDefaults.colors(containerColor = SurfaceWhite),
        confirmButton = {
            TextButton(
                onClick = {
                    val terpilih = datePickerState.selectedDateMillis
                    if (terpilih != null) {
                        onPilihTanggal(formatTanggalDariMillisUtc(terpilih))
                    } else {
                        onBatal()
                    }
                }
            ) {
                Text(
                    text = "Pilih",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = SurfaceWhite,
                selectedDayContainerColor = EmeraldPrimary,
                selectedDayContentColor = Color.White,
                todayDateBorderColor = EmeraldPrimary,
                todayContentColor = EmeraldPrimary,
                selectedYearContainerColor = EmeraldPrimary,
                selectedYearContentColor = Color.White,
                currentYearContentColor = EmeraldPrimary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPilihJamSlot(
    judul: String,
    jamAwal: String,
    onPilihJam: (String) -> Unit,
    onBatal: () -> Unit
) {
    val bagian = jamAwal.trim().split(":")
    val jamInisial = bagian.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
    val menitInisial = bagian.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

    val timePickerState = rememberTimePickerState(
        initialHour = jamInisial,
        initialMinute = menitInisial,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = SurfaceWhite,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                color = SlateInk
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = SurfaceSubtle,
                        selectorColor = EmeraldPrimary,
                        containerColor = SurfaceWhite,
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = SlateInk,
                        timeSelectorSelectedContainerColor = EmeraldTint,
                        timeSelectorUnselectedContainerColor = SurfaceSubtle,
                        timeSelectorSelectedContentColor = OnEmeraldContainer,
                        timeSelectorUnselectedContentColor = SlateInk
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val hasil = String.format(
                        Locale.US,
                        "%02d:%02d",
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    onPilihJam(hasil)
                }
            ) {
                Text(
                    text = "Pilih",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
            }
        }
    )
}

@Composable
fun BarFilterTanggalCepat(
    tanggalTerpilih: String?,
    onPilihTanggal: (String?) -> Unit,
    onBukaKalender: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hariIni = remember { tanggalHariIniWib() }
    val besok = remember { tanggalTambahHariWib(1) }
    val lusa = remember { tanggalTambahHariWib(2) }

    val opsiCepat = remember(hariIni, besok, lusa) {
        listOf(
            null to "Semua Tanggal",
            hariIni to "Hari Ini",
            besok to "Besok",
            lusa to formatTanggal(lusa)
        )
    }
    val adalahTanggalKustom = tanggalTerpilih != null &&
            tanggalTerpilih !in listOf(hariIni, besok, lusa)

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiCepat) { (nilai, label) ->
            val aktif = tanggalTerpilih == nilai
            FilterChip(
                selected = aktif,
                onClick = { onPilihTanggal(nilai) },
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

        item {
            FilterChip(
                selected = adalahTanggalKustom,
                onClick = onBukaKalender,
                label = {
                    Text(
                        text = if (adalahTanggalKustom) formatTanggal(tanggalTerpilih) else "Kalender",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                shape = RoundedCornerShape(50),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = adalahTanggalKustom,
                    borderColor = BorderHairline,
                    selectedBorderColor = EmeraldPrimary
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceWhite,
                    labelColor = SlateSecondary,
                    iconColor = EmeraldPrimary,
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

@Composable
fun BarFilterStatusSlot(
    statusTerpilih: String?,
    onPilihStatus: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiFilterStatusSlot) { (nilai, label) ->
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
                    selectedContainerColor = EmeraldTint,
                    selectedLabelColor = OnEmeraldContainer
                )
            )
        }
    }
}

@Composable
fun KartuSlotPelanggan(
    slot: DataSlot,
    terpilih: Boolean,
    bisaDipilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sudahLewat = apakahSlotSudahLewatWib(slot.tanggal, slot.jamMulai)
    val aktifDipilih = bisaDipilih &&
            slot.status.equals("tersedia", ignoreCase = true) &&
            !sudahLewat

    val warnaLatar = when {
        terpilih -> EmeraldTint
        !aktifDipilih -> SurfaceSubtle
        else -> SurfaceWhite
    }
    val warnaBorder = when {
        terpilih -> EmeraldPrimary
        else -> BorderHairline
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = aktifDipilih, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = warnaLatar),
        border = BorderStroke(if (terpilih) 1.5.dp else 1.dp, warnaBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = ElevasiLapangan.datar)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpasiLapangan.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = if (aktifDipilih) EmeraldPrimary else SlateMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${formatJam(slot.jamMulai)} – ${formatJam(slot.jamSelesai)} WIB",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (aktifDipilih) SlateInk else SlateMuted
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatTanggal(slot.tanggal),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSecondary
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                    Text(
                        text = formatRupiah(slot.harga),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (aktifDipilih) EmeraldPrimary else SlateMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(SpasiLapangan.sm))

            when {
                terpilih -> {
                    Surface(
                        color = EmeraldContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Dipilih",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnEmeraldContainer
                            )
                        }
                    }
                }

                sudahLewat && slot.status.equals("tersedia", ignoreCase = true) -> {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BorderHairline)
                    ) {
                        Text(
                            text = "Lewat",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                else -> {
                    LencanaStatus(status = slot.status)
                }
            }
        }
    }
}

@Composable
fun KartuSlotAdmin(
    slot: DataSlot,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val terkunciDipesan = slot.status.equals("dipesan", ignoreCase = true)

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = formatTanggal(slot.tanggal),
                        style = MaterialTheme.typography.labelLarge,
                        color = SlateSecondary
                    )
                }
                LencanaStatus(status = slot.status)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${formatJam(slot.jamMulai)} – ${formatJam(slot.jamSelesai)} WIB",
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateInk
                    )
                }
                Text(
                    text = formatRupiah(slot.harga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.md))
            HorizontalDivider(color = BorderHairline)
            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            if (terkunciDipesan) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Slot sedang dipesan pelanggan dan tidak dapat diubah atau dihapus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                ) {
                    OutlinedButton(
                        onClick = onUbah,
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
                            text = "Ubah",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateInk
                        )
                    }

                    OutlinedButton(
                        onClick = onHapus,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = ErrorMutedRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hapus",
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorMutedRed
                        )
                    }
                }
            }
        }
    }
}