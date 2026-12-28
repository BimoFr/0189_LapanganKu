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