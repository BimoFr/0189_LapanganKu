package com.example.lapanganku.repositori

import com.example.lapanganku.apiservice.ServiceApiLapangan
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.ResponseApi
import com.example.lapanganku.modeldata.ResponseDasar
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

interface RepositoriLapangan {
    suspend fun ambilDaftarLapangan(
        query: String? = null,
        jenis: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Response<ResponseApi<List<DataLapangan>>>

    suspend fun ambilDetailLapangan(id: Int): Response<ResponseApi<DataLapangan>>

    suspend fun tambahLapangan(
        nama: String,
        jenis: String,
        lokasi: String,
        deskripsi: String,
        fasilitas: String,
        hargaPerJam: Int,
        status: String,
        fotoPart: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>>

    suspend fun ubahLapangan(
        id: Int,
        nama: String,
        jenis: String,
        lokasi: String,
        deskripsi: String,
        fasilitas: String,
        hargaPerJam: Int,
        status: String,
        fotoPart: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>>

    suspend fun hapusLapangan(id: Int): Response<ResponseDasar>
}

class JaringanRepositoriLapangan(
    private val serviceApiLapangan: ServiceApiLapangan
) : RepositoriLapangan {

    private fun String.keTextBody(): RequestBody =
        this.toRequestBody("text/plain".toMediaType())

    override suspend fun ambilDaftarLapangan(
        query: String?,
        jenis: String?,
        page: Int,
        limit: Int
    ): Response<ResponseApi<List<DataLapangan>>> {
        return serviceApiLapangan.ambilDaftarLapangan(
            query = query?.trim()?.takeIf { it.isNotBlank() },
            jenis = jenis?.trim()?.lowercase()?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    override suspend fun ambilDetailLapangan(id: Int): Response<ResponseApi<DataLapangan>> {
        return serviceApiLapangan.ambilDetailLapangan(id)
    }

    override suspend fun tambahLapangan(
        nama: String,
        jenis: String,
        lokasi: String,
        deskripsi: String,
        fasilitas: String,
        hargaPerJam: Int,
        status: String,
        fotoPart: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>> {
        return serviceApiLapangan.tambahLapangan(
            nama = nama.trim().keTextBody(),
            jenis = jenis.trim().lowercase().keTextBody(),
            lokasi = lokasi.trim().keTextBody(),
            deskripsi = deskripsi.trim().keTextBody(),
            fasilitas = fasilitas.trim().keTextBody(),
            hargaPerJam = hargaPerJam.toString().keTextBody(),
            status = status.trim().lowercase().keTextBody(),
            foto = fotoPart
        )
    }

    override suspend fun ubahLapangan(
        id: Int,
        nama: String,
        jenis: String,
        lokasi: String,
        deskripsi: String,
        fasilitas: String,
        hargaPerJam: Int,
        status: String,
        fotoPart: MultipartBody.Part?
    ): Response<ResponseApi<DataLapangan>> {
        return serviceApiLapangan.ubahLapangan(
            id = id,
            nama = nama.trim().keTextBody(),
            jenis = jenis.trim().lowercase().keTextBody(),
            lokasi = lokasi.trim().keTextBody(),
            deskripsi = deskripsi.trim().keTextBody(),
            fasilitas = fasilitas.trim().keTextBody(),
            hargaPerJam = hargaPerJam.toString().keTextBody(),
            status = status.trim().lowercase().keTextBody(),
            foto = fotoPart
        )
    }

    override suspend fun hapusLapangan(id: Int): Response<ResponseDasar> {
        return serviceApiLapangan.hapusLapangan(id)
    }
}