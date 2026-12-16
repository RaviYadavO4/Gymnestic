package com.dev.gymnestic.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "gymnestic_session_prefs")

data class StoredProfileData(
    val fullName: String = "Roberto Luigie",
    val role: String = "UI/UX Designer",
    val aboutMe: String = "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring which I enjoy whole heart with entire soul.",
    val weightKg: Int = 68,
    val heightCm: Float = 175f
)

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_ABOUT = stringPreferencesKey("user_about")
        private val KEY_WEIGHT_KG = intPreferencesKey("weight_kg")
        private val KEY_HEIGHT_CM = floatPreferencesKey("height_cm")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_LOGGED_IN] ?: false }

    val userName: Flow<String> = context.dataStore.data.map { it[KEY_USER_NAME] ?: "Roberto" }

    val profileData: Flow<StoredProfileData> = context.dataStore.data.map { prefs ->
        StoredProfileData(
            fullName = prefs[KEY_USER_NAME] ?: "Roberto Luigie",
            role = prefs[KEY_USER_ROLE] ?: "UI/UX Designer",
            aboutMe = prefs[KEY_USER_ABOUT]
                ?: "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring which I enjoy whole heart with entire soul.",
            weightKg = prefs[KEY_WEIGHT_KG] ?: 68,
            heightCm = prefs[KEY_HEIGHT_CM] ?: 175f
        )
    }

    suspend fun saveLoginSession(name: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            if (name.isNotBlank()) prefs[KEY_USER_NAME] = name
        }
    }

    suspend fun updateProfileDetails(
        fullName: String,
        role: String,
        aboutMe: String,
        weightKg: Int,
        heightCm: Float
    ) {
        context.dataStore.edit { prefs ->
            if (fullName.isNotBlank()) prefs[KEY_USER_NAME] = fullName.trim()
            if (role.isNotBlank()) prefs[KEY_USER_ROLE] = role.trim()
            if (aboutMe.isNotBlank()) prefs[KEY_USER_ABOUT] = aboutMe.trim()
            if (weightKg > 0) prefs[KEY_WEIGHT_KG] = weightKg
            if (heightCm > 0f) prefs[KEY_HEIGHT_CM] = heightCm
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it[KEY_IS_LOGGED_IN] = false }
    }
}
