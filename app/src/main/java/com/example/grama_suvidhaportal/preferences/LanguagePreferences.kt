package com.example.grama_suvidhaportal.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DATASTORE_NAME = "settings"

val Context.dataStore by preferencesDataStore(name = DATASTORE_NAME)

class LanguagePreferences(private val context: Context) {

    companion object {
        private val LANGUAGE_KEY: Preferences.Key<String> =
            stringPreferencesKey("language")

        const val LANG_EN = "en"
        const val LANG_KN = "kn"
    }

    val languageFlow: Flow<String> =
        context.dataStore.data.map { prefs ->
            prefs[LANGUAGE_KEY] ?: LANG_EN
        }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { prefs ->
            prefs[LANGUAGE_KEY] = lang
        }
    }
}

