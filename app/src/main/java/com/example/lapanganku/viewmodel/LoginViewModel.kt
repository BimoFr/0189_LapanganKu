package com.example.lapanganku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lapanganku.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val pesanError: String? = null,
    val sedangMemuat: Boolean = false
)

class LoginViewModel(
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateLogin())
    val uiState: StateFlow<UIStateLogin> = _uiState.asStateFlow()

    fun updateEmail(email: String) {
        _uiState.update {
            it.copy(email = email, errorEmail = null, pesanError = null)
        }
    }

    fun updatePassword(password: String) {
        _uiState.update {
            it.copy(password = password, errorPassword = null, pesanError = null)
        }
    }

    private fun validasiInput(): Boolean {
        val state = _uiState.value
        val emailBersih = state.email.trim()

        val errEmail = when {
            emailBersih.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            else -> null
        }

        val errPassword = when {
            state.password.isBlank() -> "Password wajib diisi"
            else -> null
        }

        _uiState.update {
            it.copy(
                errorEmail = errEmail,
                errorPassword = errPassword,
                pesanError = null
            )
        }
        return errEmail == null && errPassword == null
    }

    fun login(onBerhasil: (role: String) -> Unit = {}) {
        if (!validasiInput()) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val state = _uiState.value
                val response = repositoriAuth.login(
                    email = state.email.trim().lowercase(),
                    password = state.password
                )

                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    _uiState.update { it.copy(sedangMemuat = false) }
                    onBerhasil(data.user.role)
                } else {
                    val infoError = parseErrorResponse(response)
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            errorEmail = infoError.errorField["email"],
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