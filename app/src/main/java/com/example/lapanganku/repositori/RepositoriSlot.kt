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

class JaringanRepositoriSlot(
    private val serviceApiSlot: ServiceApiSlot
) : RepositoriSlot {

    override suspend fun ambilSlotByLapangan(
        lapanganId: Int,
        tanggal: String?,
        status: String?,
        query: String?,
        page: Int,
        limit: Int
    ): Response<ResponseApi<List<DataSlot>>> {
        return serviceApiSlot.ambilSlotByLapangan(
            lapanganId = lapanganId,
            tanggal = tanggal?.trim()?.takeIf { it.isNotBlank() },
            status = status?.trim()?.lowercase()?.takeIf { it.isNotBlank() },
            query = query?.trim()?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    override suspend fun tambahSlot(
        lapanganId: Int,
        request: SlotRequest
    ): Response<ResponseApi<DataSlot>> {
        return serviceApiSlot.tambahSlot(lapanganId, request)
    }

    override suspend fun ubahSlot(
        slotId: Int,
        request: SlotRequest
    ): Response<ResponseApi<DataSlot>> {
        return serviceApiSlot.ubahSlot(slotId, request)
    }

    override suspend fun hapusSlot(slotId: Int): Response<ResponseDasar> {
        return serviceApiSlot.hapusSlot(slotId)
    }
}