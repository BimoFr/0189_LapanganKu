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