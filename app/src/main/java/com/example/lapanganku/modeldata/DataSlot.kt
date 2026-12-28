package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataSlot(
    val id: Int = 0,
    @SerialName("lapangan_id") val lapanganId: Int = 0,
    val tanggal: String = "",
    @SerialName("jam_mulai") val jamMulai: String = "",
    @SerialName("jam_selesai") val jamSelesai: String = "",
    val harga: Int = 0,
    val status: String = "tersedia"
)

@Serializable
data class SlotRequest(
    val tanggal: String,
    @SerialName("jam_mulai") val jamMulai: String,
    @SerialName("jam_selesai") val jamSelesai: String,
    val harga: Int,
    val status: String = "tersedia"
)