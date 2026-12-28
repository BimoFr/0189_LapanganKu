package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiSlot
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import com.example.lapanganku.modeldata.SlotRequest
import retrofit2.Response

interface RepositoriSlot {
    suspend fun ambilSlotByLapangan(
        lapanganId: Int,
        tanggal: String? = null,
        status: String? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Response<ResponseApi<List<DataSlot>>>

    suspend fun tambahSlot(
        lapanganId: Int,
        request: SlotRequest
    ): Response<ResponseApi<DataSlot>>

    suspend fun ubahSlot(
        slotId: Int,
        request: SlotRequest
    ): Response<ResponseApi<DataSlot>>

    suspend fun hapusSlot(slotId: Int): Response<ResponseDasar>
}