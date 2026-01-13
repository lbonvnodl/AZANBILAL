package com.example.azanbilal.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.azanbilal.data.model.AdhanSettings
import com.example.azanbilal.data.model.AdhanSource
import com.example.azanbilal.data.model.AdhanType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "adhan_settings")

class AdhanSettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val ADHAN_SOURCE = stringPreferencesKey("adhan_source")
        val ADHAN_TYPE = stringPreferencesKey("adhan_type")
    }

    val settingsFlow: Flow<AdhanSettings> = context.dataStore.data.map { preferences ->
        val source = AdhanSource.valueOf(
            preferences[PreferencesKeys.ADHAN_SOURCE] ?: AdhanSource.HARAM.name
        )
        val type = AdhanType.valueOf(
            preferences[PreferencesKeys.ADHAN_TYPE] ?: AdhanType.FULL.name
        )
        AdhanSettings(source, type)
    }

    suspend fun updateSource(source: AdhanSource) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ADHAN_SOURCE] = source.name
        }
    }

    suspend fun updateType(type: AdhanType) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ADHAN_TYPE] = type.name
        }
    }
}
