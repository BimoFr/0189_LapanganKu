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

    fun muatBooking(resetHalaman: Boolean = true) {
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
                val response = repositoriBooking.ambilDaftarBooking(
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
                            daftarBooking = if (resetHalaman) dataBaru else saatIni.daftarBooking + dataBaru,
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

    fun ubahCatatan(
        bookingId: Int,
        catatanBaru: String,
        onBerhasil: (pesan: String) -> Unit
    ) {
        if (_uiState.value.sedangMenyimpanCatatan) return
        val catatanBersih = catatanBaru.trim()
        if (catatanBersih.length > 255) {
            _uiState.update { it.copy(errorCatatanDialog = "Catatan maksimal 255 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenyimpanCatatan = true,
                    errorCatatanDialog = null,
                    pesanAksi = null,
                    aksiGagal = false
                )
            }
            try {
                val response = repositoriBooking.ubahCatatanBooking(bookingId, catatanBersih)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank {
                        "Catatan booking berhasil diperbarui"
                    } ?: "Catatan booking berhasil diperbarui"
                    _uiState.update {
                        it.copy(
                            sedangMenyimpanCatatan = false,
                            pesanAksi = pesan,
                            aksiGagal = false
                        )
                    }
                    muatBooking(resetHalaman = true)
                    onBerhasil(pesan)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMenyimpanCatatan = false,
                            errorCatatanDialog = infoError.errorField["catatan"] ?: infoError.pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenyimpanCatatan = false,
                        errorCatatanDialog = pesanDariException(e)
                    )
                }
            }
        }
    }

    fun batalkanBookingPelanggan(bookingId: Int) {
        jalankanDeleteBooking(
            bookingId = bookingId,
            pesanDefault = "Booking berhasil dibatalkan dan slot kembali tersedia"
        )
    }

    fun hapusBookingAdmin(bookingId: Int) {
        jalankanDeleteBooking(
            bookingId = bookingId,
            pesanDefault = "Data booking berhasil dihapus"
        )
    }

    private fun jalankanDeleteBooking(bookingId: Int, pesanDefault: String) {
        if (_uiState.value.sedangMemprosesAksi) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMemprosesAksi = true, pesanAksi = null, aksiGagal = false)
            }
            try {
                val response = repositoriBooking.batalkanAtauHapusBooking(bookingId)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank { pesanDefault } ?: pesanDefault
                    _uiState.update {
                        it.copy(
                            sedangMemprosesAksi = false,
                            pesanAksi = pesan,
                            aksiGagal = false
                        )
                    }
                    muatBooking(resetHalaman = true)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMemprosesAksi = false,
                            pesanAksi = infoError.pesan,
                            aksiGagal = true
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemprosesAksi = false,
                        pesanAksi = pesanDariException(e),
                        aksiGagal = true
                    )
                }
            }
        }
    }

    fun ubahStatusBookingAdmin(bookingId: Int, statusBaru: String) {
        val target = statusBaru.trim().lowercase()
        if (target !in STATUS_TARGET_ADMIN || _uiState.value.sedangMemprosesAksi) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMemprosesAksi = true, pesanAksi = null, aksiGagal = false)
            }
            try {
                val response = repositoriBooking.ubahStatusBooking(bookingId, target)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank {
                        "Status booking berhasil diperbarui"
                    } ?: "Status booking berhasil diperbarui"
                    _uiState.update {
                        it.copy(
                            sedangMemprosesAksi = false,
                            pesanAksi = pesan,
                            aksiGagal = false
                        )
                    }
                    muatBooking(resetHalaman = true)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMemprosesAksi = false,
                            pesanAksi = infoError.pesan,
                            aksiGagal = true
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemprosesAksi = false,
                        pesanAksi = pesanDariException(e),
                        aksiGagal = true
                    )
                }
            }
        }
    }
}