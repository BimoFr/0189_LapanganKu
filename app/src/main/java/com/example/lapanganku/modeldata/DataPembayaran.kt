package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataPembayaran(
    val id: Int = 0,
    @SerialName("booking_id") val bookingId: Int = 0,
    val metode: String = "transfer",
    val jumlah: Int = 0,
    @SerialName("bukti_transfer") val buktiTransfer: String? = null,
    val status: String = "menunggu",
    @SerialName("catatan_admin") val catatanAdmin: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val booking: DataBooking? = null
)

@Serializable
data class VerifikasiPembayaranRequest(
    val status: String,
    @SerialName("catatan_admin") val catatanAdmin: String? = null
)