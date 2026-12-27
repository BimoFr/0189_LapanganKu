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

object MediaHelper {
    private const val BATAS_UKURAN_BYTE = 2L * 1024L * 1024L // 2 MB sesuai SRS

    fun buatUriKamera(context: Context): Uri {
        val folderKamera = File(context.cacheDir, "camera").apply { mkdirs() }
        val fileFoto = File(folderKamera, "kamera_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            fileFoto
        )
    }

    fun siapkanPartGambar(
        context: Context,
        uri: Uri,
        namaField: String
    ): HasilSiapkanGambar {
        return try {
            val mimeType = tentukanMimeType(context, uri)
            val ekstensi = when (mimeType) {
                "image/jpeg", "image/jpg" -> ".jpg"
                "image/png" -> ".png"
                else -> return HasilSiapkanGambar.Gagal("Format gambar harus JPG atau PNG")
            }
            val mimeStandar = if (ekstensi == ".png") "image/png" else "image/jpeg"

            val folderMedia = File(context.filesDir, "local_media").apply { mkdirs() }
            val fileSalinan = File(folderMedia, "${namaField}_${System.currentTimeMillis()}$ekstensi")

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return HasilSiapkanGambar.Gagal("Berkas gambar tidak dapat dibaca")

            var totalByte = 0L
            inputStream.use { input ->
                FileOutputStream(fileSalinan).use { output ->
                    val buffer = ByteArray(8192)
                    var terbaca = input.read(buffer)
                    while (terbaca != -1) {
                        totalByte += terbaca
                        if (totalByte > BATAS_UKURAN_BYTE) {
                            output.flush()
                            fileSalinan.delete()
                            return HasilSiapkanGambar.Gagal("Ukuran gambar maksimal 2 MB")
                        }
                        output.write(buffer, 0, terbaca)
                        terbaca = input.read(buffer)
                    }
                }
            }

            if (totalByte == 0L) {
                fileSalinan.delete()
                return HasilSiapkanGambar.Gagal("Berkas gambar kosong")
            }

            val requestBody = fileSalinan.asRequestBody(mimeStandar.toMediaType())
            val part = MultipartBody.Part.createFormData(namaField, fileSalinan.name, requestBody)
            HasilSiapkanGambar.Berhasil(part = part, fileSementara = fileSalinan)
        } catch (e: Exception) {
            HasilSiapkanGambar.Gagal("Gagal memproses gambar: ${e.localizedMessage ?: "tidak diketahui"}")
        }
    }

    private fun tentukanMimeType(context: Context, uri: Uri): String? {
        val dariResolver = context.contentResolver.getType(uri)?.lowercase()
        if (!dariResolver.isNullOrBlank()) return dariResolver

        val ekstensi = MimeTypeMap.getFileExtensionFromUrl(uri.toString()).lowercase()
        return when (ekstensi) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> null
        }
    }
}