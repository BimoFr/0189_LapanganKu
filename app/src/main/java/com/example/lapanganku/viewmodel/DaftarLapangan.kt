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

data class UIStateDaftarLapangan(
    val daftarLapangan: List<DataLapangan> = emptyList(),
    val query: String = "",
    val filterJenis: String? = null,
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuat: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val pesanError: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)

class DaftarLapanganViewModel(
    private val repositoriLapangan: RepositoriLapangan
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateDaftarLapangan())
    val uiState: StateFlow<UIStateDaftarLapangan> = _uiState.asStateFlow()
}