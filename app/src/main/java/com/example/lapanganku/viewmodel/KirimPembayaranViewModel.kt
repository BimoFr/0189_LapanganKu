package com.example.lapanganku.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.repositori.HasilSiapkanGambar
import com.example.lapanganku.repositori.MediaHelper
import com.example.lapanganku.repositori.RepositoriPembayaran
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UIStateKirimPembayaran(
    val booking: DataBooking? = null,
    val metode: String = "transfer",
    val uriBukti: Uri? = null,
    val errorBukti: String? = null,
    val sedangMengirim: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val pesanError: String? = null
)

class KirimPembayaranViewModel(
    private val repositoriPembayaran: RepositoriPembayaran
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateKirimPembayaran())
    val uiState: StateFlow<UIStateKirimPembayaran> = _uiState.asStateFlow()

    fun siapkan(booking: DataBooking) {
        val metodeAwal = booking.pembayaran?.metode?.lowercase()
            ?.takeIf { it in listOf("transfer", "tunai") }
            ?: "transfer"
        _uiState.value = UIStateKirimPembayaran(
            booking = booking,
            metode = metodeAwal
        )
    }

    fun pilihMetode(metodeBaru: String) {
        val bersih = metodeBaru.trim().lowercase()
        if (bersih !in listOf("transfer", "tunai")) return
        _uiState.update {
            it.copy(
                metode = bersih,
                uriBukti = if (bersih == "tunai") null else it.uriBukti,
                errorBukti = null,
                pesanError = null
            )
        }
    }

    fun pilihBukti(uri: Uri?) {
        _uiState.update { it.copy(uriBukti = uri, errorBukti = null, pesanError = null) }
    }

    fun bersihkan() {
        _uiState.value = UIStateKirimPembayaran()
    }

    fun kirim(
        context: Context,
        onBerhasil: (pesan: String) -> Unit
    ) {
        val state = _uiState.value
        val booking = state.booking ?: return
        if (state.sedangMengirim) return

        if (state.metode == "transfer" && state.uriBukti == null) {
            _uiState.update {
                it.copy(errorBukti = "Bukti transfer (JPG/PNG maks. 2 MB) wajib diunggah")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, errorBukti = null, pesanError = null) }
            var fileSementara: File? = null

            try {
                val buktiPart = if (state.metode == "transfer" && state.uriBukti != null) {
                    val hasil = withContext(Dispatchers.IO) {
                        MediaHelper.siapkanPartGambar(
                            context = context.applicationContext,
                            uri = state.uriBukti,
                            namaField = "bukti_transfer"
                        )
                    }
                    when (hasil) {
                        is HasilSiapkanGambar.Berhasil -> {
                            fileSementara = hasil.fileSementara
                            hasil.part
                        }
                        is HasilSiapkanGambar.Gagal -> {
                            _uiState.update {
                                it.copy(sedangMengirim = false, errorBukti = hasil.pesan)
                            }
                            return@launch
                        }
                    }
                } else {
                    null
                }

                val response = repositoriPembayaran.kirimPembayaran(
                    bookingId = booking.id,
                    metode = state.metode,
                    buktiPart = buktiPart
                )

                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank {
                        "Pembayaran berhasil dikirim dan menunggu verifikasi admin"
                    } ?: "Pembayaran berhasil dikirim dan menunggu verifikasi admin"
                    _uiState.update { it.copy(sedangMengirim = false) }
                    onBerhasil(pesan)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMengirim = false,
                            errorBukti = infoError.errorField["bukti_transfer"],
                            pesanError = infoError.pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMengirim = false,
                        pesanError = pesanDariException(e)
                    )
                }
            } finally {
                fileSementara?.delete()
            }
        }
    }

    fun hapusPembayaranMenunggu(
        pembayaranId: Int,
        onSelesai: (berhasil: Boolean, pesan: String) -> Unit
    ) {
        if (_uiState.value.sedangMenghapus) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            try {
                val response = repositoriPembayaran.hapusPembayaran(pembayaranId)
                if (response.isSuccessful) {
                    val pesan = response.body()?.message?.ifBlank {
                        "Pembayaran berhasil dihapus"
                    } ?: "Pembayaran berhasil dihapus"
                    _uiState.update { it.copy(sedangMenghapus = false) }
                    onSelesai(true, pesan)
                } else {
                    val pesan = parseErrorResponse(response).pesan
                    _uiState.update { it.copy(sedangMenghapus = false) }
                    onSelesai(false, pesan)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenghapus = false) }
                onSelesai(false, pesanDariException(e))
            }
        }
    }
}