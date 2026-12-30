package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.CreateUlasanRequest
import com.example.lapanganku.modeldata.DataDaftarUlasan
import com.example.lapanganku.modeldata.DataUlasan
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.UpdateUlasanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiUlasan {

    @GET("lapangan/{id}/ulasan")
    suspend fun ambilUlasanByLapangan(
        @Path("id") lapanganId: Int,
        @Query("rating") rating: Int? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseApi<DataDaftarUlasan>>

    @POST("ulasan")
    suspend fun tambahUlasan(
        @Body request: CreateUlasanRequest
    ): Response<ResponseApi<DataUlasan>>

    @PUT("ulasan/{id}")
    suspend fun ubahUlasan(
        @Path("id") ulasanId: Int,
        @Body request: UpdateUlasanRequest
    ): Response<ResponseApi<DataUlasan>>

    @DELETE("ulasan/{id}")
    suspend fun hapusUlasan(
        @Path("id") ulasanId: Int
    ): Response<ResponseDasar>
}