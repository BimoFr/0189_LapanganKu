package com.example.lapanganku.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.repositori.HasilSiapkanGambar
import com.example.lapanganku.repositori.MediaHelper
import com.example.lapanganku.repositori.RepositoriLapangan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UIStateFormLapangan(
    val idLapangan: Int? = null,
    val nama: String = "",
    val jenis: String = "futsal",
    val lokasi: String = "",
    val deskripsi: String = "",
    val fasilitas: String = "",
    val hargaPerJam: String = "",
    val status: String = "aktif",
    val pathFotoLama: String? = null,
    val uriFotoBaru: Uri? = null,
    val errorNama: String? = null,
    val errorJenis: String? = null,
    val errorLokasi: String? = null,
    val errorFasilitas: String? = null,
    val errorHarga: String? = null,
    val errorStatus: String? = null,
    val errorFoto: String? = null,
    val sedangMemuatData: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null
) {
    val adalahModeUbah: Boolean get() = idLapangan != null
}

class FormLapanganViewModel(
    private val repositoriLapangan: RepositoriLapangan
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateFormLapangan())
    val uiState: StateFlow<UIStateFormLapangan> = _uiState.asStateFlow()

    private var sudahMuatId: Int? = null

    fun muatDataUbah(lapanganId: Int) {
        if (sudahMuatId == lapanganId) return
        sudahMuatId = lapanganId

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    idLapangan = lapanganId,
                    sedangMemuatData = true,
                    pesanError = null
                )
            }
            try {
                val response = repositoriLapangan.ambilDetailLapangan(lapanganId)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    _uiState.update {
                        it.copy(
                            idLapangan = data.id,
                            nama = data.nama,
                            jenis = data.jenis.lowercase(),
                            lokasi = data.lokasi,
                            deskripsi = data.deskripsi.orEmpty(),
                            fasilitas = data.fasilitas.orEmpty(),
                            hargaPerJam = data.hargaPerJam.toString(),
                            status = data.status.lowercase(),
                            pathFotoLama = data.foto,
                            sedangMemuatData = false,
                            pesanError = null
                        )
                    }
                } else {
                    sudahMuatId = null
                    _uiState.update {
                        it.copy(
                            sedangMemuatData = false,
                            pesanError = parseErrorResponse(response).pesan
                        )
                    }
                }
            } catch (e: Exception) {
                sudahMuatId = null
                _uiState.update {
                    it.copy(
                        sedangMemuatData = false,
                        pesanError = pesanDariException(e)
                    )
                }
            }
        }
    }

    fun updateNama(nilai: String) {
        _uiState.update { it.copy(nama = nilai, errorNama = null, pesanError = null) }
    }

    fun updateJenis(nilai: String) {
        _uiState.update { it.copy(jenis = nilai, errorJenis = null, pesanError = null) }
    }

    fun updateLokasi(nilai: String) {
        _uiState.update { it.copy(lokasi = nilai, errorLokasi = null, pesanError = null) }
    }

    fun updateDeskripsi(nilai: String) {
        _uiState.update { it.copy(deskripsi = nilai, pesanError = null) }
    }

    fun updateFasilitas(nilai: String) {
        _uiState.update { it.copy(fasilitas = nilai, errorFasilitas = null, pesanError = null) }
    }

    fun updateHargaPerJam(nilai: String) {
        val hanyaAngka = nilai.filter { it.isDigit() }
        _uiState.update { it.copy(hargaPerJam = hanyaAngka, errorHarga = null, pesanError = null) }
    }

    fun updateStatus(nilai: String) {
        _uiState.update { it.copy(status = nilai, errorStatus = null, pesanError = null) }
    }

    fun pilihFotoBaru(uri: Uri?) {
        _uiState.update { it.copy(uriFotoBaru = uri, errorFoto = null, pesanError = null) }
    }
}