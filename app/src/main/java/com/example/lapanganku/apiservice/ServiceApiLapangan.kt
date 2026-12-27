package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiLapangan {

    @GET("lapangan")
    suspend fun ambilDaftarLapangan(
        @Query("q") query: String? = null,
        @Query("jenis") jenis: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseApi<List<DataLapangan>>>

    @GET("lapangan/{id}")
    suspend fun ambilDetailLapangan(
        @Path("id") id: Int
    ): Response<ResponseApi<DataLapangan>>

    @Multipart
    @POST("lapangan")
    suspend fun tambahLapangan(
        @Part("nama") nama: RequestBody,
        @Part("jenis") jenis: RequestBody,
        @Part("lokasi") lokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("fasilitas") fasilitas: RequestBody,
        @Part("harga_per_jam") hargaPerJam: RequestBody,
        @Part("status") status: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>>

    @Multipart
    @PUT("lapangan/{id}")
    suspend fun ubahLapangan(
        @Path("id") id: Int,
        @Part("nama") nama: RequestBody,
        @Part("jenis") jenis: RequestBody,
        @Part("lokasi") lokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("fasilitas") fasilitas: RequestBody,
        @Part("harga_per_jam") hargaPerJam: RequestBody,
        @Part("status") status: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>>

    @DELETE("lapangan/{id}")
    suspend fun hapusLapangan(
        @Path("id") id: Int
    ): Response<ResponseDasar>
}