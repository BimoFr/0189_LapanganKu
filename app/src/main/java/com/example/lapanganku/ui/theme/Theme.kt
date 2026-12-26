package com.example.lapanganku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LapanganKuLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = SlateInk,
    tertiary = EmeraldDark,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldTint,
    onTertiaryContainer = OnEmeraldContainer,
    background = BackgroundOffWhite,
    onBackground = SlateInk,
    surface = SurfaceWhite,
    onSurface = SlateInk,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = SlateSecondary,
    outline = BorderHairline,
    outlineVariant = BorderHairline,
    error = ErrorMutedRed,
    onError = Color.White,
    errorContainer = ErrorContainerSoft,
    onErrorContainer = OnErrorContainerSoft
)

@Composable
fun LapanganKuTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LapanganKuLightColorScheme,
        typography = Typography,
        shapes = LapanganShapes,
        content = content
    )
}