package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataLapangan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "futsal",
    val lokasi: String = "",
    val deskripsi: String? = null,
    val fasilitas: String? = null,
    @SerialName("harga_per_jam") val hargaPerJam: Int = 0,
    val foto: String? = null,
    val status: String = "aktif",
    @SerialName("rata_rata_rating") val rataRataRating: Double = 0.0,
    @SerialName("total_ulasan") val totalUlasan: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)