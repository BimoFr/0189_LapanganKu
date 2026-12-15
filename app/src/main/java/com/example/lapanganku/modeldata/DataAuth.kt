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
