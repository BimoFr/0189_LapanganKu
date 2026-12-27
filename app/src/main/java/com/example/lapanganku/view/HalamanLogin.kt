package com.example.lapanganku.view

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.R
import com.example.lapanganku.ui.theme.BackgroundOffWhite
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.viewmodel.LoginViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@Composable
fun HalamanLogin(
    onKeRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundOffWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SpasiLapangan.xl, vertical = SpasiLapangan.xxl),
        verticalArrangement = Arrangement.Center
    ) {
        // Identitas Merek
        Surface(
            color = EmeraldPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.SportsSoccer,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(SpasiLapangan.lg))

        Text(
            text = "Selamat datang kembali",
            style = MaterialTheme.typography.headlineMedium,
            color = SlateInk
        )
        Spacer(modifier = Modifier.height(SpasiLapangan.xs))
        Text(
            text = "Masuk ke ${stringResource(R.string.app_name)} untuk memesan lapangan futsal & badminton.",
            style = MaterialTheme.typography.bodyMedium,
            color = SlateSecondary
        )

        Spacer(modifier = Modifier.height(SpasiLapangan.xl))

        // Kartu Formulir
        KartuPermukaan(paddingIsi = PaddingValues(SpasiLapangan.xl)) {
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

            InputPasswordLapangan(
                nilai = uiState.password,
                onNilaiChange = viewModel::updatePassword,
                label = stringResource(R.string.password),
                placeholder = "Masukkan password Anda",
                pesanError = uiState.errorPassword,
                ikonDepan = Icons.Rounded.Lock,
                enabled = !uiState.sedangMemuat,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.login()
                    }
                )
            )

            uiState.pesanError?.let { pesan ->
                Spacer(modifier = Modifier.height(SpasiLapangan.md))
                BannerPesan(pesan = pesan, jenis = JenisBanner.ERROR)
            }

            Spacer(modifier = Modifier.height(SpasiLapangan.xl))

            TombolUtama(
                teks = stringResource(R.string.login),
                onClick = {
                    focusManager.clearFocus()
                    viewModel.login()
                },
                sedangMemuat = uiState.sedangMemuat
            )
        }

        Spacer(modifier = Modifier.height(SpasiLapangan.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Belum punya akun?",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondary
            )
            TextButton(
                onClick = onKeRegister,
                enabled = !uiState.sedangMemuat
            ) {
                Text(
                    text = "Daftar sekarang",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
            }
        }
    }
}