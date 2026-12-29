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