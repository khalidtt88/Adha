package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.adhkarDataStore: DataStore<Preferences> by preferencesDataStore(name = "adhkar_prefs")

data class DisplaySettings(
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true
)

class AdhkarPreferences(private val context: Context) {

    private object Keys {
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    }

    val displaySettings: Flow<DisplaySettings> = context.adhkarDataStore.data.map { prefs ->
        DisplaySettings(
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true
        )
    }

    suspend fun getLastActiveDate(): String {
        return context.adhkarDataStore.data.first()[Keys.LAST_ACTIVE_DATE] ?: ""
    }

    suspend fun setLastActiveDate(date: String) {
        context.adhkarDataStore.edit { prefs ->
            prefs[Keys.LAST_ACTIVE_DATE] = date
        }
    }

    suspend fun setShowTransliteration(enabled: Boolean) {
        context.adhkarDataStore.edit { prefs ->
            prefs[Keys.SHOW_TRANSLITERATION] = enabled
        }
    }

    suspend fun setShowTranslation(enabled: Boolean) {
        context.adhkarDataStore.edit { prefs ->
            prefs[Keys.SHOW_TRANSLATION] = enabled
        }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.adhkarDataStore.edit { prefs ->
            prefs[Keys.HAPTIC_FEEDBACK] = enabled
        }
    }
}
