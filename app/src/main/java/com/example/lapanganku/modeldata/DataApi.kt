package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ResponseApi<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val meta: MetaPaginasi? = null,
    val errors: Map<String, String>? = null
)

@Serializable
data class ResponseDasar(
    val success: Boolean = false,
    val message: String = "",
    val errors: Map<String, String>? = null
)

@Serializable
data class MetaPaginasi(
    val page: Int = 1,
    val limit: Int = 20,
    @SerialName("total_data") val totalData: Int = 0,
    @SerialName("total_pages") val totalPages: Int = 1
)