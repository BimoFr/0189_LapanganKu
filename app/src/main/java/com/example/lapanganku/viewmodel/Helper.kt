package com.example.lapanganku.viewmodel

import com.example.lapanganku.modeldata.ResponseDasar
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val MAKS_HARI_SLOT = 92

private val ZONA_WIB: TimeZone = TimeZone.getTimeZone("GMT+07:00")
private val ZONA_UTC: TimeZone = TimeZone.getTimeZone("UTC")
private val REGEX_TANGGAL = Regex("^\\d{4}-\\d{2}-\\d{2}$")
private val REGEX_JAM = Regex("^([01]\\d|2[0-3]):([0-5]\\d)(?::([0-5]\\d))?$")

private val jsonParser = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

data class InfoErrorApi(
    val pesan: String,
    val errorField: Map<String, String> = emptyMap(),
    val kodeHttp: Int? = null
)

fun pesanDariKode(kode: Int): String = when (kode) {
    400 -> "Data yang dikirim tidak valid"
    401 -> "Sesi tidak valid atau telah berakhir, silakan masuk kembali"
    403 -> "Anda tidak memiliki hak akses untuk fitur ini"
    404 -> "Data tidak ditemukan"
    409 -> "Terjadi konflik data pada sistem"
    in 500..599 -> "Terjadi gangguan pada server ($kode)"
    else -> "Permintaan gagal diproses ($kode)"
}

fun parseErrorResponse(response: Response<*>): InfoErrorApi {
    val bodyStr = response.errorBody()?.string()
    if (!bodyStr.isNullOrBlank()) {
        try {
            val parsed = jsonParser.decodeFromString<ResponseDasar>(bodyStr)
            return InfoErrorApi(
                pesan = parsed.message.ifBlank { pesanDariKode(response.code()) },
                errorField = parsed.errors ?: emptyMap(),
                kodeHttp = response.code()
            )
        } catch (_: Exception) {
            // fallback ke pesan kode HTTP standar
        }
    }
    return InfoErrorApi(
        pesan = pesanDariKode(response.code()),
        kodeHttp = response.code()
    )
}

fun pesanDariException(e: Throwable): String = when (e) {
    is HttpException -> pesanDariKode(e.code())
    is SocketTimeoutException -> "Koneksi ke server melebihi batas waktu"
    is ConnectException -> "Tidak dapat terhubung ke server LapanganKu"
    is IOException -> "Gangguan jaringan, periksa koneksi internet Anda"
    else -> "Terjadi kesalahan: ${e.localizedMessage ?: "tidak diketahui"}"
}

fun formatRupiah(harga: Int): String =
    "Rp " + NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(harga)

fun formatJam(jam: String?): String {
    if (jam.isNullOrBlank()) return "-"
    return if (jam.length >= 5) jam.substring(0, 5) else jam
}

private val daftarBulan = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    val bagian = tanggal.take(10).split("-")
    if (bagian.size != 3) return tanggal
    val tahun = bagian[0]
    val indeksBulan = bagian[1].toIntOrNull()?.minus(1) ?: return tanggal
    val hari = bagian[2].toIntOrNull() ?: return tanggal
    if (indeksBulan !in 0..11) return tanggal
    return "$hari ${daftarBulan[indeksBulan]} $tahun"
}

fun formatLabelStatus(status: String): String = when (status.lowercase()) {
    "aktif" -> "Aktif"
    "nonaktif" -> "Nonaktif"
    "tersedia" -> "Tersedia"
    "dipesan" -> "Dipesan"
    "ditutup" -> "Ditutup"
    "menunggu_pembayaran" -> "Menunggu Pembayaran"
    "menunggu_verifikasi" -> "Menunggu Verifikasi"
    "dikonfirmasi" -> "Dikonfirmasi"
    "selesai" -> "Selesai"
    "dibatalkan" -> "Dibatalkan"
    "menunggu" -> "Menunggu"
    "terverifikasi" -> "Terverifikasi"
    "ditolak" -> "Ditolak"
    else -> status.replace("_", " ").replaceFirstChar { it.uppercase() }
}

fun tanggalHariIniWib(): String = tanggalTambahHariWib(0)

fun tanggalTambahHariWib(jumlahHari: Int): String {
    val cal = Calendar.getInstance(ZONA_WIB)
    cal.add(Calendar.DAY_OF_YEAR, jumlahHari)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = ZONA_WIB
    }
    return sdf.format(cal.time)
}

fun tanggalMaksSlotWib(): String = tanggalTambahHariWib(MAKS_HARI_SLOT)

fun jamSekarangWib(): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
        timeZone = ZONA_WIB
    }
    return sdf.format(Date())
}

fun apakahFormatTanggalValid(tanggal: String): Boolean {
    if (!REGEX_TANGGAL.matches(tanggal)) return false
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = ZONA_UTC
            isLenient = false
        }
        sdf.parse(tanggal) != null
    } catch (_: Exception) {
        false
    }
}

fun normalisasiJam(jam: String): String? {
    val match = REGEX_JAM.matchEntire(jam.trim()) ?: return null
    val jamBagian = match.groupValues[1]
    val menitBagian = match.groupValues[2]
    val detikBagian = match.groupValues[3].ifBlank { "00" }
    return "$jamBagian:$menitBagian:$detikBagian"
}

fun formatTanggalDariMillisUtc(millisUtc: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = ZONA_UTC
    }
    return sdf.format(Date(millisUtc))
}

fun millisUtcDariTanggal(tanggal: String): Long? {
    if (!apakahFormatTanggalValid(tanggal)) return null
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = ZONA_UTC
            isLenient = false
        }
        sdf.parse(tanggal)?.time
    } catch (_: Exception) {
        null
    }
}

fun apakahSlotSudahLewatWib(tanggal: String, jamMulai: String): Boolean {
    val hariIni = tanggalHariIniWib()
    val jamNorm = normalisasiJam(jamMulai) ?: return false
    return tanggal < hariIni || (tanggal == hariIni && jamNorm <= jamSekarangWib())
}