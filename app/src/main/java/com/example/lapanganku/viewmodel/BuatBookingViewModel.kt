package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.repositori.RepositoriBooking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateBuatBooking(
    val lapangan: DataLapangan? = null,
    val slot: DataSlot? = null,
    val catatan: String = "",
    val errorCatatan: String? = null,
    val sedangMemproses: Boolean = false,
    val pesanError: String? = null,
    val konflikSlot: Boolean = false
)

class BuatBookingViewModel(
    private val repositoriBooking: RepositoriBooking
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateBuatBooking())
    val uiState: StateFlow<UIStateBuatBooking> = _uiState.asStateFlow()

    fun siapkan(lapangan: DataLapangan, slot: DataSlot) {
        _uiState.value = UIStateBuatBooking(
            lapangan = lapangan,
            slot = slot
        )
    }

    fun updateCatatan(nilai: String) {
        _uiState.update {
            it.copy(
                catatan = nilai,
                errorCatatan = if (nilai.trim().length > 255) {
                    "Catatan maksimal 255 karakter"
                } else {
                    null
                },
                pesanError = null
            )
        }
    }

    fun bersihkan() {
        _uiState.value = UIStateBuatBooking()
    }

    private fun validasi(): Boolean {
        val state = _uiState.value
        val slot = state.slot
        if (slot == null || slot.id <= 0) {
            _uiState.update { it.copy(pesanError = "Slot jadwal belum dipilih") }
            return false
        }

        val errCatatan = if (state.catatan.trim().length > 255) {
            "Catatan maksimal 255 karakter"
        } else {
            null
        }

        val errWaktu = when {
            apakahSlotSudahLewatWib(slot.tanggal, slot.jamMulai) ->
                "Slot jadwal sudah melewati waktu berlaku"
            slot.tanggal > tanggalMaksSlotWib() ->
                "Slot jadwal melebihi batas pemesanan maksimal $MAKS_HARI_SLOT hari ke depan"
            else -> null
        }

        _uiState.update {
            it.copy(
                errorCatatan = errCatatan,
                pesanError = errWaktu,
                konflikSlot = errWaktu != null
            )
        }
        return errCatatan == null && errWaktu == null
    }

    fun buatBooking(onBerhasil: (booking: DataBooking, pesan: String) -> Unit) {
        if (!validasi() || _uiState.value.sedangMemproses) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMemproses = true, pesanError = null, konflikSlot = false)
            }
            try {
                val state = _uiState.value
                val slotId = state.slot!!.id
                val response = repositoriBooking.buatBooking(
                    slotId = slotId,
                    catatan = state.catatan
                )

                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    val pesan = response.body()?.message?.ifBlank { "Booking berhasil dibuat" }
                        ?: "Booking berhasil dibuat"
                    _uiState.update { it.copy(sedangMemproses = false) }
                    onBerhasil(data, pesan)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMemproses = false,
                            errorCatatan = infoError.errorField["catatan"],
                            pesanError = infoError.pesan,
                            konflikSlot = infoError.kodeHttp == 409
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemproses = false,
                        pesanError = pesanDariException(e)
                    )
                }
            }
        }
    }
}