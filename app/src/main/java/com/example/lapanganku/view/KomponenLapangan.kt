package com.example.lapanganku.view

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.repositori.KonfigurasiApi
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
import com.example.lapanganku.ui.theme.WarningAmber
import com.example.lapanganku.viewmodel.formatRupiah
import java.util.Locale

private val opsiFilterJenis = listOf(
    null to "Semua",
    "futsal" to "Futsal",
    "badminton" to "Badminton"
)

@Composable
fun GambarLapangan(
    modelGambar: Any?,
    jenis: String,
    modifier: Modifier = Modifier,
    deskripsiKonten: String? = null
) {
    val ikonDefault = if (jenis.equals("badminton", ignoreCase = true)) {
        Icons.Rounded.SportsTennis
    } else {
        Icons.Rounded.SportsSoccer
    }

    Box(
        modifier = modifier.background(EmeraldTint),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = ikonDefault,
                contentDescription = null,
                tint = EmeraldPrimary.copy(alpha = 0.45f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (jenis.equals("badminton", ignoreCase = true)) "Badminton" else "Futsal",
                style = MaterialTheme.typography.labelSmall,
                color = OnEmeraldContainer.copy(alpha = 0.6f)
            )
        }

        if (modelGambar != null) {
            AsyncImage(
                model = modelGambar,
                contentDescription = deskripsiKonten,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun BarPencarianLapangan(
    query: String,
    onQueryChange: (String) -> Unit,
    onCari: () -> Unit,
    onBersihkan: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Cari nama atau lokasi lapangan..."
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Cari",
                tint = SlateMuted,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        onBersihkan()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Bersihkan pencarian",
                        tint = SlateMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
                onCari()
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = BorderHairline,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            cursorColor = EmeraldPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun BarFilterJenisLapangan(
    jenisTerpilih: String?,
    onPilihJenis: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiFilterJenis) { (nilai, label) ->
            val terpilih = jenisTerpilih == nilai
            FilterChip(
                selected = terpilih,
                onClick = { onPilihJenis(nilai) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                leadingIcon = when (nilai) {
                    "futsal" -> ({
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    })
                    "badminton" -> ({
                        Icon(
                            imageVector = Icons.Rounded.SportsTennis,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    })
                    else -> null
                },
                shape = RoundedCornerShape(50),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = terpilih,
                    borderColor = BorderHairline,
                    selectedBorderColor = EmeraldPrimary
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceWhite,
                    labelColor = SlateSecondary,
                    iconColor = SlateMuted,
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

@Composable
fun LencanaJenisOlahraga(
    jenis: String,
    modifier: Modifier = Modifier
) {
    val adalahBadminton = jenis.equals("badminton", ignoreCase = true)
    Surface(
        color = SurfaceWhite.copy(alpha = 0.94f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (adalahBadminton) Icons.Rounded.SportsTennis else Icons.Rounded.SportsSoccer,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (adalahBadminton) "Badminton" else "Futsal",
                style = MaterialTheme.typography.labelMedium,
                color = SlateInk,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BarisRating(
    rataRataRating: Double,
    totalUlasan: Int,
    modifier: Modifier = Modifier,
    latarPill: Boolean = false
) {
    val teksRating = if (totalUlasan > 0) {
        String.format(Locale.US, "%.1f", rataRataRating)
    } else {
        "Baru"
    }

    val isi: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = if (latarPill) {
                Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            } else {
                Modifier
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = WarningAmber,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = teksRating,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = SlateInk
            )
            if (totalUlasan > 0) {
                Text(
                    text = "($totalUlasan)",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted
                )
            }
        }
    }

    if (latarPill) {
        Surface(
            color = SurfaceWhite.copy(alpha = 0.94f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = modifier
        ) {
            isi()
        }
    } else {
        Box(modifier = modifier) { isi() }
    }
}

@Composable
fun KartuLapanganPelanggan(
    lapangan: DataLapangan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val urlFoto = KonfigurasiApi.buatUrlGambar(lapangan.foto)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = ElevasiLapangan.datar)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Area Foto Utama
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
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
                        .align(Alignment.TopStart)
                        .padding(SpasiLapangan.md)
                )

                BarisRating(
                    rataRataRating = lapangan.rataRataRating,
                    totalUlasan = lapangan.totalUlasan,
                    latarPill = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(SpasiLapangan.md)
                )
            }

            // Informasi Kartu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpasiLapangan.lg)
            ) {
                Text(
                    text = lapangan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = lapangan.lokasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!lapangan.fasilitas.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lapangan.fasilitas,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(SpasiLapangan.md))
                HorizontalDivider(color = BorderHairline)
                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatRupiah(lapangan.hargaPerJam),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = " / jam",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Detail",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = SlateSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KartuLapanganAdmin(
    lapangan: DataLapangan,
    onDetail: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val urlFoto = KonfigurasiApi.buatUrlGambar(lapangan.foto)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onDetail),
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
                horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.md),
                verticalAlignment = Alignment.Top
            ) {
                GambarLapangan(
                    modelGambar = urlFoto,
                    jenis = lapangan.jenis,
                    deskripsiKonten = lapangan.nama,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(MaterialTheme.shapes.medium)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lapangan.jenis.equals("badminton", ignoreCase = true)) {
                                "Badminton"
                            } else {
                                "Futsal"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        LencanaStatus(status = lapangan.status)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = lapangan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = lapangan.lokasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatRupiah(lapangan.hargaPerJam)} / jam",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateInk
                        )
                        BarisRating(
                            rataRataRating = lapangan.rataRataRating,
                            totalUlasan = lapangan.totalUlasan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.md))
            HorizontalDivider(color = BorderHairline)
            Spacer(modifier = Modifier.height(SpasiLapangan.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm),
                verticalAlignment = Alignment.CenterVertically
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

                TextButton(
                    onClick = onDetail,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Detail",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary
                    )
                }
            }
        }
    }
}