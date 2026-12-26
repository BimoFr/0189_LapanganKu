package com.example.lapanganku.viewmodel

import com.example.lapanganku.modeldata.ResponseDasar
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.text.NumberFormat
import java.util.Locale

private val jsonParser = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

data class InfoErrorApi(
    val pesan: String,
    val errorField: Map<String, String> = emptyMap(),
    val kodeHttp: Int? = null
)

fun pesanDariKode(kode: Int): String = when (kode) {
    400 -> "Data yang dikirim tidak valid"
    401 -> "Sesi tidak valid atau telah berakhir, silakan masuk kembali"
    403 -> "Anda tidak memiliki hak akses untuk fitur ini"
    404 -> "Data tidak ditemukan"
    409 -> "Terjadi konflik data pada sistem"
    in 500..599 -> "Terjadi gangguan pada server ($kode)"
    else -> "Permintaan gagal diproses ($kode)"
}

fun parseErrorResponse(response: Response<*>): InfoErrorApi {
    val bodyStr = response.errorBody()?.string()
    if (!bodyStr.isNullOrBlank()) {
        try {
            val parsed = jsonParser.decodeFromString<ResponseDasar>(bodyStr)
            return InfoErrorApi(
                pesan = parsed.message.ifBlank { pesanDariKode(response.code()) },
                errorField = parsed.errors ?: emptyMap(),
                kodeHttp = response.code()
            )
        } catch (_: Exception) {
            // fallback ke pesan kode HTTP standar
        }
    }
    return InfoErrorApi(
        pesan = pesanDariKode(response.code()),
        kodeHttp = response.code()
    )
}

fun pesanDariException(e: Throwable): String = when (e) {
    is HttpException -> pesanDariKode(e.code())
    is SocketTimeoutException -> "Koneksi ke server melebihi batas waktu"
    is ConnectException -> "Tidak dapat terhubung ke server LapanganKu"
    is IOException -> "Gangguan jaringan, periksa koneksi internet Anda"
    else -> "Terjadi kesalahan: ${e.localizedMessage ?: "tidak diketahui"}"
}

fun formatRupiah(harga: Int): String =
    "Rp " + NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(harga)

fun formatJam(jam: String?): String {
    if (jam.isNullOrBlank()) return "-"
    return if (jam.length >= 5) jam.substring(0, 5) else jam
}