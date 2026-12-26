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