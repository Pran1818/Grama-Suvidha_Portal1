package com.example.grama_suvidhaportal.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class UserProfileState(
    val isLoggedIn: Boolean,
    val name: String,
    val phone: String
)

class UserPreferences(private val context: Context) {
    companion object {
        private val LOGIN_KEY: Preferences.Key<Boolean> = booleanPreferencesKey("logged_in")
        private val NAME_KEY: Preferences.Key<String> = stringPreferencesKey("user_name")
        private val PHONE_KEY: Preferences.Key<String> = stringPreferencesKey("user_phone")
    }

    val profileFlow: Flow<UserProfileState> = context.dataStore.data.map { prefs ->
        UserProfileState(
            isLoggedIn = prefs[LOGIN_KEY] ?: false,
            name = prefs[NAME_KEY] ?: "",
            phone = prefs[PHONE_KEY] ?: ""
        )
    }

    suspend fun login(name: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[LOGIN_KEY] = true
            prefs[NAME_KEY] = name
            prefs[PHONE_KEY] = phone
        }
    }
}

