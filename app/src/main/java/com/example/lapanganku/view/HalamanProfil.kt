package com.example.lapanganku.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.lapanganku.repositori.SesiPengguna


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfil(
    sesi: SesiPengguna,
    sedangLogout: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {

}