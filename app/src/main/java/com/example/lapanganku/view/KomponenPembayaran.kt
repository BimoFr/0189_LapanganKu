package com.example.lapanganku.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lapanganku.modeldata.DataPembayaran
import com.example.lapanganku.repositori.KonfigurasiApi
import com.example.lapanganku.repositori.MediaHelper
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
import com.example.lapanganku.viewmodel.KirimPembayaranViewModel
import com.example.lapanganku.viewmodel.formatJam
import com.example.lapanganku.viewmodel.formatRupiah
import com.example.lapanganku.viewmodel.formatTanggal

private val opsiFilterStatusPembayaran = listOf(
    null to "Semua",
    "menunggu" to "Menunggu",
    "terverifikasi" to "Terverifikasi",
    "ditolak" to "Ditolak"
)

@Composable
fun BarFilterStatusPembayaran(
    statusTerpilih: String?,
    onPilihStatus: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
    ) {
        items(opsiFilterStatusPembayaran) { (nilai, label) ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetKirimPembayaran(
    viewModel: KirimPembayaranViewModel,
    onTutup: () -> Unit,
    onBerhasil: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var uriKameraSementara by remember { mutableStateOf<Uri?>(null) }

    val launcherGaleri = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pilihBukti(uri)
        }
    }

    val launcherKamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { berhasil ->
        if (berhasil && uriKameraSementara != null) {
            viewModel.pilihBukti(uriKameraSementara)
        }
    }

    val booking = uiState.booking

    ModalBottomSheet(
        onDismissRequest = { if (!uiState.sedangMengirim) onTutup() },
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
                text = if (booking?.pembayaran?.status.equals("ditolak", ignoreCase = true)) {
                    "Unggah Ulang Pembayaran"
                } else {
                    "Pembayaran Booking"
                },
                style = MaterialTheme.typography.titleLarge,
                color = SlateInk
            )

            HorizontalDivider(color = BorderHairline)

            if (booking != null) {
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
                            text = booking.kodeBooking,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = booking.slot?.lapangan?.nama ?: "Lapangan",
                            style = MaterialTheme.typography.titleSmall,
                            color = OnEmeraldContainer
                        )
                        Text(
                            text = "${formatTanggal(booking.slot?.tanggal)} · ${formatJam(booking.slot?.jamMulai)} – ${formatJam(booking.slot?.jamSelesai)} WIB",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnEmeraldContainer.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total Bayar: ${formatRupiah(booking.totalHarga)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }

                if (booking.pembayaran?.status.equals("ditolak", ignoreCase = true) &&
                    !booking.pembayaran?.catatanAdmin.isNullOrBlank()
                ) {
                    BannerPesan(
                        pesan = "Alasan penolakan sebelumnya: ${booking.pembayaran?.catatanAdmin}",
                        jenis = JenisBanner.PERINGATAN
                    )
                }
            }

            // Pilih Metode Pembayaran (Transfer / Tunai)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Metode Pembayaran",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateSecondary
                )
                Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                ) {
                    listOf(
                        Triple("transfer", "Transfer Bank", Icons.Rounded.AccountBalance),
                        Triple("tunai", "Tunai di Lokasi", Icons.Rounded.Payments)
                    ).forEach { (nilai, label, ikon) ->
                        val aktif = uiState.metode == nilai
                        Surface(
                            onClick = { if (!uiState.sedangMengirim) viewModel.pilihMetode(nilai) },
                            enabled = !uiState.sedangMengirim,
                            shape = MaterialTheme.shapes.medium,
                            color = if (aktif) EmeraldTint else SurfaceWhite,
                            border = BorderStroke(
                                width = if (aktif) 1.5.dp else 1.dp,
                                color = if (aktif) EmeraldPrimary else BorderHairline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = ikon,
                                    contentDescription = null,
                                    tint = if (aktif) EmeraldPrimary else SlateMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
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

            if (uiState.metode == "transfer") {
                BannerPesan(
                    pesan = "Transfer ke BCA 1234567890 a.n. LapanganKu sesuai total bayar, lalu unggah bukti transfer (JPG/PNG maks. 2 MB).",
                    jenis = JenisBanner.INFO
                )

                // Area Preview Bukti Transfer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(SurfaceSubtle),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.uriBukti != null) {
                        AsyncImage(
                            model = uiState.uriBukti,
                            contentDescription = "Preview bukti transfer",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = SlateMuted,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Belum ada bukti transfer dipilih",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                    }
                }

                if (uiState.uriBukti != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { viewModel.pilihBukti(null) },
                            enabled = !uiState.sedangMengirim
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = ErrorMutedRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hapus Pilihan",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorMutedRed
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
                ) {
                    OutlinedButton(
                        onClick = {
                            launcherGaleri.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !uiState.sedangMengirim,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BorderHairline),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Galeri",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateInk
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val uriBaru = MediaHelper.buatUriKamera(context)
                            uriKameraSementara = uriBaru
                            launcherKamera.launch(uriBaru)
                        },
                        enabled = !uiState.sedangMengirim,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BorderHairline),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kamera",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateInk
                        )
                    }
                }

                uiState.errorBukti?.let { err ->
                    BannerPesan(pesan = err, jenis = JenisBanner.ERROR)
                }
            } else {
                BannerPesan(
                    pesan = "Anda memilih pembayaran tunai di lokasi. Kirim konfirmasi ini agar Admin dapat memverifikasi saat Anda membayar di kasir.",
                    jenis = JenisBanner.INFO
                )
            }

            uiState.pesanError?.let { pesan ->
                BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.xs))

            TombolUtama(
                teks = "Kirim Pembayaran",
                onClick = { viewModel.kirim(context, onBerhasil) },
                sedangMemuat = uiState.sedangMengirim
            )
        }
    }
}