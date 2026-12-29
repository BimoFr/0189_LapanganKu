package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiBooking
import com.example.lapanganku.modeldata.CreateBookingRequest
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.UpdateCatatanBookingRequest
import com.example.lapanganku.modeldata.UpdateStatusBookingRequest
import retrofit2.Response

interface RepositoriBooking {
    suspend fun buatBooking(
        slotId: Int,
        catatan: String?
    ): Response<ResponseApi<DataBooking>>

    suspend fun ambilDaftarBooking(
        status: String? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Response<ResponseApi<List<DataBooking>>>

    suspend fun ubahCatatanBooking(
        bookingId: Int,
        catatan: String
    ): Response<ResponseApi<DataBooking>>

    suspend fun batalkanAtauHapusBooking(
        bookingId: Int
    ): Response<ResponseDasar>

    suspend fun ubahStatusBooking(
        bookingId: Int,
        status: String
    ): Response<ResponseApi<DataBooking>>
}

class JaringanRepositoriBooking(
    private val serviceApiBooking: ServiceApiBooking
) : RepositoriBooking {

    override suspend fun buatBooking(
        slotId: Int,
        catatan: String?
    ): Response<ResponseApi<DataBooking>> {
        val catatanBersih = catatan?.trim()?.takeIf { it.isNotBlank() }
        return serviceApiBooking.buatBooking(
            CreateBookingRequest(
                slotId = slotId,
                catatan = catatanBersih
            )
        )
    }

    override suspend fun ambilDaftarBooking(
        status: String?,
        query: String?,
        page: Int,
        limit: Int
    ): Response<ResponseApi<List<DataBooking>>> {
        return serviceApiBooking.ambilDaftarBooking(
            status = status?.trim()?.lowercase()?.takeIf { it.isNotBlank() },
            query = query?.trim()?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    override suspend fun ubahCatatanBooking(
        bookingId: Int,
        catatan: String
    ): Response<ResponseApi<DataBooking>> {
        return serviceApiBooking.ubahCatatanBooking(
            bookingId = bookingId,
            request = UpdateCatatanBookingRequest(catatan = catatan.trim())
        )
    }

    override suspend fun batalkanAtauHapusBooking(
        bookingId: Int
    ): Response<ResponseDasar> {
        return serviceApiBooking.batalkanAtauHapusBooking(bookingId)
    }

    override suspend fun ubahStatusBooking(
        bookingId: Int,
        status: String
    ): Response<ResponseApi<DataBooking>> {
        return serviceApiBooking.ubahStatusBooking(
            bookingId = bookingId,
            request = UpdateStatusBookingRequest(status = status.trim().lowercase())
        )
    }
}