package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.modeldata.SlotRequest
import com.example.lapanganku.repositori.RepositoriSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateFormSlot(
    val idSlot: Int? = null,
    val lapanganId: Int = 0,
    val namaLapangan: String = "",
    val tanggal: String = tanggalTambahHariWib(1),
    val jamMulai: String = "08:00",
    val jamSelesai: String = "09:00",
    val harga: String = "",
    val status: String = "tersedia",
    val errorTanggal: String? = null,
    val errorJamMulai: String? = null,
    val errorJamSelesai: String? = null,
    val errorHarga: String? = null,
    val errorStatus: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null
) {
    val adalahModeUbah: Boolean get() = idSlot != null
}

class FormSlotViewModel(
    private val repositoriSlot: RepositoriSlot
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateFormSlot())
    val uiState: StateFlow<UIStateFormSlot> = _uiState.asStateFlow()

    fun siapkanTambah(lapanganId: Int, namaLapangan: String, hargaDefault: Int) {
        _uiState.value = UIStateFormSlot(
            idSlot = null,
            lapanganId = lapanganId,
            namaLapangan = namaLapangan,
            tanggal = tanggalTambahHariWib(1),
            jamMulai = "08:00",
            jamSelesai = "09:00",
            harga = if (hargaDefault > 0) hargaDefault.toString() else "",
            status = "tersedia"
        )
    }

    fun siapkanUbah(slot: DataSlot, namaLapangan: String) {
        _uiState.value = UIStateFormSlot(
            idSlot = slot.id,
            lapanganId = slot.lapanganId,
            namaLapangan = namaLapangan,
            tanggal = slot.tanggal.take(10),
            jamMulai = formatJam(slot.jamMulai),
            jamSelesai = formatJam(slot.jamSelesai),
            harga = slot.harga.toString(),
            status = if (slot.status.equals("ditutup", ignoreCase = true)) "ditutup" else "tersedia"
        )
    }

    fun updateTanggal(nilai: String) {
        _uiState.update { it.copy(tanggal = nilai, errorTanggal = null, errorJamMulai = null, pesanError = null) }
    }

    fun updateJamMulai(nilai: String) {
        _uiState.update { it.copy(jamMulai = nilai, errorJamMulai = null, errorJamSelesai = null, pesanError = null) }
    }

    fun updateJamSelesai(nilai: String) {
        _uiState.update { it.copy(jamSelesai = nilai, errorJamSelesai = null, pesanError = null) }
    }

    fun updateHarga(nilai: String) {
        val hanyaAngka = nilai.filter { it.isDigit() }
        _uiState.update { it.copy(harga = hanyaAngka, errorHarga = null, pesanError = null) }
    }

    fun updateStatus(nilai: String) {
        _uiState.update { it.copy(status = nilai, errorStatus = null, pesanError = null) }
    }

    private fun validasiInput(): Boolean {
        val state = _uiState.value
        val tanggalBersih = state.tanggal.trim()
        val hariIniWib = tanggalHariIniWib()
        val maksTanggalWib = tanggalMaksSlotWib()
        val jamMulaiNorm = normalisasiJam(state.jamMulai)
        val jamSelesaiNorm = normalisasiJam(state.jamSelesai)
        val hargaInt = state.harga.toIntOrNull()

        val errTanggal = when {
            tanggalBersih.isBlank() -> "Tanggal jadwal wajib dipilih"
            !apakahFormatTanggalValid(tanggalBersih) -> "Format tanggal tidak valid (YYYY-MM-DD)"
            tanggalBersih < hariIniWib -> "Tanggal jadwal tidak boleh berada di masa lalu"
            tanggalBersih > maksTanggalWib ->
                "Tanggal jadwal maksimal $MAKS_HARI_SLOT hari ke depan (hingga ${formatTanggal(maksTanggalWib)})"
            else -> null
        }

        val errJamMulai = when {
            jamMulaiNorm == null -> "Format jam mulai tidak valid (HH:mm)"
            tanggalBersih == hariIniWib && jamMulaiNorm <= jamSekarangWib() ->
                "Jam mulai hari ini harus lebih besar dari waktu saat ini"
            else -> null
        }

        val errJamSelesai = when {
            jamSelesaiNorm == null -> "Format jam selesai tidak valid (HH:mm)"
            jamMulaiNorm != null && jamSelesaiNorm <= jamMulaiNorm ->
                "Jam selesai harus lebih besar dari jam mulai"
            else -> null
        }

        val errHarga = when {
            state.harga.isBlank() -> "Harga slot wajib diisi"
            hargaInt == null || hargaInt <= 0 -> "Harga slot harus berupa angka lebih dari 0"
            else -> null
        }

        val errStatus = if (state.status !in listOf("tersedia", "ditutup")) {
            "Status slot hanya tersedia atau ditutup"
        } else null

        _uiState.update {
            it.copy(
                errorTanggal = errTanggal,
                errorJamMulai = errJamMulai,
                errorJamSelesai = errJamSelesai,
                errorHarga = errHarga,
                errorStatus = errStatus,
                pesanError = null
            )
        }

        return errTanggal == null &&
                errJamMulai == null &&
                errJamSelesai == null &&
                errHarga == null &&
                errStatus == null
    }

    fun simpan(onBerhasil: (pesan: String) -> Unit) {
        if (!validasiInput() || _uiState.value.sedangMenyimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                val state = _uiState.value
                val request = SlotRequest(
                    tanggal = state.tanggal.trim(),
                    jamMulai = normalisasiJam(state.jamMulai)!!,
                    jamSelesai = normalisasiJam(state.jamSelesai)!!,
                    harga = state.harga.toInt(),
                    status = state.status
                )

                val response = if (state.idSlot == null) {
                    repositoriSlot.tambahSlot(state.lapanganId, request)
                } else {
                    repositoriSlot.ubahSlot(state.idSlot, request)
                }

                if (response.isSuccessful) {
                    val pesanDefault = if (state.idSlot == null) {
                        "Slot jadwal berhasil ditambahkan"
                    } else {
                        "Slot jadwal berhasil diperbarui"
                    }
                    val pesan = response.body()?.message?.ifBlank { pesanDefault } ?: pesanDefault
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    onBerhasil(pesan)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            errorTanggal = infoError.errorField["tanggal"],
                            errorJamMulai = infoError.errorField["jam_mulai"],
                            errorJamSelesai = infoError.errorField["jam_selesai"],
                            errorHarga = infoError.errorField["harga"],
                            errorStatus = infoError.errorField["status"],
                            pesanError = infoError.pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        pesanError = pesanDariException(e)
                    )
                }
            }
        }
    }
}