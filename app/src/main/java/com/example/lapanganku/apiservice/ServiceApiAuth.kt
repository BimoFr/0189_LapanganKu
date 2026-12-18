package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.LoginData
import com.example.lapanganku.modeldata.LoginRequest
import com.example.lapanganku.modeldata.LogoutRequest
import com.example.lapanganku.modeldata.RefreshTokenData
import com.example.lapanganku.modeldata.RefreshTokenRequest
import com.example.lapanganku.modeldata.RegisterData
import com.example.lapanganku.modeldata.RegisterRequest
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ServiceApiAuth {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseApi<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponseApi<LoginData>>

    // Menggunakan Call (sinkron) karena dipanggil dari OkHttp TokenAuthenticator
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ResponseApi<RefreshTokenData>>

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") bearerToken: String,
        @Body request: LogoutRequest
    ): Response<ResponseDasar>
}