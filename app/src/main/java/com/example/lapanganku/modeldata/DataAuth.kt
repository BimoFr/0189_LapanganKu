package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerialName("no_hp") val noHp: String = "",
    val role: String = "pelanggan"
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String,
    val password: String
)

@Serializable
data class RegisterData(
    val user: DataUser
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_in") val expiresIn: Int = 900,
    val user: DataUser
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class RefreshTokenData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_in") val expiresIn: Int = 900,
    val user: DataUser
)

@Serializable
data class LogoutRequest(
    @SerialName("refresh_token") val refreshToken: String? = null
)