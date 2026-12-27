package com.example.lapanganku.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.repositori.HasilSiapkanGambar
import com.example.lapanganku.repositori.MediaHelper
import com.example.lapanganku.repositori.RepositoriLapangan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UIStateFormLapangan(
    val idLapangan: Int? = null,
    val nama: String = "",
    val jenis: String = "futsal",
    val lokasi: String = "",
    val deskripsi: String = "",
    val fasilitas: String = "",
    val hargaPerJam: String = "",
    val status: String = "aktif",
    val pathFotoLama: String? = null,
    val uriFotoBaru: Uri? = null,
    val errorNama: String? = null,
    val errorJenis: String? = null,
    val errorLokasi: String? = null,
    val errorFasilitas: String? = null,
    val errorHarga: String? = null,
    val errorStatus: String? = null,
    val errorFoto: String? = null,
    val sedangMemuatData: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null
) {
    val adalahModeUbah: Boolean get() = idLapangan != null
}