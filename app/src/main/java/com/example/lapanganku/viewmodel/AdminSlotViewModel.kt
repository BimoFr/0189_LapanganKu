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

data class UIStateAdminSlot(
    val daftarLapangan: List<DataLapangan> = emptyList(),
    val lapanganTerpilih: DataLapangan? = null,
    val sedangMemuatLapangan: Boolean = false,
    val pesanErrorLapangan: String? = null,
    val daftarSlot: List<DataSlot> = emptyList(),
    val filterTanggal: String? = null,
    val filterStatus: String? = null,
    val queryJam: String = "",
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuatSlot: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val pesanErrorSlot: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)

class AdminSlotViewModel(
    private val repositoriLapangan: RepositoriLapangan,
    private val repositoriSlot: RepositoriSlot
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateAdminSlot())
    val uiState: StateFlow<UIStateAdminSlot> = _uiState.asStateFlow()

    init {
        muatLapangan()
    }

    fun muatLapangan() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatLapangan = true, pesanErrorLapangan = null) }
            try {
                val response = repositoriLapangan.ambilDaftarLapangan(page = 1, limit = 20)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val listLapangan = body.data.orEmpty()
                    val sebelumnya = _uiState.value.lapanganTerpilih
                    val terpilih = listLapangan.firstOrNull { it.id == sebelumnya?.id }
                        ?: listLapangan.firstOrNull()

                    _uiState.update {
                        it.copy(
                            daftarLapangan = listLapangan,
                            lapanganTerpilih = terpilih,
                            sedangMemuatLapangan = false,
                            pesanErrorLapangan = null
                        )
                    }

                    if (terpilih != null) {
                        muatSlot(resetHalaman = true)
                    } else {
                        _uiState.update {
                            it.copy(daftarSlot = emptyList(), totalData = 0, totalHalaman = 1)
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            sedangMemuatLapangan = false,
                            pesanErrorLapangan = parseErrorResponse(response).pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuatLapangan = false,
                        pesanErrorLapangan = pesanDariException(e)
                    )
                }
            }
        }
    }
}