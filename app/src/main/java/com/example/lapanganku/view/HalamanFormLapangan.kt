package com.example.lapanganku.view

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.repositori.KonfigurasiApi
import com.example.lapanganku.repositori.MediaHelper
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
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.viewmodel.FormLapanganViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanFormLapangan(
    lapanganId: Int?,
    onKembali: () -> Unit,
    onBerhasilSimpan: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormLapanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var uriKameraSementara by remember { mutableStateOf<Uri?>(null) }

    val launcherGaleri = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pilihFotoBaru(uri)
        }
    }

    val launcherKamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { berhasil ->
        if (berhasil && uriKameraSementara != null) {
            viewModel.pilihFotoBaru(uriKameraSementara)
        }
    }

    LaunchedEffect(lapanganId) {
        if (lapanganId != null) {
            viewModel.muatDataUbah(lapanganId)
        }
    }

    val judulHalaman = if (lapanganId != null) {
        stringResource(R.string.judul_edit_lapangan)
    } else {
        stringResource(R.string.judul_tambah_lapangan)
    }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = judulHalaman,
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { innerPadding ->
        if (uiState.sedangMemuatData) {
            LayarMemuat(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(SpasiLapangan.lg),
            verticalArrangement = Arrangement.spacedBy(SpasiLapangan.lg)
        ) {
            // Bagian Unggah Foto Lapangan (REQ-13)
            KartuPermukaan {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Foto Lapangan",
                            style = MaterialTheme.typography.titleMedium,
                            color = SlateInk
                        )
                        Text(
                            text = "Opsional · Format JPG atau PNG maks. 2 MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                    if (uiState.uriFotoBaru != null) {
                        TextButton(
                            onClick = { viewModel.pilihFotoBaru(null) },
                            enabled = !uiState.sedangMenyimpan
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = ErrorMutedRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Batal Pilih",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorMutedRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                val modelPreview: Any? = uiState.uriFotoBaru
                    ?: KonfigurasiApi.buatUrlGambar(uiState.pathFotoLama)

                GambarLapangan(
                    modelGambar = modelPreview,
                    jenis = uiState.jenis,
                    deskripsiKonten = "Preview foto lapangan",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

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
                        enabled = !uiState.sedangMenyimpan,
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
                        enabled = !uiState.sedangMenyimpan,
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

                uiState.errorFoto?.let { errFoto ->
                    Spacer(modifier = Modifier.height(SpasiLapangan.sm))
                    BannerPesan(pesan = errFoto, jenis = JenisBanner.ERROR)
                }
            }

            // Bagian Formulir Informasi Lapangan
            KartuPermukaan {
                Text(
                    text = "Detail Informasi",
                    style = MaterialTheme.typography.titleMedium,
                    color = SlateInk
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.nama,
                    onNilaiChange = viewModel::updateNama,
                    label = "Nama Lapangan",
                    placeholder = "Contoh: Arena Futsal Garuda",
                    pesanError = uiState.errorNama,
                    ikonDepan = Icons.Rounded.SportsSoccer,
                    enabled = !uiState.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                PemilihOpsiDua(
                    label = "Jenis Lapangan",
                    nilaiTerpilih = uiState.jenis,
                    opsi = listOf("futsal" to "Futsal", "badminton" to "Badminton"),
                    onPilih = viewModel::updateJenis,
                    enabled = !uiState.sedangMenyimpan
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.lokasi,
                    onNilaiChange = viewModel::updateLokasi,
                    label = "Lokasi",
                    placeholder = "Contoh: Jl. Ringroad Barat No. 12, Bantul",
                    pesanError = uiState.errorLokasi,
                    ikonDepan = Icons.Rounded.LocationOn,
                    enabled = !uiState.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                val hargaPreview = uiState.hargaPerJam.toIntOrNull()?.takeIf { it > 0 }?.let {
                    "Preview: ${formatRupiah(it)} / jam"
                }
                InputTeksLapangan(
                    nilai = uiState.hargaPerJam,
                    onNilaiChange = viewModel::updateHargaPerJam,
                    label = "Harga per Jam (Rp)",
                    placeholder = "120000",
                    pesanError = uiState.errorHarga,
                    teksBantuan = hargaPreview ?: "Masukkan nominal angka bulat tanpa titik",
                    ikonDepan = Icons.Rounded.Payments,
                    enabled = !uiState.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.fasilitas,
                    onNilaiChange = viewModel::updateFasilitas,
                    label = "Fasilitas (opsional)",
                    placeholder = "Parkir Luas, Mushola, Ruang Ganti, Wi-Fi",
                    pesanError = uiState.errorFasilitas,
                    teksBantuan = "Pisahkan setiap fasilitas dengan koma (,)",
                    enabled = !uiState.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.deskripsi,
                    onNilaiChange = viewModel::updateDeskripsi,
                    label = "Deskripsi (opsional)",
                    placeholder = "Tuliskan spesifikasi lantai, pencahayaan, atau keterangan lain...",
                    enabled = !uiState.sedangMenyimpan,
                    singleLine = false,
                    modifier = Modifier.heightIn(min = 108.dp)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                PemilihOpsiDua(
                    label = "Status Lapangan",
                    nilaiTerpilih = uiState.status,
                    opsi = listOf("aktif" to "Aktif", "nonaktif" to "Nonaktif"),
                    onPilih = viewModel::updateStatus,
                    enabled = !uiState.sedangMenyimpan
                )

                uiState.pesanError?.let { pesan ->
                    Spacer(modifier = Modifier.height(SpasiLapangan.md))
                    BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
                }

                Spacer(modifier = Modifier.height(SpasiLapangan.xl))

                TombolUtama(
                    teks = if (uiState.adalahModeUbah) "Simpan Perubahan" else "Simpan Lapangan",
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.simpan(context) { pesanSukses ->
                            Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                            onBerhasilSimpan()
                        }
                    },
                    sedangMemuat = uiState.sedangMenyimpan
                )
            }
        }
    }
}

@Composable
private fun PemilihOpsiDua(
    label: String,
    nilaiTerpilih: String,
    opsi: List<Pair<String, String>>,
    onPilih: (String) -> Unit,
    enabled: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = SlateSecondary
        )
        Spacer(modifier = Modifier.height(SpasiLapangan.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpasiLapangan.sm)
        ) {
            opsi.forEach { (nilai, teks) ->
                val aktif = nilaiTerpilih == nilai
                Surface(
                    onClick = { if (enabled) onPilih(nilai) },
                    enabled = enabled,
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
                            text = teks,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (aktif) OnEmeraldContainer else SlateSecondary
                        )
                    }
                }
            }
        }
    }
}