package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.DataBooking
import com.example.lapanganku.repositori.RepositoriBooking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val STATUS_TARGET_ADMIN = setOf("dikonfirmasi", "selesai", "dibatalkan")

data class UIStateDaftarBooking(
    val daftarBooking: List<DataBooking> = emptyList(),
    val query: String = "",
    val filterStatus: String? = null,
    val halamanSaatIni: Int = 1,
    val totalHalaman: Int = 1,
    val totalData: Int = 0,
    val sedangMemuat: Boolean = false,
    val sedangMuatLanjutan: Boolean = false,
    val sedangMemprosesAksi: Boolean = false,
    val sedangMenyimpanCatatan: Boolean = false,
    val errorCatatanDialog: String? = null,
    val pesanError: String? = null,
    val pesanAksi: String? = null,
    val aksiGagal: Boolean = false
)