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

    fun pilihLapangan(lapangan: DataLapangan) {
        if (_uiState.value.lapanganTerpilih?.id == lapangan.id) return
        _uiState.update {
            it.copy(
                lapanganTerpilih = lapangan,
                daftarSlot = emptyList(),
                pesanAksi = null,
                aksiGagal = false
            )
        }
        muatSlot(resetHalaman = true)
    }

    fun updateQueryJam(nilai: String) {
        _uiState.update { it.copy(queryJam = nilai) }
    }

    fun cariSlot() {
        muatSlot(resetHalaman = true)
    }

    fun bersihkanPencarian() {
        _uiState.update { it.copy(queryJam = "") }
        muatSlot(resetHalaman = true)
    }

    fun pilihFilterTanggal(tanggal: String?) {
        if (_uiState.value.filterTanggal == tanggal) return
        _uiState.update { it.copy(filterTanggal = tanggal) }
        muatSlot(resetHalaman = true)
    }

    fun pilihFilterStatus(status: String?) {
        if (_uiState.value.filterStatus == status) return
        _uiState.update { it.copy(filterStatus = status) }
        muatSlot(resetHalaman = true)
    }

    fun tampilkanPesanSukses(pesan: String) {
        _uiState.update { it.copy(pesanAksi = pesan, aksiGagal = false) }
    }

    fun bersihkanPesanAksi() {
        _uiState.update { it.copy(pesanAksi = null, aksiGagal = false) }
    }

    fun muatSlot(resetHalaman: Boolean = true) {
        val state = _uiState.value
        val lapanganId = state.lapanganTerpilih?.id ?: return
        val targetHalaman = if (resetHalaman) 1 else state.halamanSaatIni + 1

        if (resetHalaman && state.sedangMemuatSlot) return
        if (!resetHalaman && (state.sedangMuatLanjutan || state.halamanSaatIni >= state.totalHalaman)) return

        viewModelScope.launch {
            _uiState.update {
                if (resetHalaman) {
                    it.copy(sedangMemuatSlot = true, pesanErrorSlot = null)
                } else {
                    it.copy(sedangMuatLanjutan = true, pesanAksi = null)
                }
            }

            try {
                val response = repositoriSlot.ambilSlotByLapangan(
                    lapanganId = lapanganId,
                    tanggal = _uiState.value.filterTanggal,
                    status = _uiState.value.filterStatus,
                    query = _uiState.value.queryJam,
                    page = targetHalaman,
                    limit = 20
                )
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val dataBaru = body.data.orEmpty()
                    val meta = body.meta
                    _uiState.update { saatIni ->
                        saatIni.copy(
                            daftarSlot = if (resetHalaman) dataBaru else saatIni.daftarSlot + dataBaru,
                            halamanSaatIni = meta?.page ?: targetHalaman,
                            totalHalaman = meta?.totalPages ?: 1,
                            totalData = meta?.totalData ?: dataBaru.size,
                            sedangMemuatSlot = false,
                            sedangMuatLanjutan = false,
                            pesanErrorSlot = null
                        )
                    }
                } else {
                    val pesan = parseErrorResponse(response).pesan
                    _uiState.update {
                        it.copy(
                            sedangMemuatSlot = false,
                            sedangMuatLanjutan = false,
                            pesanErrorSlot = if (resetHalaman) pesan else null,
                            pesanAksi = if (!resetHalaman) pesan else it.pesanAksi,
                            aksiGagal = !resetHalaman
                        )
                    }
                }
            } catch (e: Exception) {
                val pesan = pesanDariException(e)
                _uiState.update {
                    it.copy(
                        sedangMemuatSlot = false,
                        sedangMuatLanjutan = false,
                        pesanErrorSlot = if (resetHalaman) pesan else null,
                        pesanAksi = if (!resetHalaman) pesan else it.pesanAksi,
                        aksiGagal = !resetHalaman
                    )
                }
            }
        }
    }

    fun hapusSlot(slotId: Int) {
        if (_uiState.value.sedangMenghapus) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true, pesanAksi = null, aksiGagal = false) }
            try {
                val response = repositoriSlot.hapusSlot(slotId)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank { "Slot jadwal berhasil dihapus" }
                        ?: "Slot jadwal berhasil dihapus"
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            pesanAksi = pesan,
                            aksiGagal = false
                        )
                    }
                    muatSlot(resetHalaman = true)
                } else {
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            pesanAksi = parseErrorResponse(response).pesan,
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