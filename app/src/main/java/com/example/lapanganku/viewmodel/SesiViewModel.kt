package com.example.lapanganku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.repositori.RepositoriAuth
import com.example.lapanganku.repositori.SesiPengguna
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    data object Memuat : StatusSesi
    data object BelumMasuk : StatusSesi
    data class SudahMasuk(val sesi: SesiPengguna) : StatusSesi
}

class SesiViewModel(
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {

    val statusSesi: StateFlow<StatusSesi> = repositoriAuth.sesiFlow
        .map { sesi ->
            if (sesi == null) StatusSesi.BelumMasuk
            else StatusSesi.SudahMasuk(sesi)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatusSesi.Memuat
        )

    private val _sedangLogout = MutableStateFlow(false)
    val sedangLogout: StateFlow<Boolean> = _sedangLogout.asStateFlow()

    fun logout(onSelesai: () -> Unit = {}) {
        if (_sedangLogout.value) return
        viewModelScope.launch {
            _sedangLogout.value = true
            try {
                repositoriAuth.logout()
            } finally {
                _sedangLogout.value = false
                onSelesai()
            }
        }
    }
}