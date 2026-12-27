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

    init {
        muatLapangan(resetHalaman = true)
    }

    fun updateQuery(queryBaru: String) {
        _uiState.update { it.copy(query = queryBaru) }
    }

    fun cariLapangan() {
        muatLapangan(resetHalaman = true)
    }

    fun bersihkanPencarian() {
        _uiState.update { it.copy(query = "") }
        muatLapangan(resetHalaman = true)
    }

    fun pilihFilterJenis(jenis: String?) {
        if (_uiState.value.filterJenis == jenis) return
        _uiState.update { it.copy(filterJenis = jenis) }
        muatLapangan(resetHalaman = true)
    }

    fun bersihkanPesanAksi() {
        _uiState.update { it.copy(pesanAksi = null, aksiGagal = false) }
    }

    fun muatLapangan(resetHalaman: Boolean = true) {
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
                val response = repositoriLapangan.ambilDaftarLapangan(
                    query = _uiState.value.query,
                    jenis = _uiState.value.filterJenis,
                    page = targetHalaman,
                    limit = 20
                )

                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val dataBaru = body.data.orEmpty()
                    val meta = body.meta
                    _uiState.update { saatIni ->
                        saatIni.copy(
                            daftarLapangan = if (resetHalaman) dataBaru else saatIni.daftarLapangan + dataBaru,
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

    fun hapusLapangan(id: Int) {
        if (_uiState.value.sedangMenghapus) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true, pesanAksi = null, aksiGagal = false) }
            try {
                val response = repositoriLapangan.hapusLapangan(id)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank { "Lapangan berhasil dihapus" }
                        ?: "Lapangan berhasil dihapus"
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            pesanAksi = pesan,
                            aksiGagal = false
                        )
                    }
                    muatLapangan(resetHalaman = true)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            pesanAksi = infoError.pesan,
                            aksiGagal = true
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenghapus = false,
                        pesanAksi = pesanDariException(e),
                        aksiGagal = true
                    )
                }
            }
        }
    }
}