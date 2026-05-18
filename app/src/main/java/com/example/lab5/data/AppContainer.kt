package com.example.lab5.data

import android.content.Context
import com.example.lab5.data.datastore.SearchPreferencesDataStore
import com.example.lab5.data.local.FlightSearchDatabase
import com.example.lab5.data.repository.FlightRepositoryImpl
import com.example.lab5.domain.repository.FlightRepository

class AppContainer(context: Context) {
    private val database = FlightSearchDatabase.getDatabase(context)

    val repository: FlightRepository = FlightRepositoryImpl(
        airportDao = database.airportDao(),
        favoriteDao = database.favoriteDao()
    )

    val searchPreferences = SearchPreferencesDataStore(context)
}

