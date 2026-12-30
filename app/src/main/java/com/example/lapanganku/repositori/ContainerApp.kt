package com.example.lapanganku.repositori

import android.app.Application
import android.content.Context
import com.example.lapanganku.apiservice.ServiceApiAuth
import com.example.lapanganku.apiservice.ServiceApiBooking
import com.example.lapanganku.apiservice.ServiceApiLapangan
import com.example.lapanganku.apiservice.ServiceApiPembayaran
import com.example.lapanganku.apiservice.ServiceApiSlot
import com.example.lapanganku.apiservice.ServiceApiUlasan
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
    val repositoriLapangan: RepositoriLapangan
    val repositoriSlot: RepositoriSlot
    val repositoriBooking: RepositoriBooking
    val repositoriPembayaran: RepositoriPembayaran
    val repositoriUlasan: RepositoriUlasan
    val retrofitTerproteksi: Retrofit
}

class DefaultContainerApp(context: Context) : ContainerApp {

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        prettyPrint = true
        isLenient = true
    }

    override val tokenManager: TokenManager = TokenManager(context.applicationContext)

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klienAuth = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    private val retrofitAuth: Retrofit = Retrofit.Builder()
        .baseUrl(KonfigurasiApi.BASE_URL)
        .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
        .client(klienAuth)
        .build()

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofitAuth.create(ServiceApiAuth::class.java)
    }

    private val klienTerproteksi = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, serviceApiAuth))
        .addInterceptor(logging)
        .build()

    override val retrofitTerproteksi: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(KonfigurasiApi.BASE_URL)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(klienTerproteksi)
            .build()
    }

    private val serviceApiLapangan: ServiceApiLapangan by lazy {
        retrofitTerproteksi.create(ServiceApiLapangan::class.java)
    }

    private val serviceApiSlot: ServiceApiSlot by lazy {
        retrofitTerproteksi.create(ServiceApiSlot::class.java)
    }

    private val serviceApiBooking: ServiceApiBooking by lazy {
        retrofitTerproteksi.create(ServiceApiBooking::class.java)
    }

    private val serviceApiPembayaran: ServiceApiPembayaran by lazy {
        retrofitTerproteksi.create(ServiceApiPembayaran::class.java)
    }

    private val serviceApiUlasan: ServiceApiUlasan by lazy {
        retrofitTerproteksi.create(ServiceApiUlasan::class.java)
    }

    override val repositoriAuth: RepositoriAuth by lazy {
        JaringanRepositoriAuth(serviceApiAuth, tokenManager)
    }

    override val repositoriLapangan: RepositoriLapangan by lazy {
        JaringanRepositoriLapangan(serviceApiLapangan)
    }

    override val repositoriSlot: RepositoriSlot by lazy {
        JaringanRepositoriSlot(serviceApiSlot)
    }

    override val repositoriBooking: RepositoriBooking by lazy {
        JaringanRepositoriBooking(serviceApiBooking)
    }

    override val repositoriPembayaran: RepositoriPembayaran by lazy {
        JaringanRepositoriPembayaran(serviceApiPembayaran)
    }

    override val repositoriUlasan: RepositoriUlasan by lazy {
        JaringanRepositoriUlasan(serviceApiUlasan)
    }
}

class AplikasiLapanganKu : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}