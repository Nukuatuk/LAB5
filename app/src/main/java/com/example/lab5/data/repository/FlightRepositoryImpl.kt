package com.example.lab5.data.repository

import com.example.lab5.data.local.AirportDao
import com.example.lab5.data.local.AirportEntity
import com.example.lab5.data.local.FavoriteDao
import com.example.lab5.data.local.FavoriteEntity
import com.example.lab5.data.local.FavoriteFlightDbModel
import com.example.lab5.data.local.FlightDbModel
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightRepositoryImpl(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> =
        airportDao.searchAirports(query.trim()).map { airports -> airports.map { it.toDomain() } }

    override suspend fun getAirportByCode(iataCode: String): Airport? =
        airportDao.getAirportByCode(iataCode.trim().uppercase())?.toDomain()

    override fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> =
        airportDao.getFlightsFromAirport(departureCode.trim().uppercase())
            .map { flights -> flights.map { it.toDomain() } }

    override fun getFavoriteFlights(): Flow<List<FavoriteFlight>> =
        favoriteDao.getFavoriteFlights().map { favorites -> favorites.map { it.toDomain() } }

    override suspend fun addToFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.insert(
            FavoriteEntity(
                departureCode = departureCode.uppercase(),
                destinationCode = destinationCode.uppercase()
            )
        )
    }

    override suspend fun removeFromFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.deleteByRoute(departureCode.uppercase(), destinationCode.uppercase())
    }
}

private fun AirportEntity.toDomain() = Airport(
    id = id,
    iataCode = iataCode,
    name = name,
    passengers = passengers
)

private fun FlightDbModel.toDomain() = Flight(
    departureCode = departureCode,
    departureName = departureName,
    destinationCode = destinationCode,
    destinationName = destinationName,
    isFavorite = isFavorite
)

private fun FavoriteFlightDbModel.toDomain() = FavoriteFlight(
    favoriteId = favoriteId,
    departureCode = departureCode,
    departureName = departureName,
    destinationCode = destinationCode,
    destinationName = destinationName
)
