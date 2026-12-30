package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataUlasan(
    val id: Int = 0,
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("lapangan_id") val lapanganId: Int = 0,
    @SerialName("booking_id") val bookingId: Int = 0,
    val rating: Int = 0,
    val komentar: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val user: DataUser? = null
)

@Serializable
data class CreateUlasanRequest(
    @SerialName("booking_id") val bookingId: Int,
    val rating: Int,
    val komentar: String? = null
)

@Serializable
data class UpdateUlasanRequest(
    val rating: Int,
    val komentar: String? = null
)