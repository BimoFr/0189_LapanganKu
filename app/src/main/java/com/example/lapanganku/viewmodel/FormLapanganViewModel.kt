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

    private fun validasiInput(): Boolean {
        val state = _uiState.value
        val namaBersih = state.nama.trim()
        val lokasiBersih = state.lokasi.trim()
        val fasilitasBersih = state.fasilitas.trim()
        val harga = state.hargaPerJam.toIntOrNull()

        val errNama = when {
            namaBersih.isBlank() -> "Nama lapangan wajib diisi"
            namaBersih.length > 100 -> "Nama lapangan maksimal 100 karakter"
            else -> null
        }

        val errJenis = if (state.jenis !in listOf("futsal", "badminton")) {
            "Jenis lapangan harus futsal atau badminton"
        } else null

        val errLokasi = when {
            lokasiBersih.isBlank() -> "Lokasi lapangan wajib diisi"
            lokasiBersih.length > 200 -> "Lokasi lapangan maksimal 200 karakter"
            else -> null
        }

        val errFasilitas = if (fasilitasBersih.length > 255) {
            "Fasilitas maksimal 255 karakter"
        } else null

        val errHarga = when {
            state.hargaPerJam.isBlank() -> "Harga per jam wajib diisi"
            harga == null || harga <= 0 -> "Harga per jam harus berupa angka lebih dari 0"
            else -> null
        }

        val errStatus = if (state.status !in listOf("aktif", "nonaktif")) {
            "Status lapangan harus aktif atau nonaktif"
        } else null

        _uiState.update {
            it.copy(
                errorNama = errNama,
                errorJenis = errJenis,
                errorLokasi = errLokasi,
                errorFasilitas = errFasilitas,
                errorHarga = errHarga,
                errorStatus = errStatus,
                pesanError = null
            )
        }

        return errNama == null &&
                errJenis == null &&
                errLokasi == null &&
                errFasilitas == null &&
                errHarga == null &&
                errStatus == null
    }

    fun simpan(
        context: Context,
        onBerhasil: (pesan: String) -> Unit
    ) {
        if (!validasiInput() || _uiState.value.sedangMenyimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null, errorFoto = null) }
            var fileSementara: File? = null

            try {
                val state = _uiState.value
                val fotoPart = if (state.uriFotoBaru != null) {
                    val hasilGambar = withContext(Dispatchers.IO) {
                        MediaHelper.siapkanPartGambar(
                            context = context.applicationContext,
                            uri = state.uriFotoBaru,
                            namaField = "foto"
                        )
                    }
                    when (hasilGambar) {
                        is HasilSiapkanGambar.Berhasil -> {
                            fileSementara = hasilGambar.fileSementara
                            hasilGambar.part
                        }
                        is HasilSiapkanGambar.Gagal -> {
                            _uiState.update {
                                it.copy(
                                    sedangMenyimpan = false,
                                    errorFoto = hasilGambar.pesan
                                )
                            }
                            return@launch
                        }
                    }
                } else {
                    null
                }

                val hargaInt = state.hargaPerJam.toInt()
                val response = if (state.idLapangan == null) {
                    repositoriLapangan.tambahLapangan(
                        nama = state.nama,
                        jenis = state.jenis,
                        lokasi = state.lokasi,
                        deskripsi = state.deskripsi,
                        fasilitas = state.fasilitas,
                        hargaPerJam = hargaInt,
                        status = state.status,
                        fotoPart = fotoPart
                    )
                } else {
                    repositoriLapangan.ubahLapangan(
                        id = state.idLapangan,
                        nama = state.nama,
                        jenis = state.jenis,
                        lokasi = state.lokasi,
                        deskripsi = state.deskripsi,
                        fasilitas = state.fasilitas,
                        hargaPerJam = hargaInt,
                        status = state.status,
                        fotoPart = fotoPart
                    )
                }

                if (response.isSuccessful) {
                    val pesanDefault = if (state.idLapangan == null) {
                        "Lapangan berhasil ditambahkan"
                    } else {
                        "Data lapangan berhasil diperbarui"
                    }
                    val pesan = response.body()?.message?.ifBlank { pesanDefault } ?: pesanDefault
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    onBerhasil(pesan)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            errorNama = infoError.errorField["nama"],
                            errorJenis = infoError.errorField["jenis"],
                            errorLokasi = infoError.errorField["lokasi"],
                            errorFasilitas = infoError.errorField["fasilitas"],
                            errorHarga = infoError.errorField["harga_per_jam"],
                            errorStatus = infoError.errorField["status"],
                            errorFoto = infoError.errorField["foto"],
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
            } finally {
                fileSementara?.delete()
            }
        }
    }
}