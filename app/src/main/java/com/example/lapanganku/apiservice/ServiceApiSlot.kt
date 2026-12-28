package com.example.lapanganku.apiservice

import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.SlotRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiSlot {

    @GET("lapangan/{id}/slots")
    suspend fun ambilSlotByLapangan(
        @Path("id") lapanganId: Int,
        @Query("tanggal") tanggal: String? = null,
        @Query("status") status: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseApi<List<DataSlot>>>

    @POST("lapangan/{id}/slots")
    suspend fun tambahSlot(
        @Path("id") lapanganId: Int,
        @Body request: SlotRequest
    ): Response<ResponseApi<DataSlot>>

    @PUT("slots/{id}")
    suspend fun ubahSlot(
        @Path("id") slotId: Int,
        @Body request: SlotRequest
    ): Response<ResponseApi<DataSlot>>

    @DELETE("slots/{id}")
    suspend fun hapusSlot(
        @Path("id") slotId: Int
    ): Response<ResponseDasar>
}