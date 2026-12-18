package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiAuth
import com.example.lapanganku.modeldata.LoginData
import com.example.lapanganku.modeldata.LoginRequest
import com.example.lapanganku.modeldata.LogoutRequest
import com.example.lapanganku.modeldata.RegisterData
import com.example.lapanganku.modeldata.RegisterRequest
import com.example.lapanganku.modeldata.ResponseApi
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

interface RepositoriAuth {
    val sesiFlow: Flow<SesiPengguna?>
    suspend fun ambilSesi(): SesiPengguna?
    suspend fun register(request: RegisterRequest): Response<ResponseApi<RegisterData>>
    suspend fun login(email: String, password: String): Response<ResponseApi<LoginData>>
    suspend fun logout()
}