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