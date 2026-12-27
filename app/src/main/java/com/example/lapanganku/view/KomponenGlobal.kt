package com.example.lapanganku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lapanganku.R
import com.example.lapanganku.ui.theme.BorderHairline
import com.example.lapanganku.ui.theme.ElevasiLapangan
import com.example.lapanganku.ui.theme.EmeraldPrimary
import com.example.lapanganku.ui.theme.ErrorContainerSoft
import com.example.lapanganku.ui.theme.ErrorMutedRed
import com.example.lapanganku.ui.theme.InfoContainer
import com.example.lapanganku.ui.theme.InfoSlate
import com.example.lapanganku.ui.theme.OnErrorContainerSoft
import com.example.lapanganku.ui.theme.SlateInk
import com.example.lapanganku.ui.theme.SlateMuted
import com.example.lapanganku.ui.theme.SlateSecondary
import com.example.lapanganku.ui.theme.SpasiLapangan
import com.example.lapanganku.ui.theme.SuccessContainer
import com.example.lapanganku.ui.theme.SuccessGreen
import com.example.lapanganku.ui.theme.SurfaceSubtle
import com.example.lapanganku.ui.theme.SurfaceWhite
import com.example.lapanganku.ui.theme.WarningAmber
import com.example.lapanganku.ui.theme.WarningContainer
import com.example.lapanganku.viewmodel.formatLabelStatus

enum class JenisBanner { ERROR, SUKSES, PERINGATAN, INFO }

@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sedangMemuat: Boolean = false,
    ikon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangMemuat,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
            disabledContainerColor = BorderHairline,
            disabledContentColor = SlateMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = ElevasiLapangan.datar,
            pressedElevation = ElevasiLapangan.datar
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.memproses),
                style = MaterialTheme.typography.labelLarge
            )
        } else {
            if (ikon != null) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = teks,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    ikon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (enabled) BorderHairline else SurfaceSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceWhite,
            contentColor = SlateInk,
            disabledContentColor = SlateMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (ikon != null) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = teks,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun TombolDestruktif(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sedangMemuat: Boolean = false,
    ikon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !sedangMemuat,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ErrorMutedRed.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceWhite,
            contentColor = ErrorMutedRed,
            disabledContentColor = SlateMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                color = ErrorMutedRed
            )
        } else {
            if (ikon != null) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = teks,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun InputTeksLapangan(
    nilai: String,
    onNilaiChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    pesanError: String? = null,
    teksBantuan: String? = null,
    ikonDepan: ImageVector? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiChange,
        label = { Text(text = label) },
        placeholder = placeholder?.let { teks -> { Text(text = teks, color = SlateMuted) } },
        leadingIcon = ikonDepan?.let { ikon ->
            {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        isError = pesanError != null,
        supportingText = when {
            pesanError != null -> ({ Text(text = pesanError) })
            teksBantuan != null -> ({ Text(text = teksBantuan, color = SlateMuted) })
            else -> null
        },
        enabled = enabled,
        singleLine = singleLine,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = BorderHairline,
            errorBorderColor = ErrorMutedRed,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            disabledContainerColor = SurfaceSubtle,
            focusedLabelColor = EmeraldPrimary,
            unfocusedLabelColor = SlateSecondary,
            focusedLeadingIconColor = EmeraldPrimary,
            unfocusedLeadingIconColor = SlateMuted,
            cursorColor = EmeraldPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun InputPasswordLapangan(
    nilai: String,
    onNilaiChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    pesanError: String? = null,
    teksBantuan: String? = null,
    ikonDepan: ImageVector? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var tampilkanPassword by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiChange,
        label = { Text(text = label) },
        placeholder = placeholder?.let { teks -> { Text(text = teks, color = SlateMuted) } },
        leadingIcon = ikonDepan?.let { ikon ->
            {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        trailingIcon = {
            IconButton(onClick = { tampilkanPassword = !tampilkanPassword }) {
                Icon(
                    imageVector = if (tampilkanPassword) {
                        Icons.Rounded.VisibilityOff
                    } else {
                        Icons.Rounded.Visibility
                    },
                    contentDescription = if (tampilkanPassword) "Sembunyikan password" else "Tampilkan password",
                    tint = SlateMuted
                )
            }
        },
        visualTransformation = if (tampilkanPassword) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        isError = pesanError != null,
        supportingText = when {
            pesanError != null -> ({ Text(text = pesanError) })
            teksBantuan != null -> ({ Text(text = teksBantuan, color = SlateMuted) })
            else -> null
        },
        enabled = enabled,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = BorderHairline,
            errorBorderColor = ErrorMutedRed,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            disabledContainerColor = SurfaceSubtle,
            focusedLabelColor = EmeraldPrimary,
            unfocusedLabelColor = SlateSecondary,
            focusedLeadingIconColor = EmeraldPrimary,
            unfocusedLeadingIconColor = SlateMuted,
            cursorColor = EmeraldPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun KartuPermukaan(
    modifier: Modifier = Modifier,
    paddingIsi: PaddingValues = PaddingValues(SpasiLapangan.lg),
    content: @Composable ColumnScope.() -> Unit
) {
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
                .padding(paddingIsi),
            content = content
        )
    }
}

@Composable
fun BannerPesan(
    pesan: String,
    jenis: JenisBanner = JenisBanner.ERROR,
    modifier: Modifier = Modifier
) {
    val (warnaLatar, warnaKonten, ikon) = when (jenis) {
        JenisBanner.ERROR -> Triple(ErrorContainerSoft, OnErrorContainerSoft, Icons.Rounded.ErrorOutline)
        JenisBanner.SUKSES -> Triple(SuccessContainer, SuccessGreen, Icons.Rounded.CheckCircle)
        JenisBanner.PERINGATAN -> Triple(WarningContainer, WarningAmber, Icons.Rounded.WarningAmber)
        JenisBanner.INFO -> Triple(InfoContainer, InfoSlate, Icons.Rounded.Info)
    }

    Surface(
        color = warnaLatar,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = warnaKonten,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = pesan,
                color = warnaKonten,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun LencanaStatus(
    status: String,
    modifier: Modifier = Modifier
) {
    val (warnaLatar, warnaTeks) = when (status.lowercase()) {
        "aktif", "tersedia", "dikonfirmasi", "terverifikasi", "selesai" ->
            SuccessContainer to SuccessGreen
        "menunggu_pembayaran", "menunggu_verifikasi", "menunggu", "dipesan" ->
            WarningContainer to WarningAmber
        "nonaktif", "ditutup", "dibatalkan", "ditolak" ->
            ErrorContainerSoft to OnErrorContainerSoft
        else ->
            SurfaceSubtle to SlateSecondary
    }

    Surface(
        color = warnaLatar,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = formatLabelStatus(status),
            color = warnaTeks,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    labelKonfirmasi: String = stringResource(R.string.ya),
    labelBatal: String = stringResource(R.string.batal),
    destruktif: Boolean = false,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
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
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondary
            )
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(
                    text = labelBatal,
                    color = SlateSecondary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(
                    text = labelKonfirmasi,
                    color = if (destruktif) ErrorMutedRed else EmeraldPrimary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

@Composable
fun LayarMemuat(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = EmeraldPrimary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun LayarError(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SpasiLapangan.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ErrorContainerSoft,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = ErrorMutedRed,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(SpasiLapangan.lg))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            color = SlateInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpasiLapangan.lg))
        TombolUtama(
            teks = stringResource(R.string.coba_lagi),
            onClick = onCobaLagi,
            ikon = Icons.Rounded.Refresh,
            modifier = Modifier.width(180.dp)
        )
    }
}

@Composable
fun LayarKosong(
    judul: String,
    pesan: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SpasiLapangan.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = SurfaceSubtle,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Inbox,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(SpasiLapangan.lg))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            color = SlateInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpasiLapangan.xs))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateSecondary,
            textAlign = TextAlign.Center
        )
    }
}