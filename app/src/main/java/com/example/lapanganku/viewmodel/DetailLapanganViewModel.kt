package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.modeldata.DataUlasan
import com.example.lapanganku.repositori.RepositoriLapangan
import com.example.lapanganku.repositori.RepositoriSlot
import com.example.lapanganku.repositori.RepositoriUlasan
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
    val pesanErrorSlot: String? = null,
    val daftarUlasan: List<DataUlasan> = emptyList(),
    val queryUlasan: String = "",
    val filterRating: Int? = null,
    val halamanUlasan: Int = 1,
    val totalHalamanUlasan: Int = 1,
    val totalUlasanFilter: Int = 0,
    val sedangMemuatUlasan: Boolean = false,
    val sedangMuatLanjutanUlasan: Boolean = false,
    val sedangHapusUlasan: Boolean = false,
    val pesanErrorUlasan: String? = null,
    val pesanAksiUlasan: String? = null,
    val aksiUlasanGagal: Boolean = false
)

class DetailLapanganViewModel(
    private val repositoriLapangan: RepositoriLapangan,
    private val repositoriSlot: RepositoriSlot,
    private val repositoriUlasan: RepositoriUlasan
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
                    muatUlasan(resetHalaman = true)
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

    private fun segarkanRingkasanLapangan() {
        if (idTerakhir <= 0) return
        viewModelScope.launch {
            try {
                val response = repositoriLapangan.ambilDetailLapangan(idTerakhir)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    _uiState.update { it.copy(lapangan = data) }
                }
            } catch (_: Exception) {
                // Abaikan jika gagal refresh ringan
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

    fun updateQueryUlasan(queryBaru: String) {
        _uiState.update { it.copy(queryUlasan = queryBaru) }
    }

    fun cariUlasan() {
        muatUlasan(resetHalaman = true)
    }

    fun bersihkanPencarianUlasan() {
        _uiState.update { it.copy(queryUlasan = "") }
        muatUlasan(resetHalaman = true)
    }

    fun pilihFilterRating(rating: Int?) {
        if (_uiState.value.filterRating == rating) return
        _uiState.update { it.copy(filterRating = rating) }
        muatUlasan(resetHalaman = true)
    }

    fun tampilkanPesanSuksesUlasan(pesan: String) {
        _uiState.update { it.copy(pesanAksiUlasan = pesan, aksiUlasanGagal = false) }
    }

    fun bersihkanPesanAksiUlasan() {
        _uiState.update { it.copy(pesanAksiUlasan = null, aksiUlasanGagal = false) }
    }

    fun muatUlasan(resetHalaman: Boolean = true) {
        if (idTerakhir <= 0) return
        val state = _uiState.value
        val targetHalaman = if (resetHalaman) 1 else state.halamanUlasan + 1

        if (resetHalaman && state.sedangMemuatUlasan) return
        if (!resetHalaman && (state.sedangMuatLanjutanUlasan || state.halamanUlasan >= state.totalHalamanUlasan)) return

        viewModelScope.launch {
            _uiState.update {
                if (resetHalaman) {
                    it.copy(sedangMemuatUlasan = true, pesanErrorUlasan = null)
                } else {
                    it.copy(sedangMuatLanjutanUlasan = true, pesanAksiUlasan = null)
                }
            }

            try {
                val response = repositoriUlasan.ambilUlasanByLapangan(
                    lapanganId = idTerakhir,
                    rating = _uiState.value.filterRating,
                    query = _uiState.value.queryUlasan,
                    page = targetHalaman,
                    limit = 20
                )
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val dataBaru = body.data?.ulasan.orEmpty()
                    val meta = body.meta
                    _uiState.update { saatIni ->
                        saatIni.copy(
                            daftarUlasan = if (resetHalaman) dataBaru else saatIni.daftarUlasan + dataBaru,
                            halamanUlasan = meta?.page ?: targetHalaman,
                            totalHalamanUlasan = meta?.totalPages ?: 1,
                            totalUlasanFilter = meta?.totalData ?: body.data?.totalUlasan ?: dataBaru.size,
                            sedangMemuatUlasan = false,
                            sedangMuatLanjutanUlasan = false,
                            pesanErrorUlasan = null
                        )
                    }
                } else {
                    val pesan = parseErrorResponse(response).pesan
                    _uiState.update {
                        it.copy(
                            sedangMemuatUlasan = false,
                            sedangMuatLanjutanUlasan = false,
                            pesanErrorUlasan = if (resetHalaman) pesan else null,
                            pesanAksiUlasan = if (!resetHalaman) pesan else it.pesanAksiUlasan,
                            aksiUlasanGagal = !resetHalaman
                        )
                    }
                }
            } catch (e: Exception) {
                val pesan = pesanDariException(e)
                _uiState.update {
                    it.copy(
                        sedangMemuatUlasan = false,
                        sedangMuatLanjutanUlasan = false,
                        pesanErrorUlasan = if (resetHalaman) pesan else null,
                        pesanAksiUlasan = if (!resetHalaman) pesan else it.pesanAksiUlasan,
                        aksiUlasanGagal = !resetHalaman
                    )
                }
            }
        }
    }

    fun hapusUlasan(ulasanId: Int, onBerhasil: (String) -> Unit = {}) {
        if (_uiState.value.sedangHapusUlasan) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangHapusUlasan = true, pesanAksiUlasan = null, aksiUlasanGagal = false)
            }
            try {
                val response = repositoriUlasan.hapusUlasan(ulasanId)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank { "Ulasan berhasil dihapus" }
                        ?: "Ulasan berhasil dihapus"
                    _uiState.update {
                        it.copy(
                            sedangHapusUlasan = false,
                            pesanAksiUlasan = pesan,
                            aksiUlasanGagal = false
                        )
                    }
                    segarkanRingkasanLapangan()
                    muatUlasan(resetHalaman = true)
                    onBerhasil(pesan)
                } else {
                    _uiState.update {
                        it.copy(
                            sedangHapusUlasan = false,
                            pesanAksiUlasan = parseErrorResponse(response).pesan,
                            aksiUlasanGagal = true
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangHapusUlasan = false,
                        pesanAksiUlasan = pesanDariException(e),
                        aksiUlasanGagal = true
                    )
                }
            }
        }
    }

    fun muatUlangSetelahUlasan() {
        segarkanRingkasanLapangan()
        muatUlasan(resetHalaman = true)
    }

    fun muatUlang() {
        if (idTerakhir > 0) muatDetail(idTerakhir)
    }
}