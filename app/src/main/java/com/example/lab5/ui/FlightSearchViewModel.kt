package com.example.lab5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab5.R
import com.example.lab5.data.datastore.SearchPreferencesDataStore
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    private val repository: FlightRepository,
    private val searchPreferences: SearchPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightSearchUiState(isLoading = true))
    val uiState: StateFlow<FlightSearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var flightsJob: Job? = null

    init {
        observeFavorites()
        restoreLastSearch()
    }

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            selectedAirport = null,
            flights = emptyList(),
            errorMessageResId = null
        )

        searchJob?.cancel()
        if (query.isBlank()) {
            flightsJob?.cancel()
            _uiState.value = _uiState.value.copy(suggestions = emptyList(), isLoading = false)
            return
        }

        searchJob = viewModelScope.launch {
            delay(250)
            runCatching {
                repository.searchAirports(query).first()
            }.onSuccess { airports ->
                _uiState.value = _uiState.value.copy(
                    suggestions = airports,
                    isLoading = false,
                    errorMessageResId = if (airports.isEmpty()) R.string.airports_not_found else null
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    suggestions = emptyList(),
                    isLoading = false,
                    errorMessageResId = R.string.airport_search_error
                )
            }
        }
    }

    fun onSearchDone() {
        val query = _uiState.value.searchQuery.trim().uppercase()
        if (query.isBlank()) return

        viewModelScope.launch {
            val airport = repository.getAirportByCode(query)
            if (airport != null) {
                onAirportSelected(airport)
            } else {
                val suggestions = repository.searchAirports(query).first()
                if (suggestions.isNotEmpty()) onAirportSelected(suggestions.first())
                else _uiState.value = _uiState.value.copy(errorMessageResId = R.string.no_suitable_flights)
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        searchJob?.cancel()
        _uiState.value = _uiState.value.copy(
            searchQuery = airport.iataCode,
            suggestions = emptyList(),
            selectedAirport = airport,
            flights = emptyList(),
            isLoading = true,
            errorMessageResId = null
        )

        viewModelScope.launch {
            searchPreferences.saveLastAirportCode(airport.iataCode)
        }
        observeFlights(airport.iataCode)
    }

    fun clearSearch() {
        searchJob?.cancel()
        flightsJob?.cancel()
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            selectedAirport = null,
            suggestions = emptyList(),
            flights = emptyList(),
            isLoading = false,
            errorMessageResId = null
        )
        viewModelScope.launch {
            searchPreferences.saveLastAirportCode("")
        }
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            if (flight.isFavorite) {
                repository.removeFromFavorite(flight.departureCode, flight.destinationCode)
            } else {
                repository.addToFavorite(flight.departureCode, flight.destinationCode)
            }
        }
    }

    fun removeFavorite(route: FavoriteFlight) {
        viewModelScope.launch {
            repository.removeFromFavorite(route.departureCode, route.destinationCode)
        }
    }

    private fun observeFlights(departureCode: String) {
        flightsJob?.cancel()
        flightsJob = viewModelScope.launch {
            repository.getFlightsFromAirport(departureCode).collect { flights ->
                _uiState.value = _uiState.value.copy(
                    flights = flights,
                    isLoading = false,
                    errorMessageResId = if (flights.isEmpty()) R.string.flights_not_found else null
                )
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.getFavoriteFlights().collect { favorites ->
                _uiState.value = _uiState.value.copy(
                    favoriteFlights = favorites,
                    isLoading = false
                )
            }
        }
    }

    private fun restoreLastSearch() {
        viewModelScope.launch {
            val lastCode = searchPreferences.lastAirportCode.first()
            if (lastCode.isBlank()) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                return@launch
            }

            val airport = repository.getAirportByCode(lastCode)
            if (airport != null) {
                _uiState.value = _uiState.value.copy(searchQuery = airport.iataCode)
                onAirportSelected(airport)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    class Factory(
        private val repository: FlightRepository,
        private val searchPreferences: SearchPreferencesDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
                return FlightSearchViewModel(repository, searchPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
