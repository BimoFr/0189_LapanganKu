package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.DataPembayaran
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.VerifikasiPembayaranRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiPembayaran {

    @Multipart
    @POST("pembayaran")
    suspend fun kirimPembayaran(
        @Part("booking_id") bookingId: RequestBody,
        @Part("metode") metode: RequestBody,
        @Part buktiTransfer: MultipartBody.Part?
    ): Response<ResponseApi<DataPembayaran>>

    @GET("pembayaran")
    suspend fun ambilDaftarPembayaran(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseApi<List<DataPembayaran>>>

    @PATCH("pembayaran/{id}/verify")
    suspend fun verifikasiPembayaran(
        @Path("id") pembayaranId: Int,
        @Body request: VerifikasiPembayaranRequest
    ): Response<ResponseApi<DataPembayaran>>

    @DELETE("pembayaran/{id}")
    suspend fun hapusPembayaran(
        @Path("id") pembayaranId: Int
    ): Response<ResponseDasar>
}