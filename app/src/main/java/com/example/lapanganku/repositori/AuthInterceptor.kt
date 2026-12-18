package com.example.lapanganku.repositori

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()
        val path = requestAsli.url.encodedPath

        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return chain.proceed(requestAsli)
        }

        val token = runBlocking { tokenManager.ambilAccessToken() }
        val requestBaru = if (!token.isNullOrBlank()) {
            requestAsli.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            requestAsli
        }

        return chain.proceed(requestBaru)
    }
}