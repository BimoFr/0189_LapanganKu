package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.repositori.RepositoriBooking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val STATUS_TARGET_ADMIN = setOf("dikonfirmasi", "selesai", "dibatalkan")

data class UIStateDaftarBooking(
    val daftarBooking: List<DataBooking> = emptyList(),
    val query: String = "",
    val filterStatus: String? = null,
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuat: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangMemprosesAksi: Boolean = false,
    val sedangMenyimpanCatatan: Boolean = false,
    val errorCatatanDialog: String? = null,
    val pesanError: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)

class DaftarBookingViewModel(
    private val repositoriBooking: RepositoriBooking
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateDaftarBooking())
    val uiState: StateFlow<UIStateDaftarBooking> = _uiState.asStateFlow()

    init {
        muatBooking(resetHalaman = true)
    }

    fun updateQuery(queryBaru: String) {
        _uiState.update { it.copy(query = queryBaru) }
    }

    fun cariBooking() {
        muatBooking(resetHalaman = true)
    }

    fun bersihkanPencarian() {
        _uiState.update { it.copy(query = "") }
        muatBooking(resetHalaman = true)
    }

    fun pilihFilterStatus(status: String?) {
        if (_uiState.value.filterStatus == status) return
        _uiState.update { it.copy(filterStatus = status) }
        muatBooking(resetHalaman = true)
    }

    fun tampilkanPesanSukses(pesan: String) {
        _uiState.update { it.copy(pesanAksi = pesan, aksiGagal = false) }
    }

    fun bersihkanPesanAksi() {
        _uiState.update { it.copy(pesanAksi = null, aksiGagal = false) }
    }

    fun bersihkanErrorCatatan() {
        _uiState.update { it.copy(errorCatatanDialog = null) }
    }
}