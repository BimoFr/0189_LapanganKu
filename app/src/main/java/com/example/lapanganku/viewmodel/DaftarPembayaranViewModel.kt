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

    fun muatPembayaran(resetHalaman: Boolean = true) {
        val state = _uiState.value
        val targetHalaman = if (resetHalaman) 1 else state.halamanSaatIni + 1

        if (resetHalaman && state.sedangMemuat) return
        if (!resetHalaman && (state.sedangMuatLanjutan || state.halamanSaatIni >= state.totalHalaman)) return

        viewModelScope.launch {
            _uiState.update {
                if (resetHalaman) {
                    it.copy(sedangMemuat = true, pesanError = null)
                } else {
                    it.copy(sedangMuatLanjutan = true, pesanAksi = null)
                }
            }

            try {
                val response = repositoriPembayaran.ambilDaftarPembayaran(
                    status = _uiState.value.filterStatus,
                    query = _uiState.value.query,
                    page = targetHalaman,
                    limit = 20
                )
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val dataBaru = body.data.orEmpty()
                    val meta = body.meta
                    _uiState.update { saatIni ->
                        saatIni.copy(
                            daftarPembayaran = if (resetHalaman) dataBaru else saatIni.daftarPembayaran + dataBaru,
                            halamanSaatIni = meta?.page ?: targetHalaman,
                            totalHalaman = meta?.totalPages ?: 1,
                            totalData = meta?.totalData ?: dataBaru.size,
                            sedangMemuat = false,
                            sedangMuatLanjutan = false,
                            pesanError = null
                        )
                    }
                } else {
                    val pesan = parseErrorResponse(response).pesan
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            sedangMuatLanjutan = false,
                            pesanError = if (resetHalaman) pesan else null,
                            pesanAksi = if (!resetHalaman) pesan else it.pesanAksi,
                            aksiGagal = !resetHalaman
                        )
                    }
                }
            } catch (e: Exception) {
                val pesan = pesanDariException(e)
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        sedangMuatLanjutan = false,
                        pesanError = if (resetHalaman) pesan else null,
                        pesanAksi = if (!resetHalaman) pesan else it.pesanAksi,
                        aksiGagal = !resetHalaman
                    )
                }
            }
        }
    }
}