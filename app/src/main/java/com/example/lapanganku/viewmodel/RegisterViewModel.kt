package com.example.lapanganku.viewmodel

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