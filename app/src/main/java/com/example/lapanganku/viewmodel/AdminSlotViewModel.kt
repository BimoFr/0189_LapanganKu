package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataLapangan
import com.example.lapanganku.modeldata.DataSlot
import com.example.lapanganku.repositori.RepositoriLapangan
import com.example.lapanganku.repositori.RepositoriSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateAdminSlot(
    val daftarLapangan: List<DataLapangan> = emptyList(),
    val lapanganTerpilih: DataLapangan? = null,
    val sedangMemuatLapangan: Boolean = false,
    val pesanErrorLapangan: String? = null,
    val daftarSlot: List<DataSlot> = emptyList(),
    val filterTanggal: String? = null,
    val filterStatus: String? = null,
    val queryJam: String = "",
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuatSlot: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val pesanErrorSlot: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)