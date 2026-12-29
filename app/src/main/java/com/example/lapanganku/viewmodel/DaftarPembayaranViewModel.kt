package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataPembayaran
import com.example.lapanganku.repositori.RepositoriPembayaran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateDaftarPembayaran(
    val daftarPembayaran: List<DataPembayaran> = emptyList(),
    val query: String = "",
    val filterStatus: String? = null,
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuat: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangVerifikasi: Boolean = false,
    val errorAlasanTolak: String? = null,
    val pesanError: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)

class DaftarPembayaranViewModel(
    private val repositoriPembayaran: RepositoriPembayaran
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateDaftarPembayaran())
    val uiState: StateFlow<UIStateDaftarPembayaran> = _uiState.asStateFlow()

    init {
        muatPembayaran(resetHalaman = true)
    }

    fun updateQuery(queryBaru: String) {
        _uiState.update { it.copy(query = queryBaru) }
    }

    fun cariPembayaran() {
        muatPembayaran(resetHalaman = true)
    }

    fun bersihkanPencarian() {
        _uiState.update { it.copy(query = "") }
        muatPembayaran(resetHalaman = true)
    }

    fun pilihFilterStatus(status: String?) {
        if (_uiState.value.filterStatus == status) return
        _uiState.update { it.copy(filterStatus = status) }
        muatPembayaran(resetHalaman = true)
    }

    fun bersihkanPesanAksi() {
        _uiState.update { it.copy(pesanAksi = null, aksiGagal = false) }
    }

    fun bersihkanErrorAlasan() {
        _uiState.update { it.copy(errorAlasanTolak = null) }
    }
}