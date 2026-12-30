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

    fun siapkanUbah(
        ulasanId: Int,
        namaLapangan: String,
        ratingAwal: Int,
        komentarAwal: String?,
        subjudul: String = ""
    ) {
        _uiState.value = UIStateFormUlasan(
            ulasanId = ulasanId,
            bookingId = null,
            subjudul = subjudul,
            namaLapangan = namaLapangan,
            rating = ratingAwal.coerceIn(1, 5),
            komentar = komentarAwal.orEmpty()
        )
    }

    fun pilihRating(ratingBaru: Int) {
        if (ratingBaru !in 1..5) return
        _uiState.update { it.copy(rating = ratingBaru, errorRating = null, pesanError = null) }
    }

    fun updateKomentar(nilai: String) {
        _uiState.update {
            it.copy(
                komentar = nilai,
                errorKomentar = if (nilai.trim().length > 500) {
                    "Komentar maksimal 500 karakter"
                } else {
                    null
                },
                pesanError = null
            )
        }
    }

    fun bersihkan() {
        _uiState.value = UIStateFormUlasan()
    }

    private fun validasi(): Boolean {
        val state = _uiState.value
        val errRating = if (state.rating !in 1..5) "Rating harus antara 1 sampai 5" else null
        val errKomentar = if (state.komentar.trim().length > 500) {
            "Komentar maksimal 500 karakter"
        } else {
            null
        }
        val errTarget = if (!state.adalahModeUbah && (state.bookingId == null || state.bookingId <= 0)) {
            "Data booking untuk ulasan tidak valid"
        } else {
            null
        }

        _uiState.update {
            it.copy(
                errorRating = errRating,
                errorKomentar = errKomentar,
                pesanError = errTarget
            )
        }
        return errRating == null && errKomentar == null && errTarget == null
    }
}