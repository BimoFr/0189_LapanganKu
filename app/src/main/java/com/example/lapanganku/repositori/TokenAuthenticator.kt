package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiAuth
import com.example.lapanganku.modeldata.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val serviceApiAuth: ServiceApiAuth
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")
        ) {
            return null
        }

        if (hitungPercobaan(response) >= 2) {
            runBlocking { tokenManager.hapusSesi() }
            return null
        }

        synchronized(this) {
            val tokenGagal = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()
            val tokenSaatIni = runBlocking { tokenManager.ambilAccessToken() }

            if (!tokenSaatIni.isNullOrBlank() && tokenSaatIni != tokenGagal) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenSaatIni")
                    .build()
            }

            val refreshToken = runBlocking { tokenManager.ambilRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.hapusSesi() }
                return null
            }

            return try {
                val hasilRefresh = serviceApiAuth
                    .refreshTokenSync(RefreshTokenRequest(refreshToken))
                    .execute()

                val accessTokenBaru = hasilRefresh.body()?.data?.accessToken
                if (hasilRefresh.isSuccessful && !accessTokenBaru.isNullOrBlank()) {
                    runBlocking { tokenManager.perbaruiAccessToken(accessTokenBaru) }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $accessTokenBaru")
                        .build()
                } else {
                    runBlocking { tokenManager.hapusSesi() }
                    null
                }
            } catch (_: Exception) {
                runBlocking { tokenManager.hapusSesi() }
                null
            }
        }
    }

    private fun hitungPercobaan(response: Response): Int {
        var jumlah = 1
        var sebelumnya = response.priorResponse
        while (sebelumnya != null) {
            jumlah++
            sebelumnya = sebelumnya.priorResponse
        }
        return jumlah
    }
}