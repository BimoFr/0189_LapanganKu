package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lapanganku.repositori.AplikasiLapanganKu

fun CreationExtras.aplikasiLapanganKu(): AplikasiLapanganKu =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiLapanganKu)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SesiViewModel(aplikasiLapanganKu().container.repositoriAuth) }
        initializer { LoginViewModel(aplikasiLapanganKu().container.repositoriAuth) }
        initializer { RegisterViewModel(aplikasiLapanganKu().container.repositoriAuth) }
        initializer { DaftarLapanganViewModel(aplikasiLapanganKu().container.repositoriLapangan) }
        initializer { DetailLapanganViewModel(aplikasiLapanganKu().container.repositoriLapangan) }
        initializer { FormLapanganViewModel(aplikasiLapanganKu().container.repositoriLapangan) }
    }
}