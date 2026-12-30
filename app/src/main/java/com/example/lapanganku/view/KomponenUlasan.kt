package com.example.lapanganku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lapanganku.modeldata.DataUlasan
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
import com.example.lapanganku.ui.theme.WarningAmber
import com.example.lapanganku.viewmodel.FormUlasanViewModel
import com.example.lapanganku.viewmodel.formatTanggal

private val opsiFilterRating = listOf<Int?>(null, 5, 4, 3, 2, 1)

@Composable
fun BarFilterRatingUlasan(
    ratingTerpilih: Int?,
    onPilihRating: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiFilterRating) { rating ->
            val aktif = ratingTerpilih == rating
            FilterChip(
                selected = aktif,
                onClick = { onPilihRating(rating) },
                label = {
                    Text(
                        text = if (rating == null) "Semua" else "$rating",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = if (rating != null) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else {
                    null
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
                    iconColor = WarningAmber,
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

@Composable
fun BarisBintangStatis(
    rating: Int,
    modifier: Modifier = Modifier,
    ukuranBintang: Dp = 15.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = if (i <= rating) WarningAmber else BorderHairline,
                modifier = Modifier.size(ukuranBintang)
            )
        }
    }
}

@Composable
fun PemilihBintangRating(
    rating: Int,
    onPilihRating: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val labelRating = when (rating) {
        1 -> "Sangat Kurang"
        2 -> "Kurang"
        3 -> "Cukup Baik"
        4 -> "Baik"
        5 -> "Sangat Baik"
        else -> ""
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..5) {
                IconButton(
                    onClick = { if (enabled) onPilihRating(i) },
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Rating $i bintang",
                        tint = if (i <= rating) WarningAmber else SlateMuted,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
        if (labelRating.isNotEmpty()) {
            Text(
                text = "$rating / 5 ·$labelRating",
                style = MaterialTheme.typography.labelLarge,
                color = SlateInk
            )
        }
    }
}

@Composable
fun KartuUlasan(
    ulasan: DataUlasan,
    adalahMilikSendiri: Boolean,
    adalahAdmin: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val namaPengulas = ulasan.user?.nama?.takeIf { it.isNotBlank() } ?: "Pelanggan #${ulasan.userId}"
    val inisial = namaPengulas.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.let { kata ->
        when {
            kata.isEmpty() -> "P"
            kata.size == 1 -> kata.first().take(2).uppercase()
            else -> "${kata.first().first()}${kata.last().first()}".uppercase()
        }
    }
    val bisaUbah = !adalahAdmin && adalahMilikSendiri
    val bisaHapus = adalahAdmin || adalahMilikSendiri

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(
            width = 1.dp,
            color = if (bisaUbah) EmeraldPrimary.copy(alpha = 0.35f) else BorderHairline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = ElevasiLapangan.datar)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpasiLapangan.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
            ) {
                Surface(
                    color = if (bisaUbah) EmeraldContainer else SurfaceSubtle,
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = inisial,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (bisaUbah) OnEmeraldContainer else SlateSecondary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = namaPengulas,
                            style = MaterialTheme.typography.titleSmall,
                            color = SlateInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (bisaUbah) {
                            Surface(
                                color = EmeraldTint,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Anda",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = formatTanggal(ulasan.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }

                BarisBintangStatis(rating = ulasan.rating, ukuranBintang = 15.dp)
            }

            if (!ulasan.komentar.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                Text(
                    text = ulasan.komentar,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateSecondary
                )
            } else {
                Spacer(modifier = Modifier.height(SpasiLapangan.xs))
                Text(
                    text = "Tidak ada komentar tertulis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }

            if (bisaUbah || bisaHapus) {
                Spacer(modifier = Modifier.height(SpasiLapangan.md))
                HorizontalDivider(color = BorderHairline)
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                ) {
                    if (bisaUbah) {
                        OutlinedButton(
                            onClick = onUbah,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, BorderHairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = SlateInk,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ubah",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateInk
                            )
                        }
                    }

                    if (bisaHapus) {
                        OutlinedButton(
                            onClick = onHapus,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = ErrorMutedRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (adalahAdmin) "Hapus (Moderasi)" else "Hapus",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorMutedRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetFormUlasan(
    viewModel: FormUlasanViewModel,
    onTutup: () -> Unit,
    onBerhasil: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                    text = if (uiState.adalahModeUbah) "Ubah Ulasan" else "Tulis Ulasan",
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateInk
                )
                if (uiState.namaLapangan.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(uiState.namaLapangan)
                            if (uiState.subjudul.isNotBlank()) {
                                append(" · ")
                                append(uiState.subjudul)
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPrimary
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            Surface(
                color = SurfaceSubtle,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = SpasiLapangan.md, horizontal = SpasiLapangan.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Bagaimana pengalaman bermain Anda?",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    PemilihBintangRating(
                        rating = uiState.rating,
                        onPilihRating = viewModel::pilihRating,
                        enabled = !uiState.sedangMenyimpan
                    )
                }
            }

            uiState.errorRating?.let { err ->
                BannerPesan(pesan = err, jenis = JenisBanner.ERROR)
            }

            InputTeksLapangan(
                nilai = uiState.komentar,
                onNilaiChange = viewModel::updateKomentar,
                label = "Komentar (opsional)",
                placeholder = "Ceritakan kondisi lantai, pencahayaan, atau pelayanan lapangan...",
                pesanError = uiState.errorKomentar,
                teksBantuan = "${uiState.komentar.trim().length}/500 karakter",
                enabled = !uiState.sedangMenyimpan,
                singleLine = false,
                modifier = Modifier.heightIn(min = 112.dp)
            )

            uiState.pesanError?.let { pesan ->
                BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.xs))

            TombolUtama(
                teks = if (uiState.adalahModeUbah) "Simpan Perubahan" else "Kirim Ulasan",
                onClick = { viewModel.simpan(onBerhasil) },
                sedangMemuat = uiState.sedangMenyimpan
            )
        }
    }
}