package com.example.lapanganku.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.repositori.HasilSiapkanGambar
import com.example.lapanganku.repositori.MediaHelper
import com.example.lapanganku.repositori.RepositoriPembayaran
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UIStateKirimPembayaran(
    val booking: DataBooking? = null,
    val metode: String = "transfer",
    val uriBukti: Uri? = null,
    val errorBukti: String? = null,
    val sedangMengirim: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val pesanError: String? = null
)

class KirimPembayaranViewModel(
    private val repositoriPembayaran: RepositoriPembayaran
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateKirimPembayaran())
    val uiState: StateFlow<UIStateKirimPembayaran> = _uiState.asStateFlow()

    fun siapkan(booking: DataBooking) {
        val metodeAwal = booking.pembayaran?.metode?.lowercase()
            ?.takeIf { it in listOf("transfer", "tunai") }
            ?: "transfer"
        _uiState.value = UIStateKirimPembayaran(
            booking = booking,
            metode = metodeAwal
        )
    }

    fun pilihMetode(metodeBaru: String) {
        val bersih = metodeBaru.trim().lowercase()
        if (bersih !in listOf("transfer", "tunai")) return
        _uiState.update {
            it.copy(
                metode = bersih,
                uriBukti = if (bersih == "tunai") null else it.uriBukti,
                errorBukti = null,
                pesanError = null
            )
        }
    }

    fun pilihBukti(uri: Uri?) {
        _uiState.update { it.copy(uriBukti = uri, errorBukti = null, pesanError = null) }
    }

    fun bersihkan() {
        _uiState.value = UIStateKirimPembayaran()
    }
}