package com.example.lapanganku.modeldata

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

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

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class DataDaftarUlasan(
    @SerialName("lapangan_id") val lapanganId: Int = 0,
    @SerialName("rata_rata_rating") val rataRataRating: Double = 0.0,
    @SerialName("total_ulasan") val totalUlasan: Int = 0,
    @SerialName("ulasan")
    @JsonNames("daftar_ulasan", "items", "rows", "list")
    val ulasan: List<DataUlasan> = emptyList()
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