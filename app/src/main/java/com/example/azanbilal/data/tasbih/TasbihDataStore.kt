package com.example.azanbilal.data.tasbih

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Dhikr(val key: String) {
    SUBHANALLAH("subhanallah"),
    ALHAMDULILLAH("alhamdulillah"),
    ALLAHUAKBAR("allahuakbar"),
    ASTAGHFIRULLAH("astaghfirullah"),
    SALAT_ALA_NABI("salat_ala_nabi")
}

class TasbihDataStore(private val context: Context) {

    private val Context.dataStore by preferencesDataStore(name = "tasbih_prefs")

    private val SELECTED_DHIKR = stringPreferencesKey("selected_dhikr")

    private fun countKey(dhikr: Dhikr) =
        intPreferencesKey("count_${dhikr.key}")

    val selectedDhikrFlow: Flow<Dhikr> =
        context.dataStore.data.map { prefs ->
            val stored = prefs[SELECTED_DHIKR]
            Dhikr.values().firstOrNull { it.key == stored }
                ?: Dhikr.SUBHANALLAH
        }

    fun getCountFlow(dhikr: Dhikr): Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[countKey(dhikr)] ?: 0
        }

    suspend fun selectDhikr(dhikr: Dhikr) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_DHIKR] = dhikr.key
        }
    }

    suspend fun increment(dhikr: Dhikr) {
        context.dataStore.edit { prefs ->
            val key = countKey(dhikr)
            prefs[key] = (prefs[key] ?: 0) + 1
        }
    }

    suspend fun reset(dhikr: Dhikr) {
        context.dataStore.edit { prefs ->
            prefs[countKey(dhikr)] = 0
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { prefs ->
            Dhikr.values().forEach { d ->
                prefs[countKey(d)] = 0
            }
        }
    }
}
