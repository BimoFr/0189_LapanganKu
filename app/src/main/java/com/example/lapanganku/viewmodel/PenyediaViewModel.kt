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
        initializer {
            DetailLapanganViewModel(
                aplikasiLapanganKu().container.repositoriLapangan,
                aplikasiLapanganKu().container.repositoriSlot,
                aplikasiLapanganKu().container.repositoriUlasan
            )
        }
        initializer { FormLapanganViewModel(aplikasiLapanganKu().container.repositoriLapangan) }
        initializer {
            AdminSlotViewModel(
                aplikasiLapanganKu().container.repositoriLapangan,
                aplikasiLapanganKu().container.repositoriSlot
            )
        }
        initializer { FormSlotViewModel(aplikasiLapanganKu().container.repositoriSlot) }
        initializer { BuatBookingViewModel(aplikasiLapanganKu().container.repositoriBooking) }
        initializer { DaftarBookingViewModel(aplikasiLapanganKu().container.repositoriBooking) }
        initializer { KirimPembayaranViewModel(aplikasiLapanganKu().container.repositoriPembayaran) }
        initializer { DaftarPembayaranViewModel(aplikasiLapanganKu().container.repositoriPembayaran) }
        initializer { FormUlasanViewModel(aplikasiLapanganKu().container.repositoriUlasan) }
    }
}