package com.example.lab5.ui

import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight

data class FlightSearchUiState(
    val searchQuery: String = "",
    val suggestions: List<Airport> = emptyList(),
    val selectedAirport: Airport? = null,
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<FavoriteFlight> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessageResId: Int? = null
)
