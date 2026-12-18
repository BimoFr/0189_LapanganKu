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

class JaringanRepositoriAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val tokenManager: TokenManager
) : RepositoriAuth {

    override val sesiFlow: Flow<SesiPengguna?> = tokenManager.sesiFlow

    override suspend fun ambilSesi(): SesiPengguna? = tokenManager.ambilSesi()

    override suspend fun register(request: RegisterRequest): Response<ResponseApi<RegisterData>> {
        return serviceApiAuth.register(request)
    }

    override suspend fun login(email: String, password: String): Response<ResponseApi<LoginData>> {
        val response = serviceApiAuth.login(LoginRequest(email, password))
        val data = response.body()?.data
        if (response.isSuccessful && data != null) {
            tokenManager.simpanSesi(
                userId = data.user.id,
                nama = data.user.nama,
                email = data.user.email,
                noHp = data.user.noHp,
                role = data.user.role,
                accessToken = data.accessToken,
                refreshToken = data.refreshToken
            )
        }
        return response
    }

    override suspend fun logout() {
        val accessToken = tokenManager.ambilAccessToken()
        val refreshToken = tokenManager.ambilRefreshToken()
        try {
            if (!accessToken.isNullOrBlank()) {
                serviceApiAuth.logout(
                    bearerToken = "Bearer $accessToken",
                    request = LogoutRequest(refreshToken)
                )
            }
        } catch (_: Exception) {
            // Sesi lokal tetap dihapus meski jaringan sedang terputus
        } finally {
            tokenManager.hapusSesi()
        }
    }
}