package com.example.lapanganku.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lapanganku_prefs")

data class SesiPengguna(
    val userId: Int,
    val nama: String,
    val email: String,
    val noHp: String,
    val role: String,
    val accessToken: String,
    val refreshToken: String
)

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_NAMA = stringPreferencesKey("nama")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_NO_HP = stringPreferencesKey("no_hp")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    val sesiFlow: Flow<SesiPengguna?> = context.dataStore.data.map { prefs ->
        val accessToken = prefs[KEY_ACCESS_TOKEN]
        val refreshToken = prefs[KEY_REFRESH_TOKEN]
        val role = prefs[KEY_ROLE]
        val userId = prefs[KEY_USER_ID]

        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank() || role.isNullOrBlank() || userId == null) {
            null
        } else {
            SesiPengguna(
                userId = userId,
                nama = prefs[KEY_NAMA].orEmpty(),
                email = prefs[KEY_EMAIL].orEmpty(),
                noHp = prefs[KEY_NO_HP].orEmpty(),
                role = role,
                accessToken = accessToken,
                refreshToken = refreshToken
            )
        }
    }

    suspend fun ambilSesi(): SesiPengguna? = sesiFlow.first()

    suspend fun ambilAccessToken(): String? =
        context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }.first()

    suspend fun ambilRefreshToken(): String? =
        context.dataStore.data.map { it[KEY_REFRESH_TOKEN] }.first()

    suspend fun simpanSesi(
        userId: Int,
        nama: String,
        email: String,
        noHp: String,
        role: String,
        accessToken: String,
        refreshToken: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_NAMA] = nama
            prefs[KEY_EMAIL] = email
            prefs[KEY_NO_HP] = noHp
            prefs[KEY_ROLE] = role
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun perbaruiAccessToken(accessTokenBaru: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessTokenBaru
        }
    }

    suspend fun hapusSesi() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}