package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.repositori.RepositoriLapangan
import com.example.lapanganku.repositori.RepositoriSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateDetailLapangan(
    val lapangan: DataLapangan? = null,
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val daftarSlot: List<DataSlot> = emptyList(),
    val tanggalFilter: String? = null,
    val slotTerpilih: DataSlot? = null,
    val sedangMemuatSlot: Boolean = false,
    val pesanErrorSlot: String? = null
)

class DetailLapanganViewModel(
    private val repositoriLapangan: RepositoriLapangan,
    private val repositoriSlot: RepositoriSlot
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateDetailLapangan())
    val uiState: StateFlow<UIStateDetailLapangan> = _uiState.asStateFlow()

    private var idTerakhir: Int = 0

    fun muatDetail(lapanganId: Int) {
        idTerakhir = lapanganId
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val response = repositoriLapangan.ambilDetailLapangan(lapanganId)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    _uiState.update {
                        it.copy(
                            lapangan = data,
                            sedangMemuat = false,
                            pesanError = null
                        )
                    }
                    muatSlot()
                } else {
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = parseErrorResponse(response).pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        pesanError = pesanDariException(e)
                    )
                }
            }
        }
    }

    fun muatSlot() {
        if (idTerakhir <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatSlot = true, pesanErrorSlot = null) }
            try {
                val response = repositoriSlot.ambilSlotByLapangan(
                    lapanganId = idTerakhir,
                    tanggal = _uiState.value.tanggalFilter,
                    page = 1,
                    limit = 20
                )
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val slotBaru = body.data.orEmpty()
                    _uiState.update { saatIni ->
                        val terpilihMasihAda = slotBaru.firstOrNull {
                            it.id == saatIni.slotTerpilih?.id &&
                                    it.status.equals("tersedia", ignoreCase = true) &&
                                    !apakahSlotSudahLewatWib(it.tanggal, it.jamMulai)
                        }
                        saatIni.copy(
                            daftarSlot = slotBaru,
                            slotTerpilih = terpilihMasihAda,
                            sedangMemuatSlot = false,
                            pesanErrorSlot = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            sedangMemuatSlot = false,
                            pesanErrorSlot = parseErrorResponse(response).pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuatSlot = false,
                        pesanErrorSlot = pesanDariException(e)
                    )
                }
            }
        }
    }

    fun pilihTanggalFilter(tanggal: String?) {
        if (_uiState.value.tanggalFilter == tanggal) return
        _uiState.update { it.copy(tanggalFilter = tanggal, slotTerpilih = null) }
        muatSlot()
    }

    fun pilihSlot(slot: DataSlot?) {
        if (slot != null &&
            (!slot.status.equals("tersedia", ignoreCase = true) ||
                    apakahSlotSudahLewatWib(slot.tanggal, slot.jamMulai))
        ) {
            return
        }
        _uiState.update { saatIni ->
            val baru = if (saatIni.slotTerpilih?.id == slot?.id) null else slot
            saatIni.copy(slotTerpilih = baru)
        }
    }

    fun muatUlang() {
        if (idTerakhir > 0) muatDetail(idTerakhir)
    }
}