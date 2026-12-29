package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiPembayaran
import com.example.lapanganku.modeldata.DataPembayaran
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.VerifikasiPembayaranRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

interface RepositoriPembayaran {
    suspend fun kirimPembayaran(
        bookingId: Int,
        metode: String,
        buktiPart: MultipartBody.Part?
    ): Response<ResponseApi<DataPembayaran>>

    suspend fun ambilDaftarPembayaran(
        status: String? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Response<ResponseApi<List<DataPembayaran>>>

    suspend fun verifikasiPembayaran(
        pembayaranId: Int,
        status: String,
        catatanAdmin: String?
    ): Response<ResponseApi<DataPembayaran>>

    suspend fun hapusPembayaran(
        pembayaranId: Int
    ): Response<ResponseDasar>
}

class JaringanRepositoriPembayaran(
    private val serviceApiPembayaran: ServiceApiPembayaran
) : RepositoriPembayaran {

    private fun String.keTextBody(): RequestBody =
        this.toRequestBody("text/plain".toMediaType())

    override suspend fun kirimPembayaran(
        bookingId: Int,
        metode: String,
        buktiPart: MultipartBody.Part?
    ): Response<ResponseApi<DataPembayaran>> {
        val metodeBersih = metode.trim().lowercase()
        return serviceApiPembayaran.kirimPembayaran(
            bookingId = bookingId.toString().keTextBody(),
            metode = metodeBersih.keTextBody(),
            buktiTransfer = if (metodeBersih == "transfer") buktiPart else null
        )
    }

    override suspend fun ambilDaftarPembayaran(
        status: String?,
        query: String?,
        page: Int,
        limit: Int
    ): Response<ResponseApi<List<DataPembayaran>>> {
        return serviceApiPembayaran.ambilDaftarPembayaran(
            status = status?.trim()?.lowercase()?.takeIf { it.isNotBlank() },
            query = query?.trim()?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    override suspend fun verifikasiPembayaran(
        pembayaranId: Int,
        status: String,
        catatanAdmin: String?
    ): Response<ResponseApi<DataPembayaran>> {
        return serviceApiPembayaran.verifikasiPembayaran(
            pembayaranId = pembayaranId,
            request = VerifikasiPembayaranRequest(
                status = status.trim().lowercase(),
                catatanAdmin = catatanAdmin?.trim()?.takeIf { it.isNotBlank() }
            )
        )
    }

    override suspend fun hapusPembayaran(
        pembayaranId: Int
    ): Response<ResponseDasar> {
        return serviceApiPembayaran.hapusPembayaran(pembayaranId)
    }
}