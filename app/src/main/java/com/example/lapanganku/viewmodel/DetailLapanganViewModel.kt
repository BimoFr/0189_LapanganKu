package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.repositori.RepositoriLapangan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateDetailLapangan(
    val lapangan: DataLapangan? = null,
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
)

class DetailLapanganViewModel(
    private val repositoriLapangan: RepositoriLapangan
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

    fun muatUlang() {
        if (idTerakhir > 0) muatDetail(idTerakhir)
    }
}