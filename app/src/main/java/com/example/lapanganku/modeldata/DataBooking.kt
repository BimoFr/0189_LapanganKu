package com.example.lapanganku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataSlotBooking(
    val id: Int = 0,
    @SerialName("lapangan_id") val lapanganId: Int = 0,
    val tanggal: String = "",
    @SerialName("jam_mulai") val jamMulai: String = "",
    @SerialName("jam_selesai") val jamSelesai: String = "",
    val harga: Int = 0,
    val status: String = "tersedia",
    val lapangan: DataLapangan? = null
)

@Serializable
data class DataPembayaranRingkas(
    val id: Int = 0,
    @SerialName("booking_id") val bookingId: Int = 0,
    val metode: String = "transfer",
    val jumlah: Int = 0,
    @SerialName("bukti_transfer") val buktiTransfer: String? = null,
    val status: String = "menunggu",
    @SerialName("catatan_admin") val catatanAdmin: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class DataUlasanRingkas(
    val id: Int = 0,
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("lapangan_id") val lapanganId: Int = 0,
    @SerialName("booking_id") val bookingId: Int = 0,
    val rating: Int = 0,
    val komentar: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class DataBooking(
    val id: Int = 0,
    @SerialName("kode_booking") val kodeBooking: String = "",
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("slot_id") val slotId: Int = 0,
    val catatan: String? = null,
    @SerialName("total_harga") val totalHarga: Int = 0,
    val status: String = "menunggu_pembayaran",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val user: DataUser? = null,
    val slot: DataSlotBooking? = null,
    val pembayaran: DataPembayaranRingkas? = null,
    val ulasan: DataUlasanRingkas? = null
)

@Serializable
data class CreateBookingRequest(
    @SerialName("slot_id") val slotId: Int,
    val catatan: String? = null
)

@Serializable
data class UpdateCatatanBookingRequest(
    val catatan: String
)

@Serializable
data class UpdateStatusBookingRequest(
    val status: String
)