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