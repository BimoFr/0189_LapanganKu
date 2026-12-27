package com.example.lapanganku.uicontroller

import androidx.compose.ui.graphics.vector.ImageVector

private data class ItemTabNavigasi(
    val route: String,
    val labelRes: Int,
    val ikonAktif: ImageVector,
    val ikonNonAktif: ImageVector
)