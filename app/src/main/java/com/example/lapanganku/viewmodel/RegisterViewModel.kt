package com.example.lapanganku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.modeldata.RegisterRequest
import com.example.lapanganku.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateRegister(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
    val errorNama: String? = null,
    val errorEmail: String? = null,
    val errorNoHp: String? = null,
    val errorPassword: String? = null,
    val pesanError: String? = null,
    val sedangMemuat: Boolean = false
)

class RegisterViewModel(
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateRegister())
    val uiState: StateFlow<UIStateRegister> = _uiState.asStateFlow()

    fun updateNama(nama: String) {
        _uiState.update { it.copy(nama = nama, errorNama = null, pesanError = null) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorEmail = null, pesanError = null) }
    }

    fun updateNoHp(noHp: String) {
        val hanyaAngka = noHp.filter { it.isDigit() }
        _uiState.update { it.copy(noHp = hanyaAngka, errorNoHp = null, pesanError = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorPassword = null, pesanError = null) }
    }

    private fun validasiInput(): Boolean {
        val state = _uiState.value
        val namaBersih = state.nama.trim()
        val emailBersih = state.email.trim()
        val noHpBersih = state.noHp.trim()

        val errNama = when {
            namaBersih.isBlank() -> "Nama lengkap wajib diisi"
            namaBersih.length < 3 -> "Nama lengkap minimal 3 karakter"
            namaBersih.length > 100 -> "Nama lengkap maksimal 100 karakter"
            else -> null
        }

        val errEmail = when {
            emailBersih.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            else -> null
        }

        val errNoHp = when {
            noHpBersih.isBlank() -> "Nomor HP wajib diisi"
            !Regex("^[0-9]{10,15}$").matches(noHpBersih) -> "Nomor HP harus 10–15 digit angka"
            else -> null
        }

        val errPassword = when {
            state.password.isBlank() -> "Password wajib diisi"
            state.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        _uiState.update {
            it.copy(
                errorNama = errNama,
                errorEmail = errEmail,
                errorNoHp = errNoHp,
                errorPassword = errPassword,
                pesanError = null
            )
        }

        return errNama == null && errEmail == null && errNoHp == null && errPassword == null
    }

    fun register(onBerhasil: () -> Unit) {
        if (!validasiInput()) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val state = _uiState.value
                val response = repositoriAuth.register(
                    RegisterRequest(
                        nama = state.nama.trim(),
                        email = state.email.trim().lowercase(),
                        noHp = state.noHp.trim(),
                        password = state.password
                    )
                )

                if (response.isSuccessful) {
                    _uiState.update { it.copy(sedangMemuat = false) }
                    onBerhasil()
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            errorNama = infoError.errorField["nama"],
                            errorEmail = infoError.errorField["email"]
                                ?: if (infoError.kodeHttp == 409) infoError.pesan else null,
                            errorNoHp = infoError.errorField["no_hp"],
                            errorPassword = infoError.errorField["password"],
                            pesanError = infoError.pesan
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        pesanError = pesanDariException(e)
                    )
                }
            }
        }
    }
}