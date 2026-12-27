package com.example.lapanganku.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.uicontroller.route.DestinasiRegister
import com.example.lapanganku.viewmodel.PenyediaViewModel
import com.example.lapanganku.viewmodel.RegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRegister(
    onKembaliKeLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val pesanBerhasil = stringResource(R.string.registrasi_berhasil)

    val prosesRegister = {
        focusManager.clearFocus()
        viewModel.register {
            Toast.makeText(context, pesanBerhasil, Toast.LENGTH_SHORT).show()
            onKembaliKeLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = BackgroundOffWhite,
        topBar = {
            LapanganTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = onKembaliKeLogin
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpasiLapangan.xl, vertical = SpasiLapangan.lg)
        ) {
            Text(
                text = "Buat akun baru",
                style = MaterialTheme.typography.headlineSmall,
                color = SlateInk
            )
            Spacer(modifier = Modifier.height(SpasiLapangan.xs))
            Text(
                text = "Lengkapi data diri Anda untuk mulai memesan jadwal lapangan.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondary
            )

            Spacer(modifier = Modifier.height(SpasiLapangan.lg))

            KartuPermukaan(paddingIsi = PaddingValues(SpasiLapangan.xl)) {
                InputTeksLapangan(
                    nilai = uiState.nama,
                    onNilaiChange = viewModel::updateNama,
                    label = stringResource(R.string.nama_lengkap),
                    placeholder = "Contoh: Budi Santoso",
                    pesanError = uiState.errorNama,
                    ikonDepan = Icons.Rounded.Person,
                    enabled = !uiState.sedangMemuat,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.email,
                    onNilaiChange = viewModel::updateEmail,
                    label = stringResource(R.string.email),
                    placeholder = "nama@email.com",
                    pesanError = uiState.errorEmail,
                    ikonDepan = Icons.Rounded.Email,
                    enabled = !uiState.sedangMemuat,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputTeksLapangan(
                    nilai = uiState.noHp,
                    onNilaiChange = viewModel::updateNoHp,
                    label = stringResource(R.string.no_hp),
                    placeholder = "081234567890",
                    pesanError = uiState.errorNoHp,
                    teksBantuan = "10–15 digit angka aktif",
                    ikonDepan = Icons.Rounded.Phone,
                    enabled = !uiState.sedangMemuat,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(SpasiLapangan.md))

                InputPasswordLapangan(
                    nilai = uiState.password,
                    onNilaiChange = viewModel::updatePassword,
                    label = stringResource(R.string.password),
                    placeholder = "Minimal 8 karakter",
                    pesanError = uiState.errorPassword,
                    teksBantuan = "Minimal 8 karakter",
                    ikonDepan = Icons.Rounded.Lock,
                    enabled = !uiState.sedangMemuat,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { prosesRegister() })
                )

                uiState.pesanError?.let { pesan ->
                    Spacer(modifier = Modifier.height(SpasiLapangan.md))
                    BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
                }

                Spacer(modifier = Modifier.height(SpasiLapangan.xl))

                TombolUtama(
                    teks = stringResource(R.string.register),
                    onClick = prosesRegister,
                    sedangMemuat = uiState.sedangMemuat
                )
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateSecondary
                )
                TextButton(
                    onClick = onKembaliKeLogin,
                    enabled = !uiState.sedangMemuat
                ) {
                    Text(
                        text = stringResource(R.string.login),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary
                    )
                }
            }
        }
    }
}