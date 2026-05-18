package com.example.lab5.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%'
           OR name LIKE '%' || :query || '%'
        ORDER BY passengers DESC
        LIMIT 20
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode LIMIT 1")
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT
            destination.id AS destinationId,
            departure.iata_code AS departureCode,
            departure.name AS departureName,
            destination.iata_code AS destinationCode,
            destination.name AS destinationName,
            EXISTS(
                SELECT 1 FROM favorite
                WHERE departure_code = :departureCode
                  AND destination_code = destination.iata_code
            ) AS isFavorite
        FROM airport AS destination
        INNER JOIN airport AS departure ON departure.iata_code = :departureCode
        WHERE destination.iata_code != :departureCode
        ORDER BY destination.passengers DESC
        """
    )
    fun getFlightsFromAirport(departureCode: String): Flow<List<FlightDbModel>>
}

