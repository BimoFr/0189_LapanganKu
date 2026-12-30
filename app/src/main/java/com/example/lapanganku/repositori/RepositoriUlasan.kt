package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiUlasan
import com.example.lapanganku.modeldata.CreateUlasanRequest
import com.example.lapanganku.modeldata.DataDaftarUlasan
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
    ): Response<ResponseApi<DataDaftarUlasan>>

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

class JaringanRepositoriUlasan(
    private val serviceApiUlasan: ServiceApiUlasan
) : RepositoriUlasan {

    override suspend fun ambilUlasanByLapangan(
        lapanganId: Int,
        rating: Int?,
        query: String?,
        page: Int,
        limit: Int
    ): Response<ResponseApi<DataDaftarUlasan>> {
        return serviceApiUlasan.ambilUlasanByLapangan(
            lapanganId = lapanganId,
            rating = rating?.takeIf { it in 1..5 },
            query = query?.trim()?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    override suspend fun tambahUlasan(
        bookingId: Int,
        rating: Int,
        komentar: String?
    ): Response<ResponseApi<DataUlasan>> {
        return serviceApiUlasan.tambahUlasan(
            CreateUlasanRequest(
                bookingId = bookingId,
                rating = rating,
                komentar = komentar?.trim()?.takeIf { it.isNotBlank() }
            )
        )
    }

    override suspend fun ubahUlasan(
        ulasanId: Int,
        rating: Int,
        komentar: String?
    ): Response<ResponseApi<DataUlasan>> {
        return serviceApiUlasan.ubahUlasan(
            ulasanId = ulasanId,
            request = UpdateUlasanRequest(
                rating = rating,
                komentar = komentar?.trim()?.takeIf { it.isNotBlank() }
            )
        )
    }

    override suspend fun hapusUlasan(
        ulasanId: Int
    ): Response<ResponseDasar> {
        return serviceApiUlasan.hapusUlasan(ulasanId)
    }
}