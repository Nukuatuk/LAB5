package com.example.lab5.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "flight_search_settings")

class SearchPreferencesDataStore(private val context: Context) {
    private val lastAirportCodeKey = stringPreferencesKey("last_airport_code")

    val lastAirportCode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[lastAirportCodeKey].orEmpty()
    }

    suspend fun saveLastAirportCode(code: String) {
        context.dataStore.edit { preferences ->
            preferences[lastAirportCodeKey] = code
        }
    }
}

