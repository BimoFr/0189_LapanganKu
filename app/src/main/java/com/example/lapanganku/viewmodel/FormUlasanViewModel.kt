package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.repositori.RepositoriUlasan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateFormUlasan(
    val ulasanId: Int? = null,
    val bookingId: Int? = null,
    val subjudul: String = "",
    val namaLapangan: String = "",
    val rating: Int = 5,
    val komentar: String = "",
    val errorRating: String? = null,
    val errorKomentar: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null
) {
    val adalahModeUbah: Boolean get() = ulasanId != null
}

class FormUlasanViewModel(
    private val repositoriUlasan: RepositoriUlasan
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateFormUlasan())
    val uiState: StateFlow<UIStateFormUlasan> = _uiState.asStateFlow()

    fun siapkanTambah(bookingId: Int, kodeBooking: String, namaLapangan: String) {
        _uiState.value = UIStateFormUlasan(
            ulasanId = null,
            bookingId = bookingId,
            subjudul = kodeBooking,
            namaLapangan = namaLapangan,
            rating = 5,
            komentar = ""
        )
    }
}