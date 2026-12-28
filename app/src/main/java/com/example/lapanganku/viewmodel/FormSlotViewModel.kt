package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.modeldata.SlotRequest
import com.example.lapanganku.repositori.RepositoriSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateFormSlot(
    val idSlot: Int? = null,
    val lapanganId: Int = 0,
    val namaLapangan: String = "",
    val tanggal: String = tanggalTambahHariWib(1),
    val jamMulai: String = "08:00",
    val jamSelesai: String = "09:00",
    val harga: String = "",
    val status: String = "tersedia",
    val errorTanggal: String? = null,
    val errorJamMulai: String? = null,
    val errorJamSelesai: String? = null,
    val errorHarga: String? = null,
    val errorStatus: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null
) {
    val adalahModeUbah: Boolean get() = idSlot != null
}