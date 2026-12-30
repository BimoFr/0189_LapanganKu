package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiUlasan
import com.example.lapanganku.modeldata.CreateUlasanRequest
import com.example.lapanganku.modeldata.DataUlasan
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.UpdateUlasanRequest
import retrofit2.Response

interface RepositoriUlasan {
    suspend fun ambilUlasanByLapangan(
        lapanganId: Int,
        rating: Int? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Response<ResponseApi<List<DataUlasan>>>

    suspend fun tambahUlasan(
        bookingId: Int,
        rating: Int,
        komentar: String?
    ): Response<ResponseApi<DataUlasan>>

    suspend fun ubahUlasan(
        ulasanId: Int,
        rating: Int,
        komentar: String?
    ): Response<ResponseApi<DataUlasan>>

    suspend fun hapusUlasan(
        ulasanId: Int
    ): Response<ResponseDasar>
}