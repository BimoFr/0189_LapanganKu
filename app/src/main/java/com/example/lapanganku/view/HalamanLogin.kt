package com.example.lapanganku.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lapanganku.viewmodel.LoginViewModel
import com.example.lapanganku.viewmodel.PenyediaViewModel

@Composable
fun HalamanLogin(
    onKeRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {

}