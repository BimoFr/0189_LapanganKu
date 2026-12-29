package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.CreateBookingRequest
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.UpdateCatatanBookingRequest
import com.example.lapanganku.modeldata.UpdateStatusBookingRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiBooking {

    @POST("bookings")
    suspend fun buatBooking(
        @Body request: CreateBookingRequest
    ): Response<ResponseApi<DataBooking>>

    @GET("bookings")
    suspend fun ambilDaftarBooking(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseApi<List<DataBooking>>>

    @PATCH("bookings/{id}")
    suspend fun ubahCatatanBooking(
        @Path("id") bookingId: Int,
        @Body request: UpdateCatatanBookingRequest
    ): Response<ResponseApi<DataBooking>>

    @DELETE("bookings/{id}")
    suspend fun batalkanAtauHapusBooking(
        @Path("id") bookingId: Int
    ): Response<ResponseDasar>

    @PATCH("bookings/{id}/status")
    suspend fun ubahStatusBooking(
        @Path("id") bookingId: Int,
        @Body request: UpdateStatusBookingRequest
    ): Response<ResponseApi<DataBooking>>
}