package com.example.lapanganku.repositori

import android.app.Application
import android.content.Context
import com.example.lapanganku.apiservice.ServiceApiAuth
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object KonfigurasiApi {
    const val BASE_HOST = "http://10.0.2.2:3000"
    const val BASE_URL = "$BASE_HOST/api/"

    fun buatUrlGambar(pathRelatif: String?): String? {
        if (pathRelatif.isNullOrBlank()) return null
        if (pathRelatif.startsWith("http://") || pathRelatif.startsWith("https://")) {
            return pathRelatif
        }
        val pathBersih = if (pathRelatif.startsWith("/")) pathRelatif else "/$pathRelatif"
        return "$BASE_HOST$pathBersih"
    }
}

interface ContainerApp {
    val tokenManager: TokenManager
    val repositoriAuth: RepositoriAuth
    val retrofitTerproteksi: Retrofit
}