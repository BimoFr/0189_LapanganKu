package com.example.lapanganku.repositori

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

sealed interface HasilSiapkanGambar {
    data class Berhasil(
        val part: MultipartBody.Part,
        val fileSementara: File
    ) : HasilSiapkanGambar

    data class Gagal(val pesan: String) : HasilSiapkanGambar
}